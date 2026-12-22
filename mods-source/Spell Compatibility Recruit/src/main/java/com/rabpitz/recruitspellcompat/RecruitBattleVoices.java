package com.rabpitz.recruitspellcompat;

import com.talhanation.recruits.entities.AbstractRecruitEntity;
import io.redspace.ironsspellbooks.api.events.SpellHealEvent;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.minecraft.core.Holder;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.ThreadLocalRandom;

public final class RecruitBattleVoices {
    private static final Set<String> COMMANDERS = Set.of(
            "PVEWarbrandCommander", "PVEDynastyCommander", "PVEPirateCaptain",
            "PVEHexboundArchon", "PVEDragonMarshal", "PVEKing", "PVEDynastyEmperor"
    );
    private static final Set<String> HEALING_SPELLS = Set.of(
            "heal", "greater_heal", "healing_circle", "blessing_of_life"
    );
    private static final List<String> FACTION_KEYS = List.of("SEC_CivilFaction", "PVERaidOriginFaction");
    private static final Map<ServerLevel, Long> NEXT_LEVEL_VOICE = new WeakHashMap<>();
    private static final Map<ServerLevel, Long> NEXT_LEVEL_RAIDER = new WeakHashMap<>();
    private static final Map<AbstractRecruitEntity, Long> NEXT_RECRUIT_VOICE = new WeakHashMap<>();
    private static final Map<ServerLevel, Long> NEXT_LEVEL_IDLE = new WeakHashMap<>();
    private static final Map<ServerLevel, Long> NEXT_LEVEL_RAIDER_IDLE = new WeakHashMap<>();
    private static final Map<AbstractRecruitEntity, Long> NEXT_RECRUIT_IDLE = new WeakHashMap<>();
    private static final boolean FACTION_BANKS = RecruitBattleVoices.class.getResource("/assets/recruitvoice/faction_bank.ready") != null;

    private RecruitBattleVoices() {
    }

    @SubscribeEvent
    public static void registerVoiceAudit(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("recruitvoiceaudit")
                .requires(source -> source.hasPermission(2))
                .executes(context -> audit(context.getSource())));
    }

    private static int audit(net.minecraft.commands.CommandSourceStack source) {
        var level = source.getLevel();
        var type = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("recruits", "recruit"));
        if (!FACTION_BANKS || type == null || !(type.create(level) instanceof AbstractRecruitEntity recruit)) {
            source.sendFailure(Component.literal("Recruit voice audit failed: bank or recruit registry missing."));
            return 0;
        }
        try (var manifest = RecruitBattleVoices.class.getResourceAsStream("/assets/recruitvoice/sounds.json")) {
            if (manifest == null) return 0;
            var entries = com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(manifest,
                    java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
            int count=0;
            for (Cue cue : Cue.values()) for (Bank faction : Bank.values()) {
                for (var voice : cue.banks.get(faction)) {
                    var entry = entries.getAsJsonObject(voice.value().getLocation().getPath());
                    if (entry == null || entry.getAsJsonArray("sounds").size() < 1) return 0;
                    count += entry.getAsJsonArray("sounds").size();
                }
            }
            recruit.addTag("PVEDefender");
            if (bank(level, recruit, false, false) != Bank.DEFENDER) return 0;
            String[] tags = {"PVEGeneralRecruit","PVEDynastyRecruit","PVEPirateRecruit","PVEHexboundRecruit","PVEDragonRecruit"};
            int[] factions = {1,2,4,5,6};
            for (int i = 0; i < tags.length; i++) {
                Bank expected = Bank.fromFaction(factions[i], null);
                recruit.addTag(tags[i]);
                if (bank(level, recruit, true, false) != expected) return 0;
                recruit.removeTag(tags[i]);
                recruit.getPersistentData().putInt("SECAllianceFaction", factions[i]);
                if (bank(level, recruit, false, true) != expected) return 0;
            }
            int clips = count;
            source.sendSuccess(() -> Component.literal("Recruit faction voice audit passed: six banks, 12 performers, "
                    + clips + " clip bindings, and enemy/alliance routing."), false);
            return 1;
        } catch (java.io.IOException | RuntimeException error) {
            source.sendFailure(Component.literal("Recruit voice audit failed: " + error.getClass().getSimpleName()));
            return 0;
        } finally {
            recruit.discard();
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDamage(LivingDamageEvent event) {
        if (event.getAmount() <= 0 || !(event.getSource().getEntity() instanceof AbstractRecruitEntity recruit)) {
            return;
        }
        var source = event.getSource();
        if (source instanceof io.redspace.ironsspellbooks.damage.SpellDamageSource
                || source.is(DamageTypes.MAGIC) || source.is(DamageTypes.INDIRECT_MAGIC)) {
            trySpeak(recruit, Cue.CAST);
        } else if (source.is(DamageTypes.ARROW) || source.getDirectEntity() instanceof Projectile) {
            trySpeak(recruit, Cue.RANGED);
        } else if (source.getDirectEntity() == recruit) {
            trySpeak(recruit, Cue.MELEE);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onArrowFired(EntityJoinLevelEvent event) {
        if (!event.loadedFromDisk() && event.getEntity() instanceof AbstractArrow arrow
                && arrow.getOwner() instanceof AbstractRecruitEntity recruit) {
            trySpeak(recruit, Cue.RANGED);
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onSpellHeal(SpellHealEvent event) {
        if (event.getHealAmount() > 0 && event.getEntity() instanceof AbstractRecruitEntity recruit
                && event.getTargetEntity().getHealth() < event.getTargetEntity().getMaxHealth()) {
            trySpeak(recruit, Cue.HEAL);
        }
    }

    @SubscribeEvent
    public static void onRecruitVoiceTick(LivingEvent.LivingTickEvent event) {
        if (!(event.getEntity() instanceof AbstractRecruitEntity recruit) || recruit.tickCount < 100
                || recruit.level().isClientSide || (recruit.tickCount + recruit.getId()) % 40 != 0
                || !recruit.isAlive() || recruit.isSleeping()) {
            return;
        }
        var target = recruit.getTarget();
        if (target != null && target.isAlive()) {
            double distanceSquared = recruit.distanceToSqr(target);
            if (distanceSquared <= 256) {
                trySpeak(recruit, distanceSquared > 25 ? Cue.CHARGE : Cue.RALLY);
            }
            return;
        }
        if (recruit.tickCount - recruit.getLastHurtByMobTimestamp() < 140
                || recruit.tickCount - recruit.getLastHurtMobTimestamp() < 140) {
            return;
        }
        trySpeak(recruit, Cue.IDLE);
    }

    static void onSpellCompleted(AbstractRecruitEntity recruit, AbstractSpell spell) {
        String path = spell.getSpellResource().getPath();
        trySpeak(recruit, HEALING_SPELLS.contains(path) ? Cue.HEAL : Cue.CAST);
    }

    private static void trySpeak(AbstractRecruitEntity recruit, Cue cue) {
        if (!(recruit.level() instanceof ServerLevel level) || level.players().isEmpty()) {
            return;
        }
        long time = level.getGameTime();
        boolean idle = cue == Cue.IDLE;
        if (time < NEXT_RECRUIT_VOICE.getOrDefault(recruit, 0L)) return;
        var tags = recruit.getTags();
        var team = recruit.getTeam();
        boolean allied = tags.contains("SECAllianceAid");
        boolean attacker = !allied && (tags.contains("PVEEnemy") || tags.contains("PVERecruitEnemy"));
        boolean defender = tags.contains("PVEDefender") || (team != null && "Defender".equals(team.getName()));
        if ((!attacker && !defender && !allied) || !Collections.disjoint(tags, COMMANDERS)) {
            return;
        }
        var idleCooldown = attacker ? NEXT_LEVEL_RAIDER_IDLE : NEXT_LEVEL_IDLE;
        if (idle && (time < idleCooldown.getOrDefault(level, 0L)
                || time < NEXT_RECRUIT_IDLE.getOrDefault(recruit, 0L))) return;
        boolean raidVoice = attacker && !idle;
        var levelCooldown = raidVoice ? NEXT_LEVEL_RAIDER : NEXT_LEVEL_VOICE;
        if (time < levelCooldown.getOrDefault(level, 0L)) {
            return;
        }
        var random = ThreadLocalRandom.current();
        int frequency = raidVoice ? cue.raiderFrequency : cue.frequency;
        if (random.nextInt(frequency) != 0 || level.getNearestPlayer(recruit, idle ? 15 : raidVoice ? 24 : 19) == null) {
            return;
        }
        if (idle) {
            idleCooldown.put(level, time + 125 + random.nextInt(76));
            NEXT_RECRUIT_IDLE.put(recruit, time + 260 + random.nextInt(241));
            NEXT_RECRUIT_VOICE.put(recruit, time + 32);
        } else {
            NEXT_RECRUIT_VOICE.put(recruit, raidVoice ? time + 66 + random.nextInt(55)
                    : time + 94 + random.nextInt(71));
        }
        levelCooldown.put(level, time + (raidVoice ? 20 : idle ? 34 : 30));
        int voice = Math.floorMod(recruit.getUUID().hashCode(), 4);
        if (tags.contains("PVEVoiceFemale")) {
            voice = 2 + voice % 2;
        } else if (tags.contains("PVEVoiceMale")) {
            voice %= 2;
        }
        boolean female = voice >= 2;
        var sound = FACTION_BANKS ? cue.banks.get(bank(level, recruit, attacker, allied)).get(female ? 1 : 0)
                : raidVoice ? cue.raider.get(voice) : attacker ? cue.attacker.get(voice)
                : cue == Cue.CHARGE || cue == Cue.RALLY ? Cue.MELEE.defender.get(voice) : cue.defender.get(voice);
        level.playSeededSound(null, recruit, sound,
                SoundSource.VOICE, idle ? 1.0F : raidVoice ? 1.46F : 1.26F, 1.0F,
                random.nextLong());
    }

    private static Bank bank(ServerLevel level, AbstractRecruitEntity recruit, boolean attacker, boolean allied) {
        var data = recruit.getPersistentData();
        if (allied) return Bank.fromFaction(data.getInt("SECAllianceFaction"), Bank.DEFENDER);
        if (!attacker) return Bank.DEFENDER;
        for (String key : FACTION_KEYS) {
            var faction = Bank.fromFaction(data.getInt(key), null);
            if (faction != null) return faction;
        }
        for (String tag : recruit.getTags()) {
            if (tag.startsWith("PVEDynasty") || tag.startsWith("PVEJapanese")) return Bank.DYNASTY;
            if (tag.startsWith("PVEPirate")) return Bank.PIRATE;
            if (tag.startsWith("PVEDragon")) return Bank.DRAGON;
            if (tag.startsWith("PVEHexbound")) return Bank.HEXBOUND;
            if (tag.startsWith("PVEWarbrand") || tag.startsWith("PVEGeneral")) return Bank.WARBRAND;
        }
        var board = level.getScoreboard();
        var objective = board.getObjective("PVE");
        if (objective != null && board.hasPlayerScore("#RecruitRaidFaction", objective))
            return Bank.fromFaction(board.getOrCreatePlayerScore("#RecruitRaidFaction", objective).getScore(), Bank.WARBRAND);
        return Bank.WARBRAND;
    }

    private enum Bank {
        DEFENDER, WARBRAND, DYNASTY, PIRATE, DRAGON, HEXBOUND;

        static Bank fromFaction(int faction, Bank fallback) {
            return switch (faction) {
                case 1 -> WARBRAND;
                case 2 -> DYNASTY;
                case 4 -> PIRATE;
                case 5 -> HEXBOUND;
                case 6 -> DRAGON;
                default -> fallback;
            };
        }
    }

    private enum Cue {
        MELEE("melee", 3, 2), RANGED("ranged", 3, 2), CAST("cast", 2, 1), HEAL("heal", 1, 1),
        IDLE("idle", 2, 2), CHARGE("charge", 3, 3), RALLY("rally", 4, 4);

        final int frequency;
        final int raiderFrequency;
        final Map<Bank, java.util.List<Holder<SoundEvent>>> banks = new java.util.EnumMap<>(Bank.class);
        final java.util.List<Holder<SoundEvent>> defender;
        final java.util.List<Holder<SoundEvent>> attacker;
        final java.util.List<Holder<SoundEvent>> raider;

        Cue(String path, int frequency, int raiderFrequency) {
            this.frequency = frequency;
            this.raiderFrequency = raiderFrequency;
            defender = sounds("bark.defender." + path, 4);
            attacker = sounds("bark.attacker." + path, 4);
            raider = sounds("raid." + path, 4);
            for (Bank bank : Bank.values()) banks.put(bank,
                    sounds("faction." + bank.name().toLowerCase(java.util.Locale.ROOT) + "." + path, 2));
        }

        private static java.util.List<Holder<SoundEvent>> sounds(String path, int count) {
            return java.util.stream.IntStream.rangeClosed(1, count).<Holder<SoundEvent>>mapToObj(actor ->
                    Holder.direct(SoundEvent.createVariableRangeEvent(new ResourceLocation(
                            "recruitvoice", path + ".actor_" + actor))))
                    .toList();
        }
    }
}
