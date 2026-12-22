package com.rabpitz.classskilltree.server;

import com.mojang.authlib.GameProfile;
import com.rabpitz.classskilltree.data.SkillTreeDefinitions;
import com.rabpitz.classskilltree.data.TreeSkillDamage;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.HashSet;
import java.util.List;
import java.util.UUID;

final class TreeDamageAudit {
    private record Check(String skill, float input, int coefficient, float minimum, float expected) {}

    private TreeDamageAudit() {}

    static int run(CommandSourceStack source) {
        var ids = new HashSet<String>();
        for (String role : List.of("warrior", "archer", "mage", "rogue")) {
            for (var passive : SkillTreeDefinitions.passivesForPath(role)) {
                ids.add(passive.id());
                String detail = TreeSkillDamage.note(passive.id());
                if (detail.isEmpty() || !passive.description().contains(detail))
                    return fail(source, "missing damage line for " + passive.id());
            }
        }
        if (!ids.equals(TreeSkillDamage.keys())) return fail(source, "damage catalog and Skill Tree have different IDs");
        var durationChecks = java.util.Map.of(
                "warrior_kingdom_emperor_passive", 600, "warrior_banner_of_last_war_passive", 500,
                "warrior_frost_monarch_passive", 300, "warrior_general_quake_passive", 200,
                "archer_royal_formation_passive", 300, "rogue_pirate_armada_passive", 75,
                "warrior_blazing_lion_passive", 100, "rogue_afterimage_massacre_passive", 200,
                "warrior_mountain_blood_passive", 100);
        for (var check : durationChecks.entrySet())
            if (CombatTreeRules.activeTicks(check.getKey()) != check.getValue())
                return fail(source, "incorrect active lifetime for " + check.getKey());
        if (CombatTreeRules.castleRookTicks(true, false) != 362
                || CombatTreeRules.castleRookTicks(false, true) != 162
                || CombatTreeRules.castleRookTicks(false, false) != 122)
            return fail(source, "incorrect Castle Rook travel duration");
        if (!SkillTreeEvents.auditWarriorLifetimes(source.getLevel()))
            return fail(source, "Kingdom Emperor or Banner of Last War ended before their gameplay lifetime");

        var checks = List.of(
                new Check("Heaven Splitter", .5F, TreeSkillDamage.HEAVEN, 4, 4),
                new Check("Heaven Splitter", 1.4F, TreeSkillDamage.HEAVEN, 4, 8.4F),
                new Check("Golem's Vow", 2, TreeSkillDamage.GOLEM_VOW, 2, 4),
                new Check("Golem's Vow linked", 2, TreeSkillDamage.GOLEM_VOW_LINK, 2, 10),
                new Check("Kill All At Once", .25F, TreeSkillDamage.BLINK, 1, 1),
                new Check("Kill All At Once", 3.5F, TreeSkillDamage.BLINK, 1, 7),
                new Check("Dazzling Cut", .5F, TreeSkillDamage.DAZZLE, 7, 7),
                new Check("Dazzling Cut", 2, TreeSkillDamage.DAZZLE, 7, 14),
                new Check("Golem Slam", TreeSkillDamage.GOLEM_SLAM, 100, 0, 3),
                new Check("Shield Crush", TreeSkillDamage.THORNS, 100, 0, 4),
                new Check("Shield Crush linked", TreeSkillDamage.FIRE_THORNS, 100, 0, 7),
                new Check("Mana Implosion", TreeSkillDamage.IMPLOSION, 100, 0, 5));
        var level = source.getLevel();
        var caster = controlledAttacker(level, "3c01db72-bb02-4566-87fb-a72e5ef71130", "TreeDamageAudit");
        for (Check check : checks) {
            var target = EntityType.SPIDER.create(level);
            float rolled = TreeSkillDamage.scaled(check.input, check.coefficient, check.minimum);
            if (target == null) return fail(source, "cannot create controlled damage target");
            float before = target.getHealth();
            boolean landed = CombatAbilities.physicalHit(caster, target, rolled);
            float observed = before - target.getHealth();
            if (Math.abs(rolled - check.expected) > .001F || !landed || Math.abs(observed - check.expected) > .001F)
                return fail(source, check.skill + " expected " + check.expected + " HP, computed " + rolled
                        + ", observed " + observed + " at input " + check.input);
        }
        source.sendSuccess(() -> Component.literal("Skill Tree damage audit passed: " + ids.size()
                + " tooltip entries, " + checks.size() + " formula/health checks, and equipped effect lifetimes."), false);
        return 1;
    }

    static ServerPlayer controlledAttacker(ServerLevel level, String id, String name) {
        var caster = FakePlayerFactory.get(level, new GameProfile(UUID.fromString(id), name));
        var criticalChance = ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation("attributeslib", "crit_chance"));
        if (criticalChance != null) {
            var instance = caster.getAttribute(criticalChance);
            if (instance != null) instance.setBaseValue(0);
        }
        return caster;
    }

    private static int fail(CommandSourceStack source, String issue) {
        source.sendFailure(Component.literal("Skill Tree damage audit failed: " + issue));
        return 0;
    }
}
