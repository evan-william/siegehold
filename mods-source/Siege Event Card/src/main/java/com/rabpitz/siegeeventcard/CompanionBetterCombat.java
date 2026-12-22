package com.rabpitz.siegeeventcard;

import net.bettercombat.BetterCombat;
import net.bettercombat.api.AttackHand;
import net.bettercombat.api.WeaponAttributes;
import net.bettercombat.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.bettercombat.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.bettercombat.logic.AnimatedHand;
import net.bettercombat.logic.PlayerAttackHelper;
import net.bettercombat.logic.PlayerAttackProperties;
import net.bettercombat.network.Packets;
import net.bettercombat.utils.SoundHelper;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.UUID;
import java.util.WeakHashMap;

final class CompanionBetterCombat {
    private static final WeakHashMap<CompanionPlayer, Sequence> SEQUENCES = new WeakHashMap<>();
    private static final UUID DAMAGE_MODIFIER = UUID.fromString("b80fda38-0dc7-48fc-88e3-c32cb4aa13fa");

    private CompanionBetterCombat() {}

    private static final class Sequence {
        private ItemStack mainHand = ItemStack.EMPTY;
        private int combo;
        private long nextSwing;
        private long resetCombo;
        private Swing swing;
    }

    private record Swing(AttackHand hand, UUID target, long impact, boolean sneak) {}

    static double reach(CompanionPlayer bot) {
        var attributes = net.bettercombat.logic.WeaponRegistry.getAttributes(bot.getMainHandItem());
        return attributes == null ? Math.sqrt(7) : attributes.attackRange();
    }

    static boolean begin(CompanionPlayer bot, LivingEntity target, long now, boolean sneak) {
        var sequence = SEQUENCES.computeIfAbsent(bot, unused -> new Sequence());
        if (sequence.mainHand != bot.getMainHandItem() || now >= sequence.resetCombo) sequence.combo = 0;
        sequence.mainHand = bot.getMainHandItem();
        var hand = PlayerAttackHelper.getCurrentAttack(bot, sequence.combo);
        if (hand == null) return false;
        if (now < sequence.nextSwing) return true;
        float duration = PlayerAttackHelper.getAttackCooldownTicksCapped(bot);
        float upswing = Math.min(.95F, Math.max(.05F, (float) hand.upswingRate()));
        int windup = Math.max(1, Math.round(duration * upswing));
        sequence.nextSwing = now + Math.max(windup + 1, Math.round(duration));
        sequence.resetCombo = now + Math.max(20, Math.round(duration * BetterCombat.config.combo_reset_rate));
        sequence.swing = new Swing(hand, target.getUUID(), now + windup, sneak);
        bot.lookAt(EntityAnchorArgument.Anchor.EYES, target.getBoundingBox().getCenter());
        var animation = new Packets.AttackAnimation(bot.getId(), AnimatedHand.from(hand.isOffHand(), hand.attributes().isTwoHanded()),
                hand.attack().animation(), duration, upswing);
        for (var viewer : PlayerLookup.tracking(bot)) {
            if (!(viewer instanceof CompanionPlayer)) ServerPlayNetworking.send(viewer, Packets.AttackAnimation.ID, animation.write());
        }
        return true;
    }

    static boolean finishWindup(CompanionPlayer bot, long now) {
        var sequence = SEQUENCES.get(bot);
        if (sequence == null || sequence.swing == null) return false;
        var strike = sequence.swing;
        if (now < strike.impact()) return true;
        sequence.swing = null;
        var hand = strike.hand();
        var held = hand.isOffHand() ? bot.getOffhandItem() : bot.getMainHandItem();
        if (held != hand.itemStack() || now > strike.impact() + 10 || bot.isUsingItem()) return true;
        var level = bot.serverLevel();
        if (level.getEntity(strike.target()) instanceof LivingEntity original && validTarget(bot, original))
            bot.lookAt(EntityAnchorArgument.Anchor.EYES, original.getBoundingBox().getCenter());
        SoundHelper.playSound(level, bot, hand.attack().swingSound());
        double reach = hand.attributes().attackRange();
        var aim = bot.getLookAngle();
        var origin = bot.getEyePosition();
        var targets = level.getEntitiesOfClass(LivingEntity.class, bot.getBoundingBox().inflate(reach),
                target -> inStrike(origin, aim, target, hand.attack(), reach) && validTarget(bot, target));
        targets.sort(Comparator.comparingDouble(bot::distanceToSqr));
        ((PlayerAttackProperties) (net.minecraft.server.level.ServerPlayer) bot).setComboCount(sequence.combo++);
        if (targets.isEmpty()) {
            bot.resetAttackStrengthTicker();
            return true;
        }
        var attack = bot.getAttribute(Attributes.ATTACK_DAMAGE);
        double damage = hand.attack().damageMultiplier() * PlayerAttackHelper.getDualWieldingAttackDamageMultiplier(bot, hand);
        if (BetterCombat.config.allow_reworked_sweeping && targets.size() > 1) {
            float max = BetterCombat.config.reworked_sweeping_maximum_damage_penalty;
            int extra = Math.max(1, BetterCombat.config.reworked_sweeping_extra_target_count);
            damage *= 1 - Math.min(max, max / extra * (targets.size() - 1));
        }
        int charge = bot.meleeCharge();
        bot.setShiftKeyDown(strike.sneak());
        try {
            if (hand.isOffHand()) PlayerAttackHelper.setAttributesForOffHandAttack(bot, true);
            if (attack != null) attack.addTransientModifier(new AttributeModifier(DAMAGE_MODIFIER, "Companion weapon combo",
                    damage - 1, AttributeModifier.Operation.MULTIPLY_TOTAL));
            for (var target : targets) {
                if (!validTarget(bot, target)) continue;
                bot.meleeCharge(charge);
                float health = target.getHealth() + target.getAbsorptionAmount();
                bot.attack(target);
                if (target.getHealth() + target.getAbsorptionAmount() < health)
                    SoundHelper.playSound(level, target, hand.attack().impactSound());
            }
        } finally {
            bot.resetAttackStrengthTicker();
            if (attack != null) attack.removeModifier(DAMAGE_MODIFIER);
            if (hand.isOffHand()) PlayerAttackHelper.setAttributesForOffHandAttack(bot, false);
            bot.setShiftKeyDown(false);
        }
        return true;
    }

    static void cancel(CompanionPlayer bot) {
        var sequence = SEQUENCES.get(bot);
        if (sequence != null) sequence.swing = null;
    }

    private static boolean inStrike(Vec3 origin, Vec3 direction, LivingEntity target,
                                    WeaponAttributes.Attack attack, double reach) {
        var box = target.getBoundingBox();
        var closest = new Vec3(Mth.clamp(origin.x, box.minX, box.maxX), Mth.clamp(origin.y, box.minY, box.maxY),
                Mth.clamp(origin.z, box.minZ, box.maxZ));
        if (origin.distanceToSqr(closest) > reach * reach) return false;
        if (attack.hitbox() == WeaponAttributes.HitBoxShape.FORWARD_BOX || attack.angle() <= 0)
            return box.inflate(.28).clip(origin, origin.add(direction.scale(reach))).isPresent();
        Vec3 offset = box.getCenter().subtract(origin);
        if (attack.hitbox() == WeaponAttributes.HitBoxShape.HORIZONTAL_PLANE) {
            offset = offset.multiply(1, 0, 1);
            direction = direction.multiply(1, 0, 1).normalize();
        }
        return offset.lengthSqr() < .04 || offset.normalize().dot(direction) >= Math.cos(Math.toRadians(attack.angle() * .5));
    }

    private static boolean validTarget(CompanionPlayer bot, LivingEntity entity) {
        return entity.isAlive() && entity.getTags().contains("PVEEnemy") && !bot.isAlliedTo(entity) && bot.hasLineOfSight(entity);
    }
}
