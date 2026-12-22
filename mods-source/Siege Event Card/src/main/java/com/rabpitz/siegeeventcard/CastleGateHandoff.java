package com.rabpitz.siegeeventcard;

import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = SiegeEventCard.MOD_ID)
public final class CastleGateHandoff {
    private CastleGateHandoff() {}

    @SubscribeEvent
    public static void register(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("siegegatehandoff")
                .requires(source -> source.hasPermission(2))
                .then(Commands.argument("king", EntityArgument.entity()).executes(ctx -> {
                    if (!(ctx.getSource().getEntity() instanceof Mob attacker)
                            || !attacker.getTags().contains("PVEMainGateHandoffNow")
                            || !(EntityArgument.getEntity(ctx, "king") instanceof LivingEntity king)
                            || !king.isAlive() || !king.getTags().contains("PVEKing")) return 0;
                    attacker.getNavigation().stop();
                    attacker.setLastHurtByMob(king);
                    attacker.setTarget(king);
                    if (!attacker.getTags().contains("PVEFlying")) attacker.getNavigation().moveTo(king, 1.05D);
                    return 1;
                })));
    }

    @SubscribeEvent
    public static void preventBacktracking(LivingChangeTargetEvent event) {
        LivingEntity target = event.getNewTarget();
        if (target == null || !target.getTags().contains("PVEGateLure")
                || !(event.getEntity().level() instanceof ServerLevel level)) return;
        var tags = event.getEntity().getTags();
        if (tags.contains("PVEEnemy") && (tags.contains("PVEMainGateRelayed") || tags.contains("PVEFlankerExtraEnemy"))
                && CardServer.score(level, "#GateBreached", "PVE") > 0) event.setCanceled(true);
    }
}
