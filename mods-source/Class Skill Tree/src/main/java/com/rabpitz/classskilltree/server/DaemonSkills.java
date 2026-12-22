package com.rabpitz.classskilltree.server;

import com.rabpitz.classskilltree.data.CombatAbilityCatalog.Tone;
import com.rabpitz.classskilltree.data.CombatChoreography.Motif;
import com.rabpitz.classskilltree.network.CombatPackets.Motion;
import io.redspace.ironsspellbooks.damage.SpellDamageSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.ToolActions;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import static com.rabpitz.classskilltree.data.CreatureSkills.*;

final class DaemonSkills {
    static final int[] COOLDOWNS = {600, 1000, 1000, 1800};
    static final int[] GAZE_TICKS = {300, 360, 500, 600};
    private static final int[] ORBS = {6, 7, 8, 10};
    private static final int[] BLAST = {200, 300, 350, 400};
    private static final String POSSESSED = "rpve_daemon_possessed_until";
    private static final String SOUL_STUN = "rpve_daemon_soul_stun_until";
    private static final Tone FIRE = Tone.RED;

    private record Fireball(LivingEntity target, Vec3 from, Vec3 point, long start, long end, int stage) {}
    static final class State {
        int orbs;
        int orbitCue;
        final List<Fireball> shots = new ArrayList<>(10);
    }

    private DaemonSkills() {}

    static boolean fire(DamageSource source) {
        return source.is(DamageTypeTags.IS_FIRE) || fireSpell(source);
    }

    static boolean fireSpell(DamageSource source) {
        return source instanceof SpellDamageSource spell && spell.spell() != null && spell.spell().getSchoolType() != null
                && spell.spell().getSchoolType().getId().getPath().equals("fire");
    }

    static boolean axe(ItemStack stack) {
        if (stack.isEmpty()) return false;
        if (stack.getItem() instanceof AxeItem || stack.canPerformAction(ToolActions.AXE_DIG)) return true;
        var id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (id == null) return false;
        String path = id.getPath();
        return path.contains("greataxe") || path.contains("battleaxe") || path.contains("battle_axe")
                || path.endsWith("_axe") || path.endsWith("_hatchet") || path.contains("poleaxe") || path.endsWith("lochaberaxe");
    }

    static void onHit(ServerPlayer owner, LivingDamageEvent event, boolean daemon, boolean soulbrand, int stage) {
        if (CombatAbilities.generated()) return;
        DamageSource source = event.getSource();
        if (source instanceof SpellDamageSource) {
            if (fireSpell(source)) event.setAmount(event.getAmount() * (1+(daemon?DAEMON_FIRE_BONUS:DEMON_FIRE_BONUS)));
        } else if (source.is(DamageTypeTags.IS_PROJECTILE)
                || source.getDirectEntity() == owner && (source.is(net.minecraft.world.damagesource.DamageTypes.PLAYER_ATTACK)
                || CombatAbilities.isMeleeHit(event, owner))) {
            if (source.is(DamageTypeTags.IS_PROJECTILE) || !axe(owner.getMainHandItem())) {
                event.setAmount(event.getAmount() * NON_AXE_MULTIPLIER);
                return;
            }
        } else return;

        LivingEntity target = event.getEntity();
        if (!SiegeClassSkills.enemy(target) || event.getAmount() <= 0) return;
        boolean brandHit = soulbrand && CombatAbilities.isMeleeHit(event, owner) && axe(owner.getMainHandItem());
        boolean combust = target.getMaxHealth() < owner.getMaxHealth()
                && owner.getRandom().nextFloat() < (brandHit ? SOULBRAND_COMBUST : daemon ? DAEMON_COMBUST : DEMON_COMBUST);
        boolean reap = brandHit && owner.getRandom().nextFloat() < SOUL_REAP_CHANCE;
        if (!combust && !reap) return;
        ServerLevel level = owner.serverLevel();
        level.getServer().tell(new TickTask(level.getServer().getTickCount(), () -> {
            if (owner.serverLevel() != level || !owner.isAlive() || target.level() != level) return;
            Vec3 point = target.getBoundingBox().getCenter();
            if (reap) {
                cue(owner, point, Motif.SOUL_FEAST_GHOST, Math.max(.8F, target.getBbHeight() * .72F), Motion.RISE, 40, stage, 0);
                sound(level, point, SoundEvents.SOUL_ESCAPE, 1.3F, .57F);
                if (target.isAlive() && !combust) {
                    target.getPersistentData().putLong(SOUL_STUN, level.getGameTime() + 40);
                    target.getPersistentData().putLong("CreatureRoot", level.getGameTime() + 40);
                    trueHit(owner, target, target.getMaxHealth() * SOUL_REAP_DAMAGE);
                }
            }
            if (combust) {
                level.sendParticles(ParticleTypes.ASH, point.x, point.y, point.z, 24, .38, .55, .38, .12);
                cue(owner, point, Motif.HELLGATE_METEOR, 1.45F, Motion.BURST, 14, stage, 0);
                sound(level, point, SoundEvents.FIRECHARGE_USE, 1.5F, .66F);
                if (target.isAlive()) trueHit(owner, target, Math.max(target.getHealth() + target.getAbsorptionAmount() + 1, 1));
            }
        }));
    }

    static boolean stunned(LivingEntity entity, long now) {
        return entity.getPersistentData().getLong(SOUL_STUN) > now;
    }

    static void collect(ServerPlayer owner, State state, int stage, int remaining) {
        if (state.orbs >= ORBS[stage]) return;
        state.orbs++;
        state.orbitCue=CombatAbilities.sendRangerPhase(owner,state.orbitCue,owner.position(),owner.getYRot(),
                state.orbs,Motif.DAEMON_EMBER,FIRE,remaining,0,Motion.FORM,owner.getId(),stage);
        sound(owner.serverLevel(), owner.position(), SoundEvents.BLAZE_SHOOT, .65F, 1.5F);
    }

    static int maxOrbs(int stage) { return ORBS[stage]; }

    static void close(ServerPlayer owner,State state){
        if(state.orbitCue==0)return;
        CombatAbilities.sendRangerPhase(owner,state.orbitCue,owner.position(),owner.getYRot(),0,
                Motif.DAEMON_EMBER,FIRE,0,0,Motion.FORM,owner.getId(),0);
        state.orbitCue=0;
    }

    static void release(ServerPlayer owner, State state, int stage) {
        close(owner,state);
        var level = owner.serverLevel();
        List<LivingEntity> enemies = level.getEntitiesOfClass(LivingEntity.class, owner.getBoundingBox().inflate(24, 10, 24),
                e -> e.isAlive() && SiegeClassSkills.enemy(e) && owner.hasLineOfSight(e));
        enemies.sort(Comparator.comparingDouble(owner::distanceToSqr));
        long now = level.getGameTime();
        for (int i = 0; i < Math.min(state.orbs, enemies.size()); i++) {
            LivingEntity target = enemies.get(i);
            double angle = i * Math.PI * 2 / state.orbs;
            Vec3 from = owner.position().add(Math.cos(angle) * 2.1, 3, Math.sin(angle) * 2.1);
            state.shots.add(new Fireball(target, from, target.getBoundingBox().getCenter(), now + i * 2L, now + i * 2L + 16, stage));
        }
        state.orbs = 0;
    }

    static void fireballs(ServerPlayer owner, State state, long now) {
        var level = owner.serverLevel();
        for (var it = state.shots.iterator(); it.hasNext();) {
            var ball = it.next();
            if (now < ball.start) continue;
            Vec3 target = ball.target.isAlive() ? ball.target.getBoundingBox().getCenter() : ball.point;
            double t = Math.min(1, (now - ball.start) / 16D);
            Vec3 point = ball.from.lerp(target, t).add(0, Math.sin(Math.PI * t) * 2.5, 0);
            if (now == ball.start) {
                sound(level, point, SoundEvents.BLAZE_SHOOT, 1.1F, .68F);
                CombatAbilities.sendRangerPhase(owner,0,ball.from,owner.getYRot(),1.5F,
                        Motif.DAEMON_EMBER,FIRE,16,0,Motion.TRAJECTORY,ball.target.getId(),ball.stage);
            }
            if (now >= ball.end) {
                it.remove();
                cue(owner, point, Motif.HELLGATE_METEOR, 2.3F + .25F * ball.stage, Motion.BURST, 18, ball.stage, 0);
                sound(level, point, SoundEvents.GENERIC_EXPLODE, 1.2F, .85F);
                for (var victim : level.getEntitiesOfClass(LivingEntity.class, AABB.ofSize(point, 3, 4, 3), SiegeClassSkills::enemy)) {
                    victim.hurt(level.damageSources().indirectMagic(owner, owner), BLAST[ball.stage]);
                    victim.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, ball.stage / 2));
                }
            } else if (now % 2 == 0) {
                level.sendParticles(ParticleTypes.FLAME, point.x, point.y, point.z, 5 + ball.stage, .13, .13, .13, .019);
            }
        }
    }

    static void brand(ServerPlayer owner, int age, int stage) {
        if (age % 4 != 0) return;
        Vec3 side = Vec3.directionFromRotation(0, owner.getYRot()+90).scale(.38);
        if (owner.getMainArm() == net.minecraft.world.entity.HumanoidArm.LEFT) side = side.reverse();
        Vec3 hand = owner.position().add(side).add(owner.getLookAngle().scale(.32)).add(0, 1.16, 0);
        owner.serverLevel().sendParticles(ParticleTypes.FLAME, hand.x, hand.y, hand.z, 3 + stage, .13, .28, .13, .025);
    }

    static void gaze(ServerPlayer owner, int stage) {
        var level = owner.serverLevel();
        long expiry = level.getGameTime() + GAZE_TICKS[stage];
        Vec3 eye = owner.getEyePosition();
        var gaze=CombatAbilities.rangerCue(owner,0,eye,owner.getYRot(),30,Motif.DAEMON_GAZE,
                Tone.VIOLET,22,0,Motion.FAN,0,stage,owner.getXRot());
        CombatAbilities.sendRangerBatch(owner,List.of(gaze));
        sound(level, owner.position(), SoundEvents.WARDEN_ROAR, 1.6F, .73F);
        Vec3 aim=owner.getLookAngle();
        var seen=level.getEntitiesOfClass(Mob.class,AABB.ofSize(eye,60,60,60),
                mob->mob.isAlive()&&SiegeClassSkills.enemy(mob)&&inGaze(eye,aim,mob.getBoundingBox().getCenter())
                        &&owner.hasLineOfSight(mob));
        for (var mob : seen) {
            if (owner.getRandom().nextFloat() >= .10F) continue;
            mob.getPersistentData().putLong(POSSESSED, expiry);
            mob.setTarget(null);
            mob.getNavigation().stop();
            cue(owner, mob.position(), Motif.CREATURE_SHACKLES, 1.1F + stage * .18F, Motion.RISE, 24, stage, mob.getId());
        }
    }

    static boolean inGaze(Vec3 eye,Vec3 aim,Vec3 target){
        Vec3 offset=target.subtract(eye);
        return offset.lengthSqr()<=900&&offset.dot(aim)>=offset.length()*.70710678;
    }

    static void audit(ServerLevel level) {
        if(!axe(new ItemStack(net.minecraft.world.item.Items.STONE_AXE))
                || axe(new ItemStack(net.minecraft.world.item.Items.IRON_SWORD))
                || daemonDamageTaken(100,100)!=1 || daemonDamageTaken(50,100)!=.5F
                || daemonDamageTaken(.01F,100)!=.01F
                || !inGaze(Vec3.ZERO,new Vec3(0,0,1),new Vec3(3,2,7))
                || inGaze(Vec3.ZERO,new Vec3(0,0,1),new Vec3(0,0,-7))
                || inGaze(Vec3.ZERO,new Vec3(0,0,1),new Vec3(0,0,31)))
            throw new IllegalStateException("Daemon weapon or low-health reduction is incorrect");
        var axe=ForgeRegistries.ITEMS.getValue(new net.minecraft.resources.ResourceLocation("spartanweaponry","iron_battleaxe"));
        if(axe==null||!axe(new ItemStack(axe)))throw new IllegalStateException("Daemon battleaxe is unrecognized");
        var source=damageType(level);
        if(!source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_ARMOR)
                || !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_RESISTANCE)
                || !source.is(net.minecraft.tags.DamageTypeTags.BYPASSES_ENCHANTMENTS))
            throw new IllegalStateException("Soulbrand damage must bypass defenses");
    }

    static boolean possessed(LivingEntity entity, long now) {
        return entity.getPersistentData().getLong(POSSESSED) > now;
    }

    static void steer(Mob mob, long now) {
        if (!possessed(mob, now)) {
            if (mob.getPersistentData().contains(POSSESSED)) {
                mob.getPersistentData().remove(POSSESSED);
                mob.setTarget(null);
                mob.getNavigation().stop();
            }
            return;
        }
        LivingEntity target = mob.getTarget();
        if (target == null || !target.isAlive() || !SiegeClassSkills.enemy(target) || possessed(target, now)
                || mob.distanceToSqr(target) > 256) {
            target = mob.level().getEntitiesOfClass(LivingEntity.class, mob.getBoundingBox().inflate(14),
                    e -> e != mob && SiegeClassSkills.enemy(e) && !possessed(e, now)).stream()
                    .min(Comparator.comparingDouble(mob::distanceToSqr)).orElse(null);
            mob.setTarget(target);
        }
        if (target == null) return;
        mob.getLookControl().setLookAt(target);
        mob.getNavigation().moveTo(target, 1.18);
        if (mob.tickCount % 20 == 0 && mob.getBoundingBox().inflate(1.35).intersects(target.getBoundingBox())
                && mob.hasLineOfSight(target)) {
            var attack = mob.getAttribute(Attributes.ATTACK_DAMAGE);
            target.hurt(mob.damageSources().mobAttack(mob), attack == null ? 5 : Math.max(2, (float) attack.getValue()));
        }
    }

    private static net.minecraft.core.Holder<net.minecraft.world.damagesource.DamageType> damageType(ServerLevel level) {
        var registry = level.registryAccess().registryOrThrow(net.minecraft.core.registries.Registries.DAMAGE_TYPE);
        var key = net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DAMAGE_TYPE,
                new net.minecraft.resources.ResourceLocation("classskilltree", "daemon_soul"));
        return registry.getHolderOrThrow(key);
    }

    private static void trueHit(ServerPlayer owner, LivingEntity target, float amount) {
        target.invulnerableTime = 0;
        target.hurt(new DamageSource(damageType(owner.serverLevel()), owner), amount);
    }

    static void cue(ServerPlayer p, Vec3 point, Motif motif, float size, Motion move, int life, int stage, int follow) {
        CombatAbilities.sendRangerPhase(p, 0, point, p.getYRot(), size, motif, FIRE, life, 0, move, follow, stage);
    }

    private static void sound(ServerLevel level, Vec3 point, net.minecraft.sounds.SoundEvent event, float volume, float pitch) {
        level.playSound(null, BlockPos.containing(point), event, SoundSource.PLAYERS, volume, pitch);
    }
}
