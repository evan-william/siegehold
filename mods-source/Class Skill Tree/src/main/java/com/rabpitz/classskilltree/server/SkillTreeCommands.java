package com.rabpitz.classskilltree.server;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.rabpitz.classskilltree.ClassSkillTree;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ClassSkillTree.MOD_ID)
public final class SkillTreeCommands {
    private SkillTreeCommands() {}

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("skilltree")
            .requires(source -> source.hasPermission(2))
            .then(Commands.literal("audit-sevenfold")
                .requires(source -> source.getEntity() == null && source.getServer().getPlayerList().getPlayers().isEmpty())
                .executes(ctx -> CombatAbilities.auditSevenfold(ctx.getSource())))
            .then(Commands.literal("audit-warrior")
                .requires(source -> source.getEntity() == null && source.getServer().getPlayerList().getPlayers().isEmpty())
                .executes(ctx -> WarriorRework.audit(ctx.getSource())))
            .then(Commands.literal("audit-tree-damage")
                .requires(source -> source.getEntity() == null && source.getServer().getPlayerList().getPlayers().isEmpty())
                .executes(ctx -> TreeDamageAudit.run(ctx.getSource())))
            .then(Commands.literal("audit-necromancer")
                .requires(source -> source.getEntity() == null && source.getServer().getPlayerList().getPlayers().isEmpty())
                .executes(ctx -> CombatEchoes.audit(ctx.getSource())))
            .then(Commands.literal("audit-playtest-combat")
                .requires(source -> source.getEntity() == null && source.getServer().getPlayerList().getPlayers().isEmpty())
                .executes(ctx -> PlaytestTechniques.audit(ctx.getSource())))
            .then(Commands.literal("audit-ranger-soul")
                .requires(source -> source.getEntity() == null && source.getServer().getPlayerList().getPlayers().isEmpty())
                .executes(ctx -> RangerDuelistAbilities.audit(ctx.getSource())))
            .then(Commands.literal("audit-creature")
                .executes(ctx -> CreatureCombat.audit(ctx.getSource())))
            .then(Commands.literal("audit-eight-subclasses")
                .requires(source -> source.getEntity() == null && source.getServer().getPlayerList().getPlayers().isEmpty())
                .executes(ctx -> RedesignCombat.audit(ctx.getSource())))
            .then(Commands.literal("preview")
                .then(Commands.argument("specialization", StringArgumentType.word())
                    .executes(ctx -> CombatAbilities.preview(ctx.getSource().getPlayerOrException(),
                            StringArgumentType.getString(ctx, "specialization")))))
            .then(Commands.literal("reset")
                .executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    SkillTreeServer.reset(player);
                    ctx.getSource().sendSuccess(() -> Component.literal("Skill tree reset."), false);
                    return 1;
                }))
            .then(Commands.literal("sync")
                .executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    SkillTreeServer.requestSync(player);
                    ctx.getSource().sendSuccess(() -> Component.literal("Skill tree synced."), false);
                    return 1;
                }))
            .then(Commands.literal("cooldown")
                .then(Commands.literal("reset")
                    .executes(ctx -> {
                        ServerPlayer player = ctx.getSource().getPlayerOrException();
                        SkillTreeEvents.resetPassiveCooldowns(player);
                        SkillTreeServer.requestSync(player);
                        ctx.getSource().sendSuccess(() -> Component.literal("All skill tree cooldowns reset."), false);
                        return 1;
                    })))
            .then(Commands.literal("rebel_rogue_next")
                .executes(ctx -> {
                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                    player.getPersistentData().putBoolean("CSTForceNextRebelSelf", true);
                    ctx.getSource().sendSuccess(() -> Component.literal("Next Mirror Self fade will force Rebel Self once."), false);
                    return 1;
                }))
            .then(Commands.literal("add_level")
                .executes(ctx -> addLevels(ctx.getSource().getPlayerOrException(), 1))
                .then(Commands.argument("amount", IntegerArgumentType.integer(1, 1000))
                    .executes(ctx -> addLevels(ctx.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(ctx, "amount")))))
            .then(Commands.literal("add_levels")
                .executes(ctx -> addLevels(ctx.getSource().getPlayerOrException(), 1))
                .then(Commands.argument("amount", IntegerArgumentType.integer(1, 1000))
                    .executes(ctx -> addLevels(ctx.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(ctx, "amount")))))
            .then(Commands.literal("add_point")
                .executes(ctx -> addPoints(ctx.getSource().getPlayerOrException(), 1))
                .then(Commands.argument("amount", IntegerArgumentType.integer(1, 1000))
                    .executes(ctx -> addPoints(ctx.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(ctx, "amount")))))
            .then(Commands.literal("add_points")
                .executes(ctx -> addPoints(ctx.getSource().getPlayerOrException(), 1))
                .then(Commands.argument("amount", IntegerArgumentType.integer(1, 1000))
                    .executes(ctx -> addPoints(ctx.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(ctx, "amount")))))
            .then(Commands.literal("add_xp")
                .then(Commands.argument("amount", IntegerArgumentType.integer(1, 1000000))
                    .executes(ctx -> addXp(ctx.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(ctx, "amount"))))));
    }

    private static int addLevels(ServerPlayer player, int amount) {
        SkillTreeServer.addLevels(player, amount);
        return amount;
    }

    private static int addPoints(ServerPlayer player, int amount) {
        SkillTreeServer.addPoints(player, amount);
        return amount;
    }

    private static int addXp(ServerPlayer player, int amount) {
        SkillTreeServer.addXp(player, amount);
        SkillTreeServer.requestSync(player);
        return amount;
    }
}
