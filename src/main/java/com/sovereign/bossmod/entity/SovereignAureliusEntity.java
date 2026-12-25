package com.sovereign.bossmod.entity;

import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import com.sovereign.bossmod.combat.InfiniteDefenseHandler;
import com.sovereign.bossmod.entity.goal.GilgameshSkillGoals;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

/**
 * Bos kustom bergaya dewa: Sovereign Aurelius (Raja Para Dewa)
 * Dihasilkan otomatis oleh Sovereign Forge.
 */
public class SovereignAureliusEntity extends Monster implements GeoEntity {
    public static final double MAX_HEALTH = 50000.0D;
    public static final double BASE_DAMAGE = 48.0D;
    public static final double ARMOR = 30.0D;
    public static final double ARMOR_TOUGHNESS = 20.0D;
    public static final double MOVE_SPEED = 0.34D;
    public static final float ENTITY_SCALE = 1.35F;

    private static final EntityDataAccessor<String> ACTIVE_ANIMATION = SynchedEntityData.defineId(SovereignAureliusEntity.class, EntityDataSerializers.STRING);

    public static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("animation.sovereign_aurelius.idle");
    public static final RawAnimation WALK_ANIM = RawAnimation.begin().thenLoop("animation.sovereign_aurelius.walk");
    public static final RawAnimation ATTACK_ANIM = RawAnimation.begin().thenPlay("animation.sovereign_aurelius.attack");
    public static final RawAnimation GATE_ANIM = RawAnimation.begin().thenPlay("animation.sovereign_aurelius.gate_of_babylon");
    public static final RawAnimation ENKIDU_ANIM = RawAnimation.begin().thenPlay("animation.sovereign_aurelius.enkidu");
    public static final RawAnimation ENUMA_ANIM = RawAnimation.begin().thenPlay("animation.sovereign_aurelius.enuma_elish");

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private int weakWindowTicks = 0;
    private int animResetTicks = 0;

    private final ServerBossEvent bossBar = new ServerBossEvent(
        Component.literal("Sovereign Aurelius — Raja Para Dewa"),
        BossEvent.BossBarColor.YELLOW, BossEvent.BossBarOverlay.NOTCHED_20
    );

    public SovereignAureliusEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
        this.xpReward = 5000;
        this.setPersistenceRequired();
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(ACTIVE_ANIMATION, "idle");
    }

    public static AttributeSupplier.Builder createAttributes() {
        return Monster.createMonsterAttributes()
            .add(Attributes.MAX_HEALTH, MAX_HEALTH)
            .add(Attributes.ATTACK_DAMAGE, BASE_DAMAGE)
            .add(Attributes.ARMOR, ARMOR)
            .add(Attributes.ARMOR_TOUGHNESS, ARMOR_TOUGHNESS)
            .add(Attributes.MOVEMENT_SPEED, MOVE_SPEED)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1D)
            .add(Attributes.FOLLOW_RANGE, 64.0D);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        this.goalSelector.addGoal(0, new FloatGoal(this));
        // Enuma Elish Ultimate: CD 32s, Radius 34 blok
        this.goalSelector.addGoal(1, new GilgameshSkillGoals.EnumaElishGoal(this, 640, 180F, 34.0D, false));
        // Gate of Babylon: 16 proyektil, CD 8s
        this.goalSelector.addGoal(2, new GilgameshSkillGoals.GateOfBabylonGoal(this, 160, 42F, 16, 18.0D));
        // Enkidu Chains: CD 14s
        this.goalSelector.addGoal(3, new GilgameshSkillGoals.EnkiduChainsGoal(this, 280, 28F, 14.0D));
        // Vimana Strike: CD 18s
        this.goalSelector.addGoal(3, new GilgameshSkillGoals.VimanaStrikeGoal(this, 360, 65F, 22.0D));
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.15D, true));
        this.goalSelector.addGoal(6, new WaterAvoidingRandomStrollGoal(this, 0.85D));
        this.goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 24.0F));
        this.goalSelector.addGoal(8, new RandomLookAroundGoal(this));

        // Target pemain Survival secara otomatis & balas jika diserang
        this.targetSelector.addGoal(1, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(2, new NearestAttackableTargetGoal<>(this, Player.class, false));
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!InfiniteDefenseHandler.shouldAllowDamage(this, source, amount, weakWindowTicks > 0)) {
            InfiniteDefenseHandler.onBlockedHit(this, source, amount);
            if (source.getEntity() instanceof Player attacker && !attacker.isCreative() && !attacker.isSpectator()) {
                this.setTarget(attacker);
            }
            return false;
        }
        float capped = Math.min(amount, 2500.0F);
        return super.hurt(source, capped);
    }

    @Override
    public boolean doHurtTarget(Entity target) {
        boolean hit = super.doHurtTarget(target);
        if (hit && "idle".equals(getActiveSkillAnimation())) {
            setActiveSkillAnimation("attack", 18);
        }
        return hit;
    }

    public int getCurrentPhase() {
        float ratio = this.getHealth() / this.getMaxHealth();
        if (ratio <= 0.35F) return 3;
        if (ratio <= 0.70F) return 2;
        return 1;
    }

    public void openWeakWindowTicks(int ticks) {
        this.weakWindowTicks = Math.max(this.weakWindowTicks, ticks);
    }

    public void setActiveSkillAnimation(String name, int durationTicks) {
        this.entityData.set(ACTIVE_ANIMATION, name);
        this.animResetTicks = durationTicks;
    }

    public void setActiveSkillAnimation(String name) {
        setActiveSkillAnimation(name, 48);
    }

    public String getActiveSkillAnimation() {
        return this.entityData.get(ACTIVE_ANIMATION);
    }

    @Override
    public void tick() {
        super.tick();
        if (weakWindowTicks > 0) weakWindowTicks--;
        if (!this.level().isClientSide && animResetTicks > 0) {
            animResetTicks--;
            if (animResetTicks == 0) {
                this.entityData.set(ACTIVE_ANIMATION, "idle");
            }
        }
        bossBar.setProgress(this.getHealth() / this.getMaxHealth());
    }

    @Override
    public void startSeenByPlayer(ServerPlayer player) {
        super.startSeenByPlayer(player);
        this.bossBar.addPlayer(player);
    }

    @Override
    public void stopSeenByPlayer(ServerPlayer player) {
        super.stopSeenByPlayer(player);
        this.bossBar.removePlayer(player);
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "main_controller", 4, state -> {
            return switch (getActiveSkillAnimation()) {
                case "gate_of_babylon" -> state.setAndContinue(GATE_ANIM);
                case "enkidu" -> state.setAndContinue(ENKIDU_ANIM);
                case "enuma_elish" -> state.setAndContinue(ENUMA_ANIM);
                case "attack" -> state.setAndContinue(ATTACK_ANIM);
                default -> state.isMoving() ? state.setAndContinue(WALK_ANIM) : state.setAndContinue(IDLE_ANIM);
            };
        }));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
