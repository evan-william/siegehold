package com.rabpitz.classprogression.client;

import com.rabpitz.classprogression.ClassProgression;
import com.rabpitz.classprogression.network.ClassNameTagPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.Team;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ForgeHooksClient;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderNameTagEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = ClassProgression.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ClassNameTags {
    private static final Map<UUID, Label> LABELS = new HashMap<>();
    private static final float SCALE = 0.020f;

    private ClassNameTags() {
    }

    public static void receive(ClassNameTagPacket packet) {
        if (packet.title().isBlank()) {
            LABELS.remove(packet.playerId());
            return;
        }
        int color = switch (packet.path()) {
            case "warrior" -> 0xFFFFCEAA;
            case "archer" -> 0xFFC3E7A7;
            case "mage" -> 0xFFD9C6FF;
            case "rogue" -> 0xFFBBD9EE;
            default -> 0xFFE4D9C4;
        };
        LABELS.put(packet.playerId(), new Label(Component.literal("(" + packet.title() + ")"), color));
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void render(RenderNameTagEvent event) {
        if (event.getResult() == Event.Result.DENY || !(event.getEntity() instanceof AbstractClientPlayer target)
                || event.getContent().getString().isBlank()) {
            return;
        }
        Label label = LABELS.get(target.getUUID());
        if (label == null) return;

        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer viewer = minecraft.player;
        if (viewer == null || !Minecraft.renderNames() || target.isInvisibleTo(viewer)
                || target == minecraft.getCameraEntity()) {
            return;
        }

        var dispatcher = minecraft.getEntityRenderDispatcher();
        double distanceSquared = dispatcher.distanceToSqr(target);
        if (!ForgeHooksClient.isNameplateInRenderDistance(target, distanceSquared)) return;
        if (event.getResult() != Event.Result.ALLOW && !visibleWithName(target, viewer, distanceSquared)) return;

        var pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(0, target.getNameTagOffsetY(), 0);
        pose.mulPose(dispatcher.cameraOrientation());
        pose.scale(-SCALE, -SCALE, SCALE);
        Font font = event.getEntityRenderer().getFont();
        float horizontal = -font.width(label.text()) / 2f;
        // The base Y is the lowest vanilla row, including when a scoreboard objective is displayed.
        float vertical = 12f;
        int background = ((int) (minecraft.options.getBackgroundOpacity(0.20f) * 255f)) << 24;
        font.drawInBatch(label.text(), horizontal, vertical, label.color(), false, pose.last().pose(),
                event.getMultiBufferSource(), Font.DisplayMode.NORMAL, background, event.getPackedLight());
        pose.popPose();
    }

    private static boolean visibleWithName(AbstractClientPlayer target, LocalPlayer viewer, double distanceSquared) {
        int range = target.isDiscrete() ? 32 : 64;
        if (distanceSquared >= range * range) return false;
        Team team = target.getTeam();
        if (team != null) {
            Team viewerTeam = viewer.getTeam();
            return switch (team.getNameTagVisibility()) {
                case ALWAYS -> true;
                case NEVER -> false;
                case HIDE_FOR_OTHER_TEAMS -> viewerTeam == null || team.isAlliedTo(viewerTeam);
                case HIDE_FOR_OWN_TEAM -> viewerTeam == null || !team.isAlliedTo(viewerTeam);
            };
        }
        return !target.isVehicle();
    }

    @SubscribeEvent
    public static void entityLeft(EntityLeaveLevelEvent event) {
        if (event.getLevel().isClientSide() && event.getEntity() instanceof AbstractClientPlayer player) {
            LABELS.remove(player.getUUID());
        }
    }

    @SubscribeEvent
    public static void loggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        LABELS.clear();
    }

    private record Label(Component text, int color) {
    }
}
