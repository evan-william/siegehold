package com.rabpitz.classskilltree.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.rabpitz.classskilltree.data.SkillTreeState;
import com.rabpitz.classskilltree.network.RequestSkillTreePacket;
import com.rabpitz.classskilltree.network.CombatPackets;
import com.rabpitz.classskilltree.network.SkillTreeNetwork;
import com.rabpitz.classskilltree.registry.ModEntityTypes;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class SkillTreeClient {
    public static final KeyMapping OPEN_TREE = new KeyMapping("key.classskilltree.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, "key.categories.classskilltree");
    private static KeyMapping combatBinding(String name, int key) {
        return new KeyMapping("key.classskilltree." + name, InputConstants.Type.KEYSYM, key, "key.categories.classskilltree");
    }

    private static final KeyMapping[] COMBAT = {
            combatBinding("cast", GLFW.GLFW_KEY_J), combatBinding("spec_q", GLFW.GLFW_KEY_LEFT_BRACKET),
            combatBinding("specialization", GLFW.GLFW_KEY_RIGHT_BRACKET), combatBinding("tree_1", GLFW.GLFW_KEY_N),
            combatBinding("tree_2", GLFW.GLFW_KEY_COMMA), combatBinding("tree_3", GLFW.GLFW_KEY_PERIOD),
            combatBinding("creature_ultimate", GLFW.GLFW_KEY_BACKSLASH)
    };

    static String creatureKey(int slot) { return combatKey(slot == 3 ? 6 : slot >= 4 ? slot - 1 : slot); }

    static String combatKey(int slot) {
        return COMBAT[slot].isUnbound() ? "" : COMBAT[slot].getTranslatedKeyMessage().getString();
    }

    public static String specializationPreview(String specialization) {
        if (com.rabpitz.classskilltree.data.CreatureSkills.has(specialization)) {
            var text = new StringBuilder();
            for (String[] row : specializationSkills(specialization)) text.append("\n\n").append(row[0]).append("\n").append(row[1]);
            return text.toString();
        }
        return com.rabpitz.classskilltree.data.CombatAbilityCatalog.preview(specialization, SkillTreeClient::combatKey);
    }

    public static String[][] specializationSkills(String specialization) {
        if (com.rabpitz.classskilltree.data.CreatureSkills.has(specialization))
            return com.rabpitz.classskilltree.data.CreatureSkills.tooltips(specialization, SkillTreeClient::creatureKey);
        var kit = com.rabpitz.classskilltree.data.CombatAbilityCatalog.kit(specialization);
        String[][] list = new String[kit.size()][6];
        for (int slot = 0; slot < kit.size(); slot++) {
            var ability = kit.get(slot);
            String key = combatKey(slot);
            list[slot][0] = key.isEmpty() ? ability.name() : key + " / " + ability.name();
            list[slot][1] = ability.description() + "\n\n" + ability.timing();
            var evolution = com.rabpitz.classskilltree.data.SkillEvolution.get(specialization, slot);
            for (int level = 1; level <= 4; level++) {
                list[slot][level + 1] = specialization.equals("necromancer") ? necromancerUpgrade(slot, level)
                        : ability.program().equals("warrior_silk_volley") ? silkbladeUpgrade(level)
                        : ability.program().startsWith("redesign_") ? redesignUpgrade(specialization, slot, level)
                        : ability.program().startsWith("ranger_") || ability.program().startsWith("soul_eater_")
                        ? rangerVisualDescription(ability.program(), level)
                        : ability.damage().isEmpty() ? evolution.description(level)
                        : com.rabpitz.classskilltree.data.CombatAbilityCatalog.damageUpgrade(ability, level);
            }
        }
        return list;
    }

    public static long soulBalance() { return CombatHud.soulBalance(); }

    public static java.util.Map<String, Double> creatureStats() { return CreatureAppearance.stats(); }

    public static java.util.Map<String, Double> activeCombatStats() { return CombatAssetEffects.royalShieldStats(); }

    private static String redesignUpgrade(String kit, int slot, int rank) {
        String[] layers = switch (kit) {
            case "windblade" -> switch (slot) {
                case 0 -> new String[]{"Blade sockets and a helix", "Switchback pivot ring", "Split vanes"};
                case 1 -> new String[]{"Wind flags", "Braided ribbons", "Wind gates"};
                default -> new String[]{"Counter-rotating raptor band", "Lightning feathers", "Nested vortex eyes"};
            };
            case "trailwarden" -> switch (slot) {
                case 0 -> new String[]{"Thorn collar", "Seed network", "Echo petals"};
                case 1 -> new String[]{"Moss sprouts", "Arched vines", "Returning tendrils"};
                default -> new String[]{"Thorn fence", "Antler spirit", "Opening bloom roots"};
            };
            case "siege_marksman" -> switch (slot) {
                case 0 -> new String[]{"Shedding steel plates", "Compression rings", "Planted steel spikes"};
                case 1 -> new String[]{"Flange chain", "Rotating gear boundary", "Opening prongs"};
                default -> new String[]{"Crank and gears", "Floating aim collar", "Spectral bolt"};
            };
            case "arcane_artillerist" -> switch (slot) {
                case 0 -> new String[]{"Orbiting tablets", "Pre-bolt guide", "Triangular relay"};
                case 1 -> new String[]{"Orbiting facets", "Color-shifting beams", "Six refractions"};
                default -> new String[]{"Satellite halo", "Prismatic flare", "Focusing lens"};
            };
            case "assassin" -> switch (slot) {
                case 0 -> new String[]{"Debt needles", "Hidden eye", "Parallel slits"};
                case 1 -> new String[]{"Ground scar", "Retraced slash", "Crossed wound"};
                default -> new String[]{"Silhouette needles", "Blackout eye", "Peeling shutters"};
            };
            case "shadow_shinobi" -> switch (slot) {
                case 0 -> new String[]{"Ink footprint", "Ink seal", "Double stamp"};
                case 1 -> new String[]{"Ink ripples", "Separated steps", "Shadow blade"};
                default -> new String[]{"Paper streamers", "Lantern mask", "Returning silhouettes"};
            };
            case "poisoner" -> switch (slot) {
                case 0 -> new String[]{"Ink zigzags", "Rising bubbles", "Paired vipers"};
                case 1 -> new String[]{"Twin bottles", "Healing drops", "Opening glass rings"};
                default -> new String[]{"Glass panels", "Pollen bridges", "Terrace blooms"};
            };
            case "trapmaster" -> switch (slot) {
                case 0 -> new String[]{"Alarm bell", "Petaled snare", "Silk web"};
                case 1 -> new String[]{"Crossing gear", "Paired currents", "Light cross"};
                default -> new String[]{"Tile gears", "Row telegraphs", "Quarter-turn floor"};
            };
            default -> throw new IllegalArgumentException("Unknown redesign kit " + kit);
        };
        return "Lv." + rank + " / " + (rank == 1 ? "Base model and cast animation." : layers[rank - 2] + ".");
    }

    private static String rangerVisualDescription(String program, int rank) {
        String model = switch (program) {
            case "ranger_horizon" -> "Crossbow";
            case "ranger_far" -> "Magic bolt";
            case "ranger_skyline" -> "Arrow orbit";
            case "ranger_signal" -> "Signal banner";
            case "ranger_echo" -> "Echo bow";
            case "ranger_salute" -> "Salute cannon";
            case "soul_eater_slash" -> "Blue flame crescent";
            case "soul_eater_reap" -> "Soul trail";
            default -> "Soul mantle";
        };
        String step = switch (rank) {
            case 1 -> "Base silhouette.";
            case 2 -> "Adds a moving side structure.";
            case 3 -> "Adds a second layer to the moving effect.";
            default -> "Adds the final animated layer.";
        };
        return "Lv." + rank + " / " + model + ". " + step;
    }

    private static String silkbladeUpgrade(int level) {
        String prefix = "Lv." + level + " / ";
        return prefix + switch (level) {
            case 1 -> "A broad enamel silkblade pierces the target.";
            case 2 -> "A longer blade unfurls two silk streamers as it flies.";
            case 3 -> "Two rotating gold rings coil around the blade and its trailing silk.";
            default -> "A larger rose-gold blade scatters seven petals after piercing.";
        };
    }

    private static String necromancerUpgrade(int slot, int level) {
        String prefix = "Lv." + level + " / ";
        return switch (slot) {
            case 0 -> prefix + "Raise up to " + new int[]{12, 14, 16, 20}[level - 1] + " Recruits for 25s.";
            case 1 -> prefix + "Order your risen Recruits for 7s. Each upgrade reduces the base cooldown by 5%.";
            default -> prefix + "Risen Recruits gain +" + 10 * level + "% damage, damage reduction, and movement speed.";
        };
    }

    static String equippedKey(String id) {
        int index = lastState == null ? -1 : lastState.equippedPassives.indexOf(id);
        if (index < 0 || index >= 3) return "its equipped slot key";
        String key = combatKey(index + 3);
        return key.isEmpty() ? "its equipped slot key" : key;
    }
    private static boolean manualOpenPending;
    private static SkillTreeState lastState;

    private SkillTreeClient() {}

    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(OPEN_TREE);
        for (KeyMapping key : COMBAT) event.register(key);
        MinecraftForge.EVENT_BUS.register(new RuntimeEvents());
    }

    @SubscribeEvent
    public static void registerOverlay(RegisterGuiOverlaysEvent event) {
        event.registerAbove(VanillaGuiOverlay.PLAYER_HEALTH.id(), "combat_slots",
                (forgeGui, graphics, tick, width, height) -> CombatHud.draw(graphics, width, height));
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntityTypes.MIRROR_SELF.get(), MirrorSelfRenderer::new);
    }

    @SubscribeEvent
    public static void loadCombatAssets(FMLClientSetupEvent event) {
        event.enqueueWork(CombatMeshes::preload);
    }

    @SubscribeEvent
    public static void registerPlayerLayers(EntityRenderersEvent.AddLayers event) {
        for (String skin : event.getSkins()) {
            if (!(event.getSkin(skin) instanceof PlayerRenderer renderer)) continue;
            renderer.addLayer(new RenderLayer<AbstractClientPlayer, PlayerModel<AbstractClientPlayer>>(renderer) {
                @Override
                public void render(com.mojang.blaze3d.vertex.PoseStack pose,
                                   net.minecraft.client.renderer.MultiBufferSource buffers, int light,
                                   AbstractClientPlayer player, float limbSwing, float limbAmount, float partial,
                                   float age, float headYaw, float headPitch) {
                    CombatAssetEffects.wings(player, pose, buffers, partial, getParentModel().body);
                }
            });
        }
    }

    public static void requestOpen() {
        manualOpenPending = true;
        SkillTreeNetwork.CHANNEL.sendToServer(new RequestSkillTreePacket());
    }

    public static void requestRefresh() {
        SkillTreeNetwork.CHANNEL.sendToServer(new RequestSkillTreePacket());
    }

    public static SkillTreeState snapshot() {
        return lastState;
    }

    public static void openSynced(SkillTreeState state) {
        lastState = state;
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof SkillTreeScreen viewing && viewing.isViewingCompanion()) return;
        if (manualOpenPending || mc.screen instanceof SkillTreeScreen) {
            manualOpenPending = false;
            if (mc.screen instanceof SkillTreeScreen existing && existing.updateState(state)) return;
            mc.setScreen(new SkillTreeScreen(state));
        }
    }

    private static final class RuntimeEvents {
        @SubscribeEvent
        public void shakeCamera(net.minecraftforge.client.event.ViewportEvent.ComputeCameraAngles event){
            CombatAssetEffects.shakeCamera(event);
        }
        @SubscribeEvent
        public void infernalFog(net.minecraftforge.client.event.ViewportEvent.RenderFog event){
            if(!CombatAssetEffects.infernalFog()||event.getMode()!=net.minecraft.client.renderer.FogRenderer.FogMode.FOG_TERRAIN
                    ||event.getCamera().getFluidInCamera()!=net.minecraft.world.level.material.FogType.NONE)return;
            event.setNearPlaneDistance(Math.min(event.getNearPlaneDistance(),9));
            event.setFarPlaneDistance(Math.min(event.getFarPlaneDistance(),44));
            event.setCanceled(true);
        }
        @SubscribeEvent
        public void infernalFogColor(net.minecraftforge.client.event.ViewportEvent.ComputeFogColor event){
            if(!CombatAssetEffects.infernalFog()||event.getCamera().getFluidInCamera()!=net.minecraft.world.level.material.FogType.NONE)return;
            event.setRed(.19F+event.getRed()*.40F);
            event.setGreen(.075F+event.getGreen()*.34F);
            event.setBlue(.08F+event.getBlue()*.34F);
        }
        private long lastJump = Long.MIN_VALUE;
        private boolean jumpDown;
        @SubscribeEvent
        public void clientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END) return;
            Minecraft mc = Minecraft.getInstance();
            if (CombatHud.tick(mc.level) && mc.player != null) {
                SkillTreeNetwork.CHANNEL.sendToServer(new CombatPackets.Input(-1));
            }
            while (OPEN_TREE.consumeClick()) if (mc.player != null && mc.screen == null) requestOpen();
            if (CombatHud.creature() && mc.player != null && mc.screen == null) {
                boolean pressing = mc.options.keyJump.isDown();
                long now = mc.player.level().getGameTime();
                if (pressing && !jumpDown) {
                    if (lastJump != Long.MIN_VALUE && now - lastJump < 7)
                        SkillTreeNetwork.CHANNEL.sendToServer(new CombatPackets.Input(7));
                    lastJump = now;
                }
                jumpDown = pressing;
            } else {
                jumpDown = false;
                lastJump = Long.MIN_VALUE;
            }
            for (int slot = 0; slot < COMBAT.length; slot++) {
                boolean pressed = false;
                while (COMBAT[slot].consumeClick()) pressed = true;
                if (pressed && mc.screen == null && mc.player != null && !mc.player.isSpectator())
                    SkillTreeNetwork.CHANNEL.sendToServer(new CombatPackets.Input(slot,
                            (mc.options.keyRight.isDown() ? 1 : 0) - (mc.options.keyLeft.isDown() ? 1 : 0)));
            }
        }

        @SubscribeEvent
        public void accelerateEchoDraw(net.minecraftforge.event.entity.living.LivingEntityUseItemEvent.Tick event) {
            if (CombatHud.echoDrawActive() && event.getEntity() == Minecraft.getInstance().player)
                com.rabpitz.classskilltree.server.RangerDuelistAbilities.accelerateDraw(event);
        }

        @SubscribeEvent
        public void drawCombatEffects(RenderLevelStageEvent event) {
            CombatAssetEffects.world(event);
        }

        @SubscribeEvent
        public void animateHand(RenderHandEvent event) {
            CombatPlayerPose.hand(event);
            CombatAssetEffects.feastHand(event);
        }
    }
}
