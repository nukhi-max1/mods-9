package com.sovereign.bossmod.entity.goal;

import com.sovereign.bossmod.entity.SovereignAureliusEntity;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.phys.AABB;

import java.util.List;

/**
 * Kumpulan AI Goal bergaya Gilgamesh untuk Sovereign Aurelius.
 */
public final class GilgameshSkillGoals {
    private GilgameshSkillGoals() {}

    public static class GateOfBabylonGoal extends Goal {
        private final SovereignAureliusEntity boss;
        private final int cooldownTicks;
        private final float damage;
        private final int projectileCount;
        private final double radius;
        private int timer = 40;

        public GateOfBabylonGoal(SovereignAureliusEntity boss, int cooldownTicks, float damage, int projectileCount, double radius) {
            this.boss = boss;
            this.cooldownTicks = cooldownTicks;
            this.damage = damage;
            this.projectileCount = projectileCount;
            this.radius = radius;
        }

        @Override
        public boolean canUse() {
            if (boss.getTarget() == null || !boss.getTarget().isAlive()) return false;
            if (timer > 0) {
                timer--;
                return false;
            }
            return boss.distanceToSqr(boss.getTarget()) <= radius * radius;
        }

        @Override
        public boolean canContinueToUse() {
            return false;
        }

        @Override
        public void start() {
            timer = cooldownTicks;
            boss.setActiveSkillAnimation("gate_of_babylon", 44);
            boss.playSound(SoundEvents.ENDER_DRAGON_SHOOT, 1.4F, 1.15F);
            if (boss.level() instanceof ServerLevel serverLevel) {
                LivingEntity primary = boss.getTarget();
                for (int i = 0; i < projectileCount; i++) {
                    double angle = (Math.PI * 2.0D / projectileCount) * i;
                    double px = boss.getX() + Math.cos(angle) * 3.2D;
                    double py = boss.getY() + 2.6D + Math.sin(angle * 2.0D) * 0.7D;
                    double pz = boss.getZ() + Math.sin(angle) * 3.2D;
                    serverLevel.sendParticles(ParticleTypes.WAX_ON, px, py, pz, 8, 0.15D, 0.15D, 0.15D, 0.05D);
                    serverLevel.sendParticles(ParticleTypes.FLAME, px, py, pz, 4, 0.1D, 0.1D, 0.1D, 0.04D);
                    if (primary != null && i < 6) {
                        for (int step = 1; step <= 6; step++) {
                            double t = step / 6.0D;
                            double lx = px + (primary.getX() - px) * t;
                            double ly = py + ((primary.getY() + 1.0D) - py) * t;
                            double lz = pz + (primary.getZ() - pz) * t;
                            serverLevel.sendParticles(ParticleTypes.CRIT, lx, ly, lz, 2, 0.08D, 0.08D, 0.08D, 0.02D);
                        }
                    }
                }
                List<LivingEntity> targets = serverLevel.getEntitiesOfClass(
                    LivingEntity.class, new AABB(boss.blockPosition()).inflate(radius), e -> e != boss && e.isAlive()
                );
                for (LivingEntity target : targets) {
                    target.hurt(boss.damageSources().mobAttack(boss), damage);
                }
            }
        }
    }

    public static class EnkiduChainsGoal extends Goal {
        private final SovereignAureliusEntity boss;
        private final int cooldownTicks;
        private final float damage;
        private final double radius;
        private int timer = 100;

        public EnkiduChainsGoal(SovereignAureliusEntity boss, int cooldownTicks, float damage, double radius) {
            this.boss = boss;
            this.cooldownTicks = cooldownTicks;
            this.damage = damage;
            this.radius = radius;
        }

        @Override
        public boolean canUse() {
            if (boss.getTarget() == null || !boss.getTarget().isAlive()) return false;
            if (timer > 0) {
                timer--;
                return false;
            }
            return boss.distanceToSqr(boss.getTarget()) <= radius * radius;
        }

        @Override
        public boolean canContinueToUse() {
            return false;
        }

        @Override
        public void start() {
            timer = cooldownTicks;
            boss.setActiveSkillAnimation("enkidu", 40);
            boss.playSound(SoundEvents.CHAIN_BREAK, 1.5F, 0.7F);
            if (boss.level() instanceof ServerLevel serverLevel) {
                List<LivingEntity> targets = serverLevel.getEntitiesOfClass(
                    LivingEntity.class, new AABB(boss.blockPosition()).inflate(radius), e -> e != boss && e.isAlive()
                );
                for (LivingEntity target : targets) {
                    target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 4));
                    target.hurt(boss.damageSources().magic(), damage);
                    serverLevel.sendParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getY() + 1.0D, target.getZ(), 24, 0.7D, 1.0D, 0.7D, 0.08D);
                }
            }
        }
    }

    public static class VimanaStrikeGoal extends Goal {
        private final SovereignAureliusEntity boss;
        private final int cooldownTicks;
        private final float damage;
        private final double radius;
        private int timer = 80;

        public VimanaStrikeGoal(SovereignAureliusEntity boss, int cooldownTicks, float damage, double radius) {
            this.boss = boss;
            this.cooldownTicks = cooldownTicks;
            this.damage = damage;
            this.radius = radius;
        }

        @Override
        public boolean canUse() {
            if (boss.getCurrentPhase() < 2 || boss.getTarget() == null || !boss.getTarget().isAlive()) return false;
            if (timer > 0) {
                timer--;
                return false;
            }
            return boss.distanceToSqr(boss.getTarget()) <= radius * radius;
        }

        @Override
        public boolean canContinueToUse() {
            return false;
        }

        @Override
        public void start() {
            timer = cooldownTicks;
            boss.playSound(SoundEvents.LIGHTNING_BOLT_THUNDER, 1.5F, 1.0F);
            if (boss.level() instanceof ServerLevel serverLevel) {
                List<LivingEntity> targets = serverLevel.getEntitiesOfClass(
                    LivingEntity.class, new AABB(boss.blockPosition()).inflate(radius), e -> e != boss && e.isAlive()
                );
                for (LivingEntity target : targets) {
                    target.hurt(boss.damageSources().lightningBolt(), damage);
                    target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 120, 1));
                    serverLevel.sendParticles(ParticleTypes.FLASH, target.getX(), target.getY() + 1.0D, target.getZ(), 2, 0.2D, 0.2D, 0.2D, 0.0D);
                }
            }
        }
    }

    public static class EnumaElishGoal extends Goal {
        private final SovereignAureliusEntity boss;
        private final int cooldownTicks;
        private final float damage;
        private final double radius;
        private final boolean destroyTerrain;
        private int timer = 60;

        public EnumaElishGoal(SovereignAureliusEntity boss, int cooldownTicks, float damage, double radius, boolean destroyTerrain) {
            this.boss = boss;
            this.cooldownTicks = cooldownTicks;
            this.damage = damage;
            this.radius = radius;
            this.destroyTerrain = destroyTerrain;
        }

        @Override
        public boolean canUse() {
            if (boss.getCurrentPhase() < 3 || boss.getTarget() == null || !boss.getTarget().isAlive()) return false;
            if (timer > 0) {
                timer--;
                return false;
            }
            return true;
        }

        @Override
        public boolean canContinueToUse() {
            return false;
        }

        @Override
        public void start() {
            timer = cooldownTicks;
            boss.setActiveSkillAnimation("enuma_elish", 68);
            boss.playSound(SoundEvents.WITHER_SPAWN, 2.0F, 0.65F);
            boss.openWeakWindowTicks(120);
            if (boss.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(ParticleTypes.EXPLOSION_EMITTER, boss.getX(), boss.getY() + 2.0D, boss.getZ(), 12, 3.0D, 2.0D, 3.0D, 0.2D);
                if (destroyTerrain) {
                    serverLevel.explode(boss, boss.getX(), boss.getY() + 1.0D, boss.getZ(), 4.5F, false, net.minecraft.world.level.Level.ExplosionInteraction.MOB);
                }
                List<LivingEntity> targets = serverLevel.getEntitiesOfClass(
                    LivingEntity.class, new AABB(boss.blockPosition()).inflate(radius), e -> e != boss && e.isAlive()
                );
                for (LivingEntity target : targets) {
                    target.addEffect(new MobEffectInstance(MobEffects.WITHER, 160, 2));
                    target.hurt(boss.damageSources().indirectMagic(boss, boss), damage);
                }
            }
        }
    }
}
