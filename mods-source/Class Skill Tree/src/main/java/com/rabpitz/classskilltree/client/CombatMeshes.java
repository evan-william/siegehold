package com.rabpitz.classskilltree.client;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.rabpitz.classskilltree.data.CombatChoreography.Motif;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

final class CombatMeshes {
    private static final String ROOT = "/assets/classskilltree/vfx/";
    private static final Map<Motif, Mesh> MESHES = load();
    static final RenderType MOTE = material("mote");

    private CombatMeshes() {}

    static Mesh get(Motif motif) { return MESHES.get(motif); }

    static int faces(Mesh mesh, int stage, int tier) {
        return mesh.faces(stage, tier);
    }

    static void preload() {
        com.mojang.logging.LogUtils.getLogger().info("Recruit PVE combat assets loaded: {} meshes", MESHES.size());
    }

    static MultiBufferSource.BufferSource worldBuffers() {
        Map<RenderType, BufferBuilder> fixed = new LinkedHashMap<>();
        MESHES.values().forEach(mesh -> fixed.computeIfAbsent(mesh.material, ignored -> new BufferBuilder(16384)));
        fixed.put(MOTE, new BufferBuilder(16384));
        return MultiBufferSource.immediateWithBuffers(fixed, new BufferBuilder(16384));
    }

    static InputStreamReader open(String name) {
        return new InputStreamReader(Objects.requireNonNull(CombatMeshes.class.getResourceAsStream(ROOT + name),
                "Missing combat asset " + name), StandardCharsets.UTF_8);
    }

    private static RenderType material(String texture) {
        return RenderType.entityTranslucentEmissive(new ResourceLocation("classskilltree", "textures/vfx/" + texture + ".png"));
    }

    private static Map<Motif, Mesh> load() {
        Map<Motif, Mesh> meshes = new EnumMap<>(Motif.class);
        try (var reader = open("meshes.json"); var atlasReader=open("atlas.json"); var mageReader=open("mage_meshes.json")) {
            Gson gson=new Gson();
            var data = gson.fromJson(reader, new TypeToken<Map<String, RawMesh>>() {});
            data.putAll(gson.fromJson(mageReader, new TypeToken<Map<String, RawMesh>>() {}));
            var atlas=gson.fromJson(atlasReader,new TypeToken<Map<String,float[]>>() {});
            var material=material("combat_atlas");
            for (Motif motif : Motif.values()) {
                RawMesh raw = Objects.requireNonNull(data.get(motif.name()), "Missing mesh " + motif);
                int faces = raw.parts().stream().mapToInt(part -> part.faces().length).sum();
                var tile=Objects.requireNonNull(atlas.get(raw.texture()),"Missing atlas tile "+raw.texture());
                int[][] visible = new int[4][5];
                for (int level = 0; level < visible.length; level++)
                    for (int tier = -1; tier < 4; tier++)
                        for (RawPart part : raw.parts())
                            if (part.level <= level && (part.tier == null || tier == part.tier))
                                visible[level][tier + 1] += part.faces.length;
                meshes.put(motif,new Mesh(material,raw.parts(),faces,raw.texture().endsWith("_flipbook"),tile,visible));
            }
        } catch (java.io.IOException e) {
            throw new IllegalStateException("Could not read combat meshes", e);
        }
        return meshes;
    }

    static void draw(Mesh mesh, Motif motif, PoseStack pose, VertexConsumer vertices, int rgb, int alpha,
                     float age, float progress, float recoil, int stride, int evolution) {
        draw(mesh, motif, pose, vertices, rgb, alpha, age, progress, recoil, stride, evolution, -1, 0);
    }

    static void draw(Mesh mesh, Motif motif, PoseStack pose, VertexConsumer vertices, int rgb, int alpha,
                     float age, float progress, float recoil, int stride, int evolution, int tier, int phase) {
        draw(mesh, motif, pose, vertices, rgb, alpha, age, progress, recoil, stride, evolution, tier, phase, false);
    }

    static void draw(Mesh mesh, Motif motif, PoseStack pose, VertexConsumer vertices, int rgb, int alpha,
                     float age, float progress, float recoil, int stride, int evolution, int tier, int phase,
                     boolean firstPerson) {
        for (RawPart part : mesh.parts) {
            if (part.level > evolution || part.tier != null && tier != part.tier) continue;
            if (firstPerson && motif == Motif.SKYLINE_AURA && part.name.startsWith("orbit_")) {
                float angle = (float) Math.atan2(part.pivot[0], part.pivot[2]) + orbitAngle(part.name, age) * Mth.DEG_TO_RAD;
                if (Mth.cos(angle) > .766F) continue;
            }
            pose.pushPose();
            animate(pose, motif, part, age, progress, recoil, phase);
            int faceColor = part.tier == null ? rgb : tierColor(part.tier);
            if (part.name.startsWith("spectrum_")) {
                float hue = (age * .027F + progress * .31F) % 1F;
                faceColor = Mth.hsvToRgb(hue, .57F, 1F);
            }
            int faceAlpha = part.name.startsWith("blink_")
                    ? (int)(alpha * Mth.clamp(1.5F - Math.abs(progress - .47F) * 4F, 0, 1)) : alpha;
            if (motif == Motif.SOUL_FEAST_MANTLE && part.name.equals("eye_light")) faceColor = 0xB6FFFF;
            if (motif == Motif.SILK_VOLLEY) {
                if (part.name.startsWith("halo")) faceColor = 0xFFE19A;
                if (part.name.startsWith("petal")) faceColor = 0xFF9DBE;
                if (part.name.startsWith("streamer")) faceColor = 0xE6B7FF;
            }
            if ((motif == Motif.FUSE_COIL || motif == Motif.FUSES || motif == Motif.CHARGES)
                    && part.name.startsWith("dynamite")) faceColor = 0xFF6658;
            PoseStack.Pose matrix = pose.last();
            int frame=mesh.flipbook ? (int)(age*1.15F)&15 : 0;
            for (int i = 0; i < part.faces.length; i += stride) {
                float[] face = part.faces[i];
                for (int v = 0; v < 20; v += 5) {
                    float u=face[v+3], texV=face[v+4];
                    if (mesh.flipbook) {
                        u=((frame&3)+(.015F+.97F*u))*.25F;
                        texV=((frame>>2)+(.015F+.97F*texV))*.25F;
                    }
                    vertex(vertices,matrix,face[v],face[v+1],face[v+2],
                            mesh.tile[0]+u*mesh.tile[2],mesh.tile[1]+texV*mesh.tile[3],faceColor,faceAlpha);
                }
            }
            pose.popPose();
        }
    }

    static void vertex(VertexConsumer vertices, PoseStack.Pose pose, float x, float y, float z, float u, float v,
                       int rgb, int alpha) {
        vertices.vertex(pose.pose(), x, y, z).color(rgb >> 16 & 255, rgb >> 8 & 255, rgb & 255, alpha)
                .uv(u, v).overlayCoords(OverlayTexture.NO_OVERLAY).uv2(LightTexture.FULL_BRIGHT)
                .normal(pose.normal(), 0, 1, 0).endVertex();
    }

    private static void animate(PoseStack pose, Motif motif, RawPart part, float age, float progress, float recoil, int phase) {
        String bone = part.name;
        float side = bone.startsWith("left") ? -1 : 1;
        if (motif.ordinal() >= Motif.CROSSWIND_CHEVRON.ordinal()
                && motif.ordinal() <= Motif.CLOCKWORK_GRID.ordinal() && part.level > 0 && part.tier == null) {
            animateRedesignLayer(pose, part, age, progress, phase);
            return;
        }
        switch (motif) {
            case RAVEN_WINGS, CREATURE_ANGEL_WINGS, DEMON_WINGS, TYRANT_WINGS -> {
                if (motif != Motif.RAVEN_WINGS && !(bone.startsWith("left") || bone.startsWith("right"))) break;
                int segment = bone.charAt(bone.length() - 1) - '0';
                float open = Mth.clamp(age / 8F, 0, 1);
                float beat = Mth.sin(age * .22F - segment * .7F);
                rotate(pose, part.pivot, Axis.YP, side * (65F * (1 - open) + 9F * beat + recoil * 27F));
                rotate(pose, part.pivot, Axis.ZP, side * ((8 + 4 * segment) * beat + recoil * 22F));
            }
            case CREATURE_HALO, CREATURE_REGALIA -> {
                if (!bone.equals("halo")) rotate(pose, part.pivot, Axis.YP, age * 3F);
            }
            case HELLGATE -> {
                if (bone.startsWith("orbit_"))
                    rotate(pose, part.pivot, Axis.ZP, age * (part.level % 2 == 0 ? -1.6F : 1.15F));
                else if (bone.equals("frame"))
                    rotate(pose, part.pivot, Axis.ZP, 2.4F * Mth.sin(age * .08F));
            }
            case DEMON_TAIL -> rotate(pose, part.pivot, Axis.YP, 17F * Mth.sin(age * .16F));
            case TYRANT_TAIL -> rotate(pose, part.pivot, Axis.YP, (6 + 9 * part.level) * Mth.sin(age * .20F - part.pivot[2] * 3F));
            case FOUNDRY_REACTOR -> rotate(pose, part.pivot, Axis.YP, age * (part.level % 2 == 0 ? 9F : -7F));
            case CREATURE_GRIMOIRE -> {
                pose.mulPose(Axis.XP.rotationDegrees(13F + 9F * Mth.sin(age * .14F)));
                pose.mulPose(Axis.ZP.rotationDegrees(9F * Mth.sin(age * .11F)));
            }
            case CREATURE_LICH_CLOAK -> {
                if (bone.startsWith("cloak_strip_")) {
                    int index=bone.charAt(bone.length()-1)-'0';
                    rotate(pose, part.pivot, Axis.XP, -5F + 11F * Mth.sin(age * .20F + index * .8F));
                }
            }
            case CREATURE_SANCTUARY, CREATURE_SIPHON -> {
                if (part.level > 0) rotate(pose, part.pivot, Axis.YP, age * (part.level == 2 ? -3F : 2F));
            }
            case CREATURE_VERDICT, CREATURE_CATACLYSM, CREATURE_HOST, CREATURE_LEGION -> {
                if (part.level > 0) {
                    float lag = .12F * part.level;
                    float opening = Mth.clamp((progress - lag) * 2.6F, 0, 1);
                    pose.scale(.25F + .75F * opening, .45F + .55F * opening, .25F + .75F * opening);
                    rotate(pose, part.pivot, Axis.YP, age * (3F + part.level));
                }
            }
            case LUNAR_SPLIT -> {
                pose.translate(side * progress * .49F, -progress * progress * .62F, progress * .20F);
                pose.mulPose(Axis.YP.rotationDegrees(side * progress * 42F));
                pose.mulPose(Axis.ZP.rotationDegrees(-side * progress * 23F));
            }
            case DRAKE_HEAD, DRAGON, BLUE_DRAKE -> {
                if (bone.equals("jaw")) rotate(pose, part.pivot, Axis.XP,
                        8F + 42F * Math.max(0, Mth.sin(progress * Mth.PI)));
            }
            case SPIRIT_WOLF, FENRIR -> {
                if (bone.equals("tail")) rotate(pose, part.pivot, Axis.YP, 24F * Mth.sin(age * .66F));
                if (bone.startsWith("front") || bone.startsWith("rear")) {
                    float gait = bone.endsWith("left") == bone.startsWith("front") ? 0F : Mth.PI;
                    rotate(pose, part.pivot, Axis.XP, 43F * Mth.sin(age * .81F + gait));
                }
            }
            case CONTRACT_CANNON -> {
                if (bone.equals("barrel")) pose.translate(0, 0, -.39F * Math.max(0, 1F - progress * 5F));
            }
            case FUSE_COIL, FUSES, CHARGES -> {
                if (bone.startsWith("spark_")) {
                    int step = bone.charAt(bone.length() - 1) - '0';
                    float crawl = (age * .16F + 9F - .18F * step) % 1F;
                    float lift = Mth.sin(crawl * Mth.PI);
                    pose.translate(0, .25F * lift, .19F * crawl);
                }
                if (bone.equals("seams")) pose.translate(0, .14F * Mth.sin(progress * Mth.PI), 0);
            }
            case FLAME_ANVIL -> {
                if (bone.startsWith("flame_")) rotate(pose, part.pivot, Axis.YP, age * 24F);
                if (bone.equals("echo")) pose.translate(0, .35F * (1 - progress), 0);
            }
            case NAIL_CROSSBOW -> {
                float draw = phase == 34 ? progress : phase == 35 ? Math.max(0F, 1F - age / 2F) : 0F;
                if (phase == 32) {
                    float slide = (1 - progress) * (bone.contains("limb") ? 1.5F : .65F);
                    pose.translate(side * slide, .16F * slide, bone.equals("stock") ? -.45F * slide : 0);
                }
                if (phase == 35) {
                    float recoilDistance = age < 3F ? age / 3F : Math.max(0, (8F - age) / 5F);
                    pose.translate(0, 0, -.50F * recoilDistance);
                }
                if (phase == 37) pose.scale(1F - .65F * progress, 1F - .75F * progress, 1F);
                if (bone.contains("limb")) rotate(pose, part.pivot, Axis.YP, side * 12F * draw);
                if (bone.contains("string") || bone.equals("bolt_slot")) pose.translate(0, 0, -.62F * draw);
                if (bone.contains("vent")) rotate(pose, part.pivot, Axis.ZP, side * (phase == 34 ? 28F * progress : 0));
                if (bone.equals("winch") || bone.startsWith("ranger_stage"))
                    pose.mulPose(Axis.YP.rotationDegrees(phase == 34 ? age * 15F : age * 3F));
            }
            case SALUTE_CANNON -> {
                if (phase == 32) {
                    if (bone.equals("wheels")) pose.translate(0, 0, 2.1F * (1 - progress));
                    if (bone.equals("barrel")) pose.translate(0, 1.7F * (1 - progress), 0);
                }
                if (bone.equals("barrel") && phase == 35) pose.translate(0, 0, -.8F * Math.max(0F, 1F - age / 8F));
                if (bone.equals("rammer") && phase == 33) pose.translate(0, 0, .56F * Mth.sin(progress * Mth.PI));
                if (phase == 37) pose.scale(1F - .6F * progress, 1F - .8F * progress, 1F);
                if (bone.startsWith("ranger_stage")) pose.mulPose(Axis.YP.rotationDegrees(age * 5F));
            }
            case SOUL_FEAST_MANTLE, SOUL_FEAST_GHOST -> {
                if (bone.endsWith("mantle")) rotate(pose, part.pivot, Axis.XP, 12F * Mth.sin(age * .35F + side));
                if (bone.equals("halo") || bone.startsWith("ranger_stage"))
                    pose.mulPose(Axis.YP.rotationDegrees(age * 4F));
            }
            case SIGNAL_ARROWS -> {
                if (bone.startsWith("rain_"))
                    pose.translate(0, (bone.charAt(bone.length() - 1) % 3) * (1F - progress) * 1.3F, 0);
            }
            case SALUTE_SHELL, HORIZON_FIRE_BOLT -> {
                if (bone.contains("head") || bone.contains("tip") || bone.equals("shell"))
                    pose.mulPose(Axis.ZP.rotationDegrees(age * 24F));
                if (bone.contains("ribbon") || bone.endsWith("tail"))
                    pose.mulPose(Axis.YP.rotationDegrees(11F * Mth.sin(age * .65F)));
            }
            case SKYLINE_AURA, ECHO_BOW, SIGNAL_BANNER, VULNERABLE_SEAL, DEAD_EYE_SIGIL,
                 SOUL_WISP, SOUL_BLUE_ARC, SOUL_REAP_TRAIL, FAR_SIGHT_BOLT -> {
                if (bone.startsWith("ranger_stage")) pose.mulPose(Axis.YP.rotationDegrees(age * 3.5F + progress * 20F));
                if (bone.startsWith("orbit_")) pose.mulPose(Axis.YP.rotationDegrees(orbitAngle(bone, age)));
                if (bone.startsWith("fountain_")) pose.mulPose(Axis.YP.rotationDegrees(age * 2.8F));
                if (bone.equals("pennant")) pose.mulPose(Axis.YP.rotationDegrees(14F * Mth.sin(age * .45F)));
            }
            case HOLY_STANCE -> {
                if (bone.startsWith("halo_brace")) pose.mulPose(Axis.YP.rotationDegrees(age * 3.4F));
                if (bone.startsWith("spire")) rotate(pose, part.pivot, Axis.YP, age * 8F);
                if (bone.startsWith("crosslight")) {
                    pose.mulPose(Axis.YP.rotationDegrees(-age * 4.6F));
                    pose.scale(1F, .77F + .23F * Mth.sin(age * .30F), 1F);
                }
            }
            case SILK_VOLLEY -> {
                if (bone.startsWith("streamer"))
                    rotate(pose, part.pivot, Axis.ZP, side * (18F + 31F * Mth.sin(progress * Mth.PI)));
                if (bone.startsWith("halo"))
                    rotate(pose, part.pivot, Axis.YP, side * (age * 15F + progress * 120F));
                if (bone.startsWith("petal")) {
                    float burst = Mth.clamp((progress - .52F) / .48F, 0, 1);
                    rotate(pose, part.pivot, Axis.YP, burst * 95F);
                    pose.translate(part.pivot[0] * burst * 1.8F, -.85F * burst, part.pivot[2] * burst * 1.8F);
                }
            }
            case SILK_ECHO -> {
                if (bone.endsWith("_arm")) rotate(pose,part.pivot,Axis.YP,100F-150F*progress);
                if (bone.equals("cloth")) pose.mulPose(Axis.XP.rotationDegrees(10F*Mth.sin(age*.58F)));
            }
            case CROSSWIND_CHEVRON, SLALOM_VANE, DRAFT_LANE, TYPHOON_BANDS -> {
                if (bone.equals("vortex") || bone.equals("wind_rotor"))
                    rotate(pose, part.pivot, Axis.YP, age * (bone.equals("wind_rotor") ? 27F : 8F));
                if (bone.equals("fin") || bone.equals("flow"))
                    pose.translate(0, .12F * Mth.sin(age * .45F), progress * .28F);
            }
            case BRIAR_SEED, BLOOM_FLOWER, GREENWALK_TRACK, FRONTIER_TREE -> {
                if (bone.equals("petals") || bone.equals("sprout") || bone.equals("canopy")) {
                    float growth = .24F + .76F * Math.min(1F, age / 8F);
                    pose.scale(growth, growth, growth);
                    rotate(pose, part.pivot, Axis.YP, age * 3F);
                }
            }
            case BRACE_SIGIL, BASTION_RAIL, GATE_PIN_RIG, CONVERGENCE_BALLISTA -> {
                if (bone.equals("siege_bolt") || bone.contains("rail"))
                    pose.translate(0, 0, .65F * progress - recoil * .45F);
                if (bone.equals("latch") || bone.equals("lock_ring"))
                    rotate(pose, part.pivot, Axis.YP, 60F * Math.min(1F, age / 9F));
            }
            case CONDUIT_ARC, RELAY_HOOP, PRISM_SPLITTER, CELESTIAL_STAR -> {
                if (bone.equals("rotor") || bone.equals("star") || bone.equals("orbit"))
                    rotate(pose, part.pivot, Axis.YP, age * (bone.equals("orbit") ? -9F : 12F));
                if (bone.equals("hoop"))
                    rotate(pose, part.pivot, Axis.ZP, 12F * Mth.sin(age * .36F));
            }
            case DEBT_STITCH, BREATH_SLIT, EXIT_SHUTTER, LIGHTSOUT_PINS -> {
                if (bone.equals("shutters") || bone.equals("slit"))
                    pose.scale(1F - .8F * progress, 1F + .28F * progress, 1F);
                if (bone.equals("pin_drop"))
                    pose.translate(0, 1.4F * (1F - progress * progress), 0);
            }
            case SMOKE_DOUBLE, INK_SWAP_RIG, SHADOW_STONES, PARADE_LANTERN -> {
                if (bone.equals("lantern"))
                    rotate(pose, part.pivot, Axis.ZP, 17F * Mth.sin(age * .5F));
                if (bone.equals("ink") || bone.equals("stamp"))
                    rotate(pose, part.pivot, Axis.YP, age * 11F);
            }
            case CONTAGION_SPORE, VIPER_POOL, ANTIDOTE_VIAL, VENOM_GREENHOUSE -> {
                if (bone.equals("spore") || bone.equals("vial") || bone.equals("fangs"))
                    pose.translate(0, .18F * Mth.sin(age * .4F), 0);
                if (bone.equals("glass_frame"))
                    pose.scale(1F, .28F + .72F * Math.min(1F, age / 7F), 1F);
            }
            case LINK_THREAD, SILK_PEG, CROSSED_WIRE_RIG, CLOCKWORK_GRID -> {
                if (bone.equals("trip_dial") || bone.equals("switch") || bone.equals("gear"))
                    rotate(pose, part.pivot, Axis.YP, age * (bone.equals("gear") ? 7F : 14F));
                if (bone.equals("wire") || bone.equals("thread"))
                    pose.translate(0, .045F * Mth.sin(age * 1.4F), 0);
            }
            case FOUNDRY_CLOUD -> {
                if (bone.equals("crown")) {
                    float spread=.44F+.70F*progress;
                    pose.scale(spread,1+.25F*progress,spread);
                }
            }
            default -> { }
        }
    }

    private static void animateRedesignLayer(PoseStack pose, RawPart part, float age, float progress, int phase) {
        String name = part.name;
        float beat = Mth.sin(age * .43F);
        float ease = Mth.sin(Mth.clamp(progress, 0, 1) * Mth.HALF_PI);
        switch (name.substring(0, name.indexOf('_'))) {
            case "spin" -> rotate(pose, part.pivot, Axis.YP, age * (9F + part.level * 3F));
            case "counter" -> rotate(pose, part.pivot, Axis.YP, -age * 11F);
            case "sway" -> rotate(pose, part.pivot, Axis.ZP, 21F * beat);
            case "flow" -> pose.translate(.056F * beat, .02F, .18F * Mth.sin(age * .29F));
            case "grow" -> pose.scale(1F, .08F + .92F * Mth.clamp(age / 11F, 0F, 1F), 1F);
            case "plant" -> pose.translate(0, .55F * Math.max(0, 1F - age / 5F), 0);
            case "open" -> pose.scale(.23F + ease * 1.1F, .48F + ease * .55F, .23F + ease * 1.1F);
            case "compress" -> pose.scale(1.4F - .85F * ease, 1F, 1.4F - .85F * ease);
            case "blink" -> pose.scale(1F, .18F + .82F * Math.max(0F, Mth.sin(progress * Mth.PI)), 1F);
            case "slide" -> pose.translate(0, .11F * beat, -.35F + .75F * ease);
            case "pulse" -> pose.scale(1F + .13F * beat, 1F + .11F * beat, 1F + .13F * beat);
            case "float" -> pose.translate(0, .14F + .13F * beat, 0);
            case "sweep" -> rotate(pose, part.pivot, Axis.YP, -37F + 98F * ease);
            case "echo" -> pose.translate(0, .05F + .24F * Math.max(0F, ease - .35F), -.20F * ease);
            case "aim" -> pose.scale(1F, 1F, .72F + .28F * ease);
            case "etch" -> pose.scale(ease, 1F, ease);
            case "spectrum" -> rotate(pose, part.pivot, Axis.YP, 12F * beat);
            case "sequence" -> pose.translate(0, .13F * Math.max(0, beat), .18F * ease);
            case "turn" -> rotate(pose, part.pivot, Axis.YP, phase == 51 ? 90F * ease : age * 3F);
            default -> { }
        }
    }

    private static int tierColor(int tier) {
        return switch (tier) {
            case 0 -> 0xEAB58C;
            case 1 -> 0xFFE0A0;
            case 2 -> 0xA0EDFF;
            default -> 0xFFF0BA;
        };
    }

    private static float orbitAngle(String name, float age) {
        return name.startsWith("orbit_0_") ? age * 5F : -age * 3.7F;
    }

    private static void rotate(PoseStack pose, float[] p, Axis axis, float degrees) {
        pose.translate(p[0], p[1], p[2]);
        pose.mulPose(axis.rotationDegrees(degrees));
        pose.translate(-p[0], -p[1], -p[2]);
    }

    record Mesh(RenderType material, List<RawPart> parts, int faces, boolean flipbook, float[] tile,
                int[][] visible) {
        int faces(int evolution, int tier) {
            return visible[Mth.clamp(evolution, 0, 3)][Mth.clamp(tier + 1, 0, 4)];
        }
    }
    private record RawMesh(String texture, List<RawPart> parts) {}
    record RawPart(String name, float[] pivot, float[][] faces, int level, Integer tier) {}
}
