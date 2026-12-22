package com.rabpitz.siegeeventcard;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Locale;

@Mod.EventBusSubscriber(modid = SiegeEventCard.MOD_ID)
public final class CardCommands {
    private CardCommands() {
    }

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("reputation")
                .executes(ctx -> {
                    ReputationNetwork.sync(ctx.getSource().getPlayerOrException(), true, "");
                    return 1;
                })
                .then(Commands.literal("set")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("faction", StringArgumentType.word())
                                .then(Commands.argument("value", IntegerArgumentType.integer(-1000, 1000))
                                        .executes(ctx -> setReputation(ctx.getSource(),
                                                StringArgumentType.getString(ctx, "faction"),
                                                IntegerArgumentType.getInteger(ctx, "value")))))));
        event.getDispatcher().register(Commands.literal("siegeeventcard")
                .then(Commands.literal("audit_raid_expansion")
                        .requires(source -> source.hasPermission(2))
                        .executes(ctx -> RaidSpecialUnits.audit(ctx.getSource())))
                .then(Commands.literal("audit_dragon_guard")
                        .requires(source -> source.hasPermission(2))
                        .executes(ctx -> DragonGuard.audit(ctx.getSource())))
                .then(Commands.literal("audit_special_laws")
                        .requires(source -> source.hasPermission(2))
                        .executes(ctx -> SpecialCardRuntime.auditRules(ctx.getSource())))
                .then(Commands.literal("audit_warbrand_siege")
                        .requires(source -> source.hasPermission(2))
                        .executes(ctx -> WarbrandSiege.audit(ctx.getSource())))
                .then(Commands.literal("spawn_warbrand_engineer")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("ballista").executes(ctx -> WarbrandSiege.spawn(ctx.getSource(), true)))
                        .then(Commands.literal("catapult").executes(ctx -> WarbrandSiege.spawn(ctx.getSource(), false))))
                .then(Commands.literal("spawn_defender_engineer")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("ballista").executes(ctx -> WarbrandSiege.spawnDefender(ctx.getSource(), true)))
                        .then(Commands.literal("catapult").executes(ctx -> WarbrandSiege.spawnDefender(ctx.getSource(), false))))
                .then(Commands.literal("bind_raid_artillery")
                        .requires(source -> source.hasPermission(2))
                        .executes(ctx -> RaidArtillery.bind(ctx.getSource())))
                .then(Commands.literal("audit_raid_artillery")
                        .requires(source -> source.hasPermission(2))
                        .executes(ctx -> RaidArtillery.audit(ctx.getSource())))
                .then(Commands.literal("audit_raid_tactics")
                        .requires(source -> source.hasPermission(2))
                        .executes(ctx -> RaidTactics.audit(ctx.getSource())))
                .then(Commands.literal("audit_admin")
                        .requires(source -> source.hasPermission(2))
                        .executes(ctx -> SiegeAdmin.audit(ctx.getSource())))
                .then(Commands.literal("checkpoint")
                        .requires(source -> source.hasPermission(2))
                        .executes(ctx -> CardServer.checkpoint(ctx.getSource())))
                .then(Commands.literal("open")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            CardServer.requestOpen(player);
                            return 1;
                        }))
                .then(Commands.literal("vote")
                        .then(Commands.argument("card", IntegerArgumentType.integer(1, 4))
                                .executes(ctx -> {
                                    CardServer.vote(ctx.getSource().getPlayerOrException(), IntegerArgumentType.getInteger(ctx, "card") - 1);
                                    return 1;
                                })))
                .then(Commands.literal("debt")
                        .then(Commands.literal("pay")
                                .executes(ctx -> SpecialCardRuntime.payDebt(ctx.getSource().getPlayerOrException())))
                        .then(Commands.literal("status")
                                .executes(ctx -> {
                                    ctx.getSource().sendSuccess(() -> Component.literal(
                                            SpecialCardRuntime.debtStatus(ctx.getSource().getLevel())), false);
                                    return 1;
                                })))
                .then(Commands.literal("reset")
                        .requires(source -> source.hasPermission(2))
                        .executes(ctx -> {
                            CardServer.reset(ctx.getSource().getLevel());
                            ctx.getSource().sendSuccess(() -> Component.literal("Siege event card state reset."), true);
                            return 1;
                        }))
                .then(Commands.literal("interval")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.argument("waves", IntegerArgumentType.integer(1, 3))
                                .executes(ctx -> CardServer.setInterval(
                                        ctx.getSource(), IntegerArgumentType.getInteger(ctx, "waves")))))
                .then(Commands.literal("count")
                        .executes(ctx -> {
                            ctx.getSource().sendSuccess(() -> Component.literal("Siege Event Card registry: " + CardRegistry.all().size() + " cards."), false);
                            return CardRegistry.all().size();
                        }))
                .then(Commands.literal("audit")
                        .requires(source -> source.hasPermission(2))
                        .executes(ctx -> {
                            ctx.getSource().sendSuccess(() -> Component.literal(CardServer.auditSummary()), true);
                            return CardRegistry.all().size();
                        }))
                .then(Commands.literal("reputation")
                        .then(Commands.literal("open")
                                .executes(ctx -> {
                                    ReputationNetwork.sync(ctx.getSource().getPlayerOrException(), true, "");
                                    return 1;
                                }))
                        .then(Commands.literal("set")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.argument("faction", StringArgumentType.word())
                                        .then(Commands.argument("value", IntegerArgumentType.integer(-1000, 1000))
                                                .executes(ctx -> setReputation(ctx.getSource(),
                                                        StringArgumentType.getString(ctx, "faction"),
                                                        IntegerArgumentType.getInteger(ctx, "value"))))))
                        .then(Commands.literal("offer")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.argument("faction", StringArgumentType.word())
                                        .executes(ctx -> forceOffer(ctx.getSource(), StringArgumentType.getString(ctx, "faction")))))
                        .then(Commands.literal("ally")
                                .requires(source -> source.hasPermission(2))
                                .then(Commands.argument("faction", StringArgumentType.word())
                                        .executes(ctx -> forceAlliance(ctx.getSource(), StringArgumentType.getString(ctx, "faction")))))
                        .then(Commands.literal("request")
                                .then(Commands.argument("faction", StringArgumentType.word())
                                        .executes(ctx -> ReputationRuntime.requestAlliance(
                                                ctx.getSource().getPlayerOrException(),
                                                SiegeFaction.byName(StringArgumentType.getString(ctx, "faction"))))))
                        .then(Commands.literal("accept")
                                .then(Commands.argument("faction", StringArgumentType.word())
                                        .executes(ctx -> ReputationRuntime.acceptAlliance(
                                                ctx.getSource().getPlayerOrException(),
                                                SiegeFaction.byName(StringArgumentType.getString(ctx, "faction"))))))
                        .then(Commands.literal("reject")
                                .then(Commands.argument("faction", StringArgumentType.word())
                                        .executes(ctx -> ReputationRuntime.rejectAlliance(
                                                ctx.getSource().getPlayerOrException(),
                                                SiegeFaction.byName(StringArgumentType.getString(ctx, "faction"))))))
                        .then(Commands.literal("break")
                                .executes(ctx -> ReputationRuntime.breakAlliance(ctx.getSource().getPlayerOrException())))
                        .then(Commands.literal("betray")
                                .executes(ctx -> ReputationRuntime.betrayAlliance(ctx.getSource().getPlayerOrException())))
                        .then(Commands.literal("gift")
                                .then(Commands.literal("accept")
                                        .executes(ctx -> ReputationRuntime.respondToAllianceGift(
                                                ctx.getSource().getPlayerOrException(), true)))
                                .then(Commands.literal("reject")
                                        .executes(ctx -> ReputationRuntime.respondToAllianceGift(
                                                ctx.getSource().getPlayerOrException(), false)))))
                .then(Commands.literal("force")
                        .requires(source -> source.hasPermission(2))
                        .then(Commands.literal("normal")
                                .then(Commands.argument("rarity", StringArgumentType.word())
                                        .executes(ctx -> forceRarity(ctx.getSource(), false,
                                                StringArgumentType.getString(ctx, "rarity")))))
                        .then(Commands.literal("special")
                                .then(Commands.argument("rarity", StringArgumentType.word())
                                        .executes(ctx -> forceRarity(ctx.getSource(), true,
                                                StringArgumentType.getString(ctx, "rarity")))))
                        .then(Commands.literal("card")
                                .then(Commands.argument("rule", StringArgumentType.word())
                                        .executes(ctx -> forceCard(ctx.getSource(),
                                                StringArgumentType.getString(ctx, "rule")))))
                        .then(Commands.literal("raid")
                                .then(Commands.argument("mode", StringArgumentType.word())
                                        .executes(ctx -> forceRaid(ctx.getSource(),
                                                StringArgumentType.getString(ctx, "mode")))))
                        .then(Commands.literal("law")
                                .then(Commands.argument("rule", StringArgumentType.word())
                                        .executes(ctx -> forceRule(ctx.getSource(),
                                                StringArgumentType.getString(ctx, "rule"), true))))
                        .then(Commands.literal("clear_law")
                                .then(Commands.argument("rule", StringArgumentType.word())
                                        .executes(ctx -> forceRule(ctx.getSource(),
                                                StringArgumentType.getString(ctx, "rule"), false)))))
                .then(Commands.literal("diplomacy")
                        .then(Commands.literal("betray_random")
                                .requires(source -> source.hasPermission(2))
                                .executes(ctx -> SpecialCardRuntime.forceRandomBetrayal(ctx.getSource())))
                        .then(Commands.literal("surrender")
                                .then(Commands.literal("try")
                                        .requires(source -> source.hasPermission(2))
                                        .executes(ctx -> SpecialCardRuntime.tryTriggerSurrender(ctx.getSource())))
                                .then(Commands.literal("accept")
                                        .requires(source -> source.getEntity() instanceof ServerPlayer)
                                        .executes(ctx -> SpecialCardRuntime.respondToSurrender(
                                                ctx.getSource().getPlayerOrException(), true)))
                                .then(Commands.literal("reject")
                                        .requires(source -> source.getEntity() instanceof ServerPlayer)
                                        .executes(ctx -> SpecialCardRuntime.respondToSurrender(
                                                ctx.getSource().getPlayerOrException(), false))))));
    }

    private static int setReputation(net.minecraft.commands.CommandSourceStack source, String name, int value) {
        SiegeFaction faction = SiegeFaction.byName(name);
        if (faction == null) {
            source.sendFailure(Component.literal("Unknown faction: " + name));
            return 0;
        }
        CardSavedData data = CardSavedData.get(source.getLevel());
        ReputationRuntime.setReputation(source.getLevel(), data, faction, value, "admin command");
        if (value > -600) {
            data.enragedFactions.remove(faction.id());
            data.setDirty();
            ReputationNetwork.broadcast(source.getLevel(), faction.displayName() + " admin state refreshed.");
        }
        confirm(source, faction.displayName() + " reputation set to " + value + ".");
        return value;
    }

    private static int forceOffer(net.minecraft.commands.CommandSourceStack source, String name) {
        SiegeFaction faction = SiegeFaction.byName(name);
        if (faction == null) {
            source.sendFailure(Component.literal("Unknown faction: " + name));
            return 0;
        }
        CardSavedData data = CardSavedData.get(source.getLevel());
        data.factionReputation.put(faction.id(), Math.max(750, ReputationRuntime.reputation(data, faction)));
        data.allianceOffer = faction.id();
        data.setDirty();
        CardServer.broadcastState(source.getLevel(), data, faction.displayName() + " alliance offer forced for testing.");
        ReputationNetwork.broadcast(source.getLevel(), faction.displayName() + " alliance offer forced for testing.");
        confirm(source, "Alliance offer forced: " + faction.displayName());
        return 1;
    }

    private static int forceAlliance(net.minecraft.commands.CommandSourceStack source, String name) {
        SiegeFaction faction = SiegeFaction.byName(name);
        if (faction == null) {
            source.sendFailure(Component.literal("Unknown faction: " + name));
            return 0;
        }
        CardSavedData data = CardSavedData.get(source.getLevel());
        data.activeAlliance = faction.id();
        data.allianceOffer = 0;
        data.enragedFactions.remove(faction.id());
        data.factionReputation.put(faction.id(), Math.max(800, ReputationRuntime.reputation(data, faction)));
        data.modifierVersion++;
        data.setDirty();
        CardServer.broadcastState(source.getLevel(), data, faction.displayName() + " alliance forced for testing.");
        ReputationNetwork.broadcast(source.getLevel(), faction.displayName() + " alliance forced for testing.");
        confirm(source, "Active alliance forced: " + faction.displayName());
        return 1;
    }

    private static int forceRarity(net.minecraft.commands.CommandSourceStack source, boolean special, String rarity) {
        String normalized = normalizeRarity(rarity);
        if (normalized.isBlank()) {
            source.sendFailure(Component.literal("Rarity must be common, uncommon, rare, epic, mythic, or infernal."));
            return 0;
        }
        CardSavedData data = CardSavedData.get(source.getLevel());
        if (special) data.forcedSpecialRarity = normalized;
        else data.forcedNormalRarity = normalized;
        data.setDirty();
        confirm(source, "Next " + (special ? "special" : "normal")
                + " draft will contain at least one " + normalized + " card.");
        return 1;
    }

    private static int forceCard(net.minecraft.commands.CommandSourceStack source, String name) {
        SpecialRule rule;
        try {
            rule = SpecialRule.valueOf(name.trim().toUpperCase(Locale.ROOT).replace('-', '_'));
        } catch (IllegalArgumentException exception) {
            source.sendFailure(Component.literal("Unknown special card law: " + name));
            return 0;
        }
        if (rule == SpecialRule.NONE) {
            source.sendFailure(Component.literal("NONE is not a card."));
            return 0;
        }
        CardSavedData data = CardSavedData.get(source.getLevel());
        data.appliedIds.removeIf(id -> {
            EventCard card = CardRegistry.byId(id);
            return card != null && card.specialRule() == rule;
        });
        data.forcedSpecialRule = rule.name();
        data.setDirty();
        confirm(source, "Next card council, normal or special, will contain "
                + rule.name().replace('_', ' ') + ".");
        return 1;
    }
    private static int forceRule(net.minecraft.commands.CommandSourceStack source, String name, boolean enabled) {
        SpecialRule rule;
        try {
            rule = SpecialRule.valueOf(name.trim().toUpperCase(Locale.ROOT).replace('-', '_'));
        } catch (IllegalArgumentException exception) {
            source.sendFailure(Component.literal("Unknown special law: " + name));
            return 0;
        }
        if (rule == SpecialRule.NONE) {
            source.sendFailure(Component.literal("NONE is not an activatable special law."));
            return 0;
        }
        CardSavedData data = CardSavedData.get(source.getLevel());
        SpecialCardRuntime.setRule(source.getLevel(), data, rule, enabled);
        CardServer.broadcastState(source.getLevel(), data,
                rule.name().replace('_', ' ') + (enabled ? " enacted for testing." : " cleared for testing."));
        confirm(source, "Special law " + rule.name() + (enabled ? " enabled." : " disabled."));
        return 1;
    }

    private static int forceRaid(net.minecraft.commands.CommandSourceStack source, String mode) {
        CardSavedData data = CardSavedData.get(source.getLevel());
        switch (mode.toLowerCase(java.util.Locale.ROOT)) {
            case "normal" -> data.forcedRaidMode = 1;
            case "twin", "collab", "collaboration" -> data.forcedRaidMode = 2;
            case "civil", "civil_war" -> data.forcedRaidMode = 3;
            case "alliance", "alliance_aid", "aid" -> data.forceAllianceAid = true;
            default -> {
                source.sendFailure(Component.literal("Mode: normal, twin, civil, or alliance_aid."));
                return 0;
            }
        }
        data.setDirty();
        confirm(source, "Next compatible raid forced: " + mode);
        return 1;
    }

    private static void confirm(net.minecraft.commands.CommandSourceStack source, String message) {
        Component text = Component.literal("[Siege Test] " + message).withStyle(net.minecraft.ChatFormatting.YELLOW);
        if (source.getEntity() instanceof ServerPlayer player) player.sendSystemMessage(text);
        else source.sendSuccess(() -> text, false);
    }
    private static String normalizeRarity(String value) {
        return switch (value.toLowerCase(java.util.Locale.ROOT)) {
            case "common" -> "Common";
            case "uncommon" -> "Uncommon";
            case "rare" -> "Rare";
            case "epic" -> "Epic";
            case "mythic" -> "Mythic";
            case "infernal" -> "Infernal";
            default -> "";
        };
    }
}
