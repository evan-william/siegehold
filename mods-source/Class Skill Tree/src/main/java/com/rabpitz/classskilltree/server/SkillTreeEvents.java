package com.rabpitz.classskilltree.server;

import com.rabpitz.classskilltree.data.SkillTreeDefinitions;
import com.rabpitz.classskilltree.data.TreeSkillDamage;
import com.rabpitz.classskilltree.server.entity.MirrorSelfEntity;
import io.redspace.ironsspellbooks.api.events.ChangeManaEvent;
import io.redspace.ironsspellbooks.api.events.SpellDamageEvent;
import io.redspace.ironsspellbooks.api.events.SpellOnCastEvent;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import io.redspace.ironsspellbooks.capabilities.magic.CooldownInstance;
import io.redspace.ironsspellbooks.registries.MobEffectRegistry;
import io.redspace.ironsspellbooks.registries.ParticleRegistry;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LootingLevelEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import virtuoel.pehkui.api.ScaleData;
import virtuoel.pehkui.api.ScaleTypes;

import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = "classskilltree")
public final class SkillTreeEvents {
    private SkillTreeEvents() {}

    private static java.lang.reflect.Method siegeReactionApplyElement;
    private static boolean siegeReactionLookupDone;

    private static final UUID HEALTH_ID = UUID.nameUUIDFromBytes("classskilltree:max_health".getBytes(StandardCharsets.UTF_8));
    private static final UUID KNIGHT_HEALTH_ID = UUID.nameUUIDFromBytes("classskilltree:knight_discipline_health".getBytes(StandardCharsets.UTF_8));
    private static final UUID DAMAGE_ID = UUID.nameUUIDFromBytes("classskilltree:melee_damage".getBytes(StandardCharsets.UTF_8));
    private static final UUID SPEED_ID = UUID.nameUUIDFromBytes("classskilltree:movement_speed".getBytes(StandardCharsets.UTF_8));
    private static final UUID ARMOR_ID = UUID.nameUUIDFromBytes("classskilltree:armor".getBytes(StandardCharsets.UTF_8));
    private static final UUID TOUGHNESS_ID = UUID.nameUUIDFromBytes("classskilltree:armor_toughness".getBytes(StandardCharsets.UTF_8));
    private static final UUID ATTACK_SPEED_ID = UUID.nameUUIDFromBytes("classskilltree:attack_speed".getBytes(StandardCharsets.UTF_8));
    private static final UUID KNOCKBACK_ID = UUID.nameUUIDFromBytes("classskilltree:knockback_resist".getBytes(StandardCharsets.UTF_8));
    private static final UUID LUCK_ID = UUID.nameUUIDFromBytes("classskilltree:luck".getBytes(StandardCharsets.UTF_8));
    private static final UUID WINDSTRING_SPEED_ID = UUID.nameUUIDFromBytes("classskilltree:windstring_speed".getBytes(StandardCharsets.UTF_8));
    private static final UUID GUARDIAN_ARMOR_ID = UUID.nameUUIDFromBytes("classskilltree:guardian_wall_armor".getBytes(StandardCharsets.UTF_8));
    private static final UUID GUARDIAN_TOUGHNESS_ID = UUID.nameUUIDFromBytes("classskilltree:guardian_wall_toughness".getBytes(StandardCharsets.UTF_8));
    private static final UUID COLOSSUS_SPEED_ID = UUID.nameUUIDFromBytes("classskilltree:colossus_attack_speed".getBytes(StandardCharsets.UTF_8));
    private static final UUID TROLLHIDE_KNOCKBACK_ID = UUID.nameUUIDFromBytes("classskilltree:trollhide_knockback".getBytes(StandardCharsets.UTF_8));
    private static final UUID SIEGE_HEALTH_ID = UUID.nameUUIDFromBytes("classskilltree:siege_guardian_health".getBytes(StandardCharsets.UTF_8));
    private static final UUID SIEGE_SPEED_ID = UUID.nameUUIDFromBytes("classskilltree:siege_guardian_speed".getBytes(StandardCharsets.UTF_8));
    private static final UUID SIEGE_ATTACK_SPEED_ID = UUID.nameUUIDFromBytes("classskilltree:siege_guardian_attack_speed".getBytes(StandardCharsets.UTF_8));
    private static final UUID CUTPURSE_LUCK_ID = UUID.nameUUIDFromBytes("classskilltree:cutpurse_special_luck".getBytes(StandardCharsets.UTF_8));
    private static final UUID GLASS_ATTACK_SPEED_ID = UUID.nameUUIDFromBytes("classskilltree:glass_cannon_attack_speed".getBytes(StandardCharsets.UTF_8));
    private static final UUID GLASS_HEALTH_ID = UUID.nameUUIDFromBytes("classskilltree:glass_cannon_health".getBytes(StandardCharsets.UTF_8));
    private static final UUID QUICK_CHANT_HEALTH_ID = UUID.nameUUIDFromBytes("classskilltree:quick_chant_health".getBytes(StandardCharsets.UTF_8));
    private static final UUID QUICK_CHANT_SPEED_ID = UUID.nameUUIDFromBytes("classskilltree:quick_chant_speed".getBytes(StandardCharsets.UTF_8));
    private static final UUID QUICK_CHANT_CAST_ID = UUID.nameUUIDFromBytes("classskilltree:quick_chant_cast".getBytes(StandardCharsets.UTF_8));
    private static final UUID ABYSSAL_HEALTH_ID = UUID.nameUUIDFromBytes("classskilltree:abyssal_health".getBytes(StandardCharsets.UTF_8));
    private static final UUID ABYSSAL_SLOW_ID = UUID.nameUUIDFromBytes("classskilltree:abyssal_slow".getBytes(StandardCharsets.UTF_8));
    private static final UUID BLOOD_PACT_HEALTH_ID = UUID.nameUUIDFromBytes("classskilltree:blood_pact_health".getBytes(StandardCharsets.UTF_8));
    private static final UUID BLOOD_PACT_ARMOR_ID = UUID.nameUUIDFromBytes("classskilltree:blood_pact_armor".getBytes(StandardCharsets.UTF_8));
    private static final UUID ABYSSAL_ARMOR_ID = UUID.nameUUIDFromBytes("classskilltree:abyssal_armor".getBytes(StandardCharsets.UTF_8));
    private static final UUID GOLEM_ARMOR_ID = UUID.nameUUIDFromBytes("classskilltree:golem_heart_armor".getBytes(StandardCharsets.UTF_8));
    private static final UUID GOLEM_HEALTH_ID = UUID.nameUUIDFromBytes("classskilltree:golem_heart_health".getBytes(StandardCharsets.UTF_8));
    private static final UUID GOLEM_ATTACK_SPEED_ID = UUID.nameUUIDFromBytes("classskilltree:golem_heart_attack_speed".getBytes(StandardCharsets.UTF_8));
    private static final UUID FIRE_GIANT_HEALTH_ID = UUID.nameUUIDFromBytes("classskilltree:fire_giant_health".getBytes(StandardCharsets.UTF_8));
    private static final UUID FROST_MONARCH_ARMOR_ID = UUID.nameUUIDFromBytes("classskilltree:frost_monarch_armor".getBytes(StandardCharsets.UTF_8));
    private static final UUID MOUNTAIN_BLOOD_ARMOR_ID = UUID.nameUUIDFromBytes("classskilltree:mountain_blood_armor".getBytes(StandardCharsets.UTF_8));
    private static final UUID UNLAWFUL_ART_MANA_ID = UUID.nameUUIDFromBytes("classskilltree:unlawful_art_mana".getBytes(StandardCharsets.UTF_8));
    private static final UUID UNLAWFUL_ART_CAST_ID = UUID.nameUUIDFromBytes("classskilltree:unlawful_art_cast".getBytes(StandardCharsets.UTF_8));
    private static final UUID UNLAWFUL_ART_REGEN_ID = UUID.nameUUIDFromBytes("classskilltree:unlawful_art_regen".getBytes(StandardCharsets.UTF_8));
    private static final UUID TRUE_ASSASSIN_HEALTH_ID = UUID.nameUUIDFromBytes("classskilltree:true_assassin_health".getBytes(StandardCharsets.UTF_8));
    private static final UUID TRUE_ASSASSIN_ATTACK_SPEED_ID = UUID.nameUUIDFromBytes("classskilltree:true_assassin_attack_speed".getBytes(StandardCharsets.UTF_8));
    private static final Map<UUID, ArrayDeque<TimePoint>> TIME_HISTORY = new HashMap<>();
    private static final Map<UUID, RewindTarget> ACTIVE_REWINDS = new HashMap<>();
    private static final Map<UUID, KillAllChain> ACTIVE_KILL_ALL = new HashMap<>();
    private static final Map<UUID, ActiveQuake> ACTIVE_GENERAL_QUAKES = new HashMap<>();
    private static final Map<UUID, ActiveBarrage> ACTIVE_PIRATE_BARRAGES = new HashMap<>();
    private static final Map<UUID, ActiveMusou> ACTIVE_MUSOU = new HashMap<>();
    private static final Map<UUID, ActiveGolemVow> ACTIVE_GOLEM_VOWS = new HashMap<>();
    private static final Map<UUID, ActiveFireworkShow> ACTIVE_FIREWORK_SHOWS = new HashMap<>();
    private static final Map<UUID, double[]> ACTIVE_HEAVEN_SPLITTERS = new HashMap<>();
    private static final Map<UUID, Set<UUID>> ACTIVE_HEAVEN_SPLITTER_HITS = new HashMap<>();
    private static final Map<UUID, ActiveTimeFreeze> ACTIVE_TIME_FREEZES = new HashMap<>();
    private static final Map<UUID, ActiveConstellation> ACTIVE_CONSTELLATIONS = new HashMap<>();
    private static final Map<UUID, ActiveArrowDomain> ACTIVE_ARROW_DOMAINS = new HashMap<>();
    private static final Map<UUID, ActiveArrowCloud> ACTIVE_ARROW_CLOUDS = new HashMap<>();
    private static final Map<UUID, ActiveHeavenlyPin> ACTIVE_HEAVENLY_PINS = new HashMap<>();
    private static final Map<UUID, ActiveKingbreakerDuel> ACTIVE_KINGBREAKER_DUELS = new HashMap<>();
    private static final Map<UUID, List<UUID>> ACTIVE_BLADE_COLOSSUS = new HashMap<>();
    private static final Map<UUID, ActiveShadowTheatre> ACTIVE_SHADOW_THEATRES = new HashMap<>();
    private static final Map<UUID, ActivePirateGraveyard> ACTIVE_PIRATE_GRAVEYARDS = new HashMap<>();
    private static final Map<UUID, List<ActiveFireTrail>> ACTIVE_BLAZING_LION_TRAILS = new HashMap<>();
    private static final Map<UUID, ActiveIceField> ACTIVE_ICE_FIELDS = new HashMap<>();
    private static final Map<UUID, ActiveHellField> ACTIVE_HELL_FIELDS = new HashMap<>();
    private static final Map<UUID, ActiveFrostMonarch> ACTIVE_FROST_MONARCHS = new HashMap<>();
    private static final Map<UUID, ActiveRoyalFormation> ACTIVE_ROYAL_FORMATIONS = new HashMap<>();
    private static final Map<UUID, ActiveCastleRook> ACTIVE_CASTLE_ROOKS = new HashMap<>();
    private static final Map<UUID, ActiveWarBanner> ACTIVE_WAR_BANNERS = new HashMap<>();
    private static final Map<UUID, ActiveThornedRose> ACTIVE_THORNED_ROSES = new HashMap<>();
    private static final Map<UUID, ActivePhoenixMaster> ACTIVE_PHOENIX_MASTERS = new HashMap<>();
    private static final Map<UUID, ActiveDireWolf> ACTIVE_DIRE_WOLVES = new HashMap<>();
    private static final Map<UUID, ActiveElementalAvatar> ACTIVE_ELEMENTAL_AVATARS = new HashMap<>();
    private static final Map<UUID, ActiveGrimoireAegis> ACTIVE_GRIMOIRE_AEGIS = new HashMap<>();
    private static final Map<UUID, ActiveGrandArchivum> ACTIVE_GRAND_ARCHIVUMS = new HashMap<>();
    private static final Map<UUID, List<SummonedFighterData>> ACTIVE_SUMMONED_FIGHTERS = new HashMap<>();
    private static final Map<UUID, List<ActiveFakeFloor>> ACTIVE_FAKE_FLOORS = new HashMap<>();
    private static final Set<UUID> CONSTELLATION_PROPAGATING = new HashSet<>();
    private static final double ICE_FIELD_RADIUS = 30.0D;
    private static final double HELL_FIELD_RADIUS = 34.0D;
    private static final double PIRATE_GRAVEYARD_RADIUS = 35.0D;

    @SubscribeEvent
    public static void playerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player) || player.getCommandSenderWorld().isClientSide) {
            return;
        }
        tickKillAllAtOnce(player);
        tickGeneralQuake(player);
        tickPirateArmada(player);
        tickMusouNoHitotachi(player);
        tickGolemsVow(player);
        tickFireWorkShow(player);
        tickHeavenSplitter(player);
        tickTimeFreeze(player);
        tickConstellationHunt(player);
        tickArrowDomain(player);
        tickArrowCloud(player);
        tickHeavenlyPin(player);
        tickKingbreakerDuel(player);
        tickBladeColossus(player);
        tickThornedRose(player);
        tickShadowTheatre(player);
        tickPirateGraveyard(player);
        tickKillContract(player);
        tickKingsFavourite(player);
        tickBlazingLionTrails(player);
        tickIceField(player);
        tickHellField(player);
        tickFrostMonarch(player);
        tickRoyalFormation(player);
        tickCastleRook(player);
        tickBannerOfLastWar(player);
        tickSummonedFighters(player);
        tickPhoenixMaster(player);
        tickDireWolf(player);
        tickElementalAvatar(player);
        tickElementalImpactFields(player);
        tickGrimoireAegis(player);
        tickGrandArchivum(player);
        tickFakeFloors(player);
        if (player.tickCount % 20 != 0) {
            return;
        }
        scanSecretTechniques(player);
        tickWindstring(player);
        tickSmokeVeil(player);
        tickRadiantWard(player);
        tickKingsAnchor(player);
        tickGolemWeight(player);
        tickMountainBlood(player);
        tickNightWitch(player);
        tickMageReadyIndicators(player);
        refreshPehkuiScale(player);
        SkillTreeServer.recalcStats(player);
        SkillTreeDefinitions.StatBlock stats = SkillTreeServer.totalStats(player);
        apply(player, Attributes.MAX_HEALTH, HEALTH_ID, "Class Skill Tree Health", stats.maxHealth(), AttributeModifier.Operation.ADDITION);
        refreshKnightHealth(player);
        apply(player, Attributes.ATTACK_DAMAGE, DAMAGE_ID, "Class Skill Tree Damage", stats.meleeDamage(), AttributeModifier.Operation.MULTIPLY_TOTAL);
        apply(player, Attributes.MOVEMENT_SPEED, SPEED_ID, "Class Skill Tree Speed", stats.movementSpeed(), AttributeModifier.Operation.MULTIPLY_TOTAL);
        apply(player, Attributes.ARMOR, ARMOR_ID, "Class Skill Tree Armor", stats.armor(), AttributeModifier.Operation.ADDITION);
        apply(player, Attributes.ARMOR_TOUGHNESS, TOUGHNESS_ID, "Class Skill Tree Toughness", stats.armorToughness(), AttributeModifier.Operation.ADDITION);
        apply(player, Attributes.ATTACK_SPEED, ATTACK_SPEED_ID, "Class Skill Tree Attack Speed", stats.attackSpeed(), AttributeModifier.Operation.MULTIPLY_TOTAL);
        apply(player, Attributes.KNOCKBACK_RESISTANCE, KNOCKBACK_ID, "Class Skill Tree Knockback", stats.knockbackResist(), AttributeModifier.Operation.ADDITION);
        apply(player, Attributes.LUCK, LUCK_ID, "Class Skill Tree Luck", stats.luck(), AttributeModifier.Operation.ADDITION);

        applyOptional(player, "irons_spellbooks:fire_spell_power", "classskilltree:fire", stats.fireDamage(), AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:ice_spell_power", "classskilltree:ice", stats.iceDamage(), AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:lightning_spell_power", "classskilltree:lightning", stats.lightningDamage(), AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:nature_spell_power", "classskilltree:nature", stats.poisonDamage(), AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:evocation_spell_power", "classskilltree:evocation", stats.evocationDamage(), AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:blood_spell_power", "classskilltree:blood", stats.bloodDamage(), AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:holy_spell_power", "classskilltree:holy", stats.holyDamage(), AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:ender_spell_power", "classskilltree:ender", stats.enderDamage(), AttributeModifier.Operation.ADDITION);
        applyOptional(player, "traveloptics:aqua_spell_power", "classskilltree:aqua", stats.aquaDamage(), AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:eldritch_spell_power", "classskilltree:eldritch", stats.eldritchDamage(), AttributeModifier.Operation.ADDITION);
        applyOptional(player, "cataclysm_spellbooks:abyssal_spell_power", "classskilltree:abyssal", stats.abyssalDamage(), AttributeModifier.Operation.ADDITION);
        applyOptional(player, "cataclysm_spellbooks:technomancy_spell_power", "classskilltree:technomancy", stats.technomancyDamage(), AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:healing_spell_power", "classskilltree:healing", stats.healingBonus(), AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:max_mana", "classskilltree:mana", stats.mana(), AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:cooldown_reduction", "classskilltree:cooldown", stats.cooldownReduction(), AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:cast_time_reduction", "classskilltree:cast_time", stats.castSpeed(), AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:spell_resist", "classskilltree:spell_resist", stats.spellResist(), AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:mana_regen", "classskilltree:mana_regen", stats.manaEfficiency(), AttributeModifier.Operation.ADDITION);
        Map<String, Double> rawStats = SkillTreeServer.stats(player);
        applyElementResists(player, rawStats);
        refreshWarriorPassiveAttributes(player);
        refreshMagePassiveAttributes(player);
        refreshRoguePassiveAttributes(player);

        if (player.getHealth() > player.getMaxHealth()) {
            player.setHealth(player.getMaxHealth());
        }
    }

    static void refreshKnightHealth(ServerPlayer player) {
        apply(player, Attributes.MAX_HEALTH, KNIGHT_HEALTH_ID, "Knight Discipline Max Health",
                WarriorRework.knightHealth(player), AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    @SubscribeEvent
    public static void onLivingHeal(LivingHealEvent event) {
        if (event.getEntity().getCommandSenderWorld().isClientSide || !(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        if (has(player, "warrior_trollhide_surge_passive")) {
            event.setAmount(event.getAmount() * 0.60f);
        }
        double healingBonus = SkillTreeServer.totalStats(player).healingBonus();
        if (healingBonus > 0.0D) {
            event.setAmount(event.getAmount() * (float) (1.0D + healingBonus));
        }
    }

    @SubscribeEvent
    public static void onAttackEntity(AttackEntityEvent event) {
        if (event.getTarget().getCommandSenderWorld().isClientSide || !(event.getTarget() instanceof ArmorStand stand) || !isManagedSummonStand(stand)) {
            return;
        }
        handleManagedSummonStandHit(event.getEntity(), stand, 1.0F);
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getEntity().getCommandSenderWorld().isClientSide || !(event.getEntity() instanceof AbstractArrow arrow) || isGeneratedArcherArrow(arrow)) {
            return;
        }
        if (!(arrow.getOwner() instanceof ServerPlayer player) || !isArcher(player)) {
            return;
        }
        if (has(player, "archer_arrow_cloud_passive") && player.getXRot() <= -82.0F && arrow.getDeltaMovement().y > 0.35D && cooldown(player, "CST_cd_arrow_cloud", 1200)) {
            startArrowCloud(player);
        }
        if (has(player, "archer_windstring_passive")) {
            stackWindstring(player);
        }
        if (has(player, "archer_magic_archer_passive") && pulse(player, "CSTMagicArcher", 4)) {
            arrow.setPierceLevel((byte) 8);
            arrow.setCritArrow(true);
            arrow.addTag("CSTMagicArrow");
            selfTrigger(player, "Magic Archer Pierce", ParticleTypes.END_ROD, 26, SoundEvents.BEACON_POWER_SELECT, 0);
            if (arrow.getCommandSenderWorld() instanceof ServerLevel level) {
                level.sendParticles(ParticleTypes.END_ROD, arrow.getX(), arrow.getY(), arrow.getZ(), 30, 0.18D, 0.18D, 0.18D, 0.02D);
            }
        }
        if (has(player, "archer_arrow_economy_passive") && player.getRandom().nextDouble() < 0.30D) {
            refundArrow(player);
            selfTrigger(player, "Arrow Economy", ParticleTypes.ENCHANT, 14, SoundEvents.EXPERIENCE_ORB_PICKUP, 0);
        }
    }

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        if (event.getEntity().getCommandSenderWorld().isClientSide) {
            return;
        }
        if (event.getEntity().getPersistentData().getBoolean("CSTShadowClone") || event.getEntity().getPersistentData().getBoolean("CSTShadowTheatreClone")) {
            if (event.getEntity().getCommandSenderWorld() instanceof ServerLevel level) {
                level.sendParticles(ParticleTypes.SMOKE, event.getEntity().getX(), event.getEntity().getY() + event.getEntity().getBbHeight() * 0.5D, event.getEntity().getZ(), 28, 0.35D, 0.45D, 0.35D, 0.08D);
                level.playSound(null, event.getEntity().blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 1.0F, 0.75F);
            }
            event.getEntity().discard();
            event.setCanceled(true);
            return;
        }
        if (event.getEntity() instanceof ArmorStand stand && isManagedSummonStand(stand)) {
            handleManagedSummonStandHit(event.getSource().getEntity(), stand, event.getAmount());
            event.setCanceled(true);
            return;
        }
        LivingEntity constellationTarget = event.getEntity();
        if (!CONSTELLATION_PROPAGATING.contains(constellationTarget.getUUID())) {
            propagateConstellationDamage(constellationTarget, event.getAmount());
        }

        if (event.getEntity() instanceof ServerPlayer defender) {
            handleDefensePassives(event, defender);
            if (event.isCanceled()) {
                return;
            }
        }

        Entity direct = event.getSource().getDirectEntity();
        Entity owner = event.getSource().getEntity();
        ServerPlayer player = attacker(owner);
        if (player == null && direct instanceof AbstractArrow arrow) {
            player = attacker(arrow.getOwner());
        }
        if (player == null && direct instanceof ThrowableProjectile projectile) {
            player = attacker(projectile.getOwner());
        }
        if (player == null) {
            return;
        }
        if (CombatAbilities.generatedPhysical()) return;

        SkillTreeServer.recalcStats(player);
        SkillTreeDefinitions.StatBlock stats = SkillTreeServer.totalStats(player);
        boolean projectile = direct instanceof AbstractArrow;
        boolean thrown = direct instanceof ThrowableProjectile;
        boolean magic = signature(event).contains("magic") || signature(event).contains("spell") || signature(event).contains("irons_spellbooks");
        double bonus = 0.0;
        if (projectile) {
            bonus += stats.projectileDamage();
        }
        if (thrown) {
            bonus += stats.throwDamage();
        }
        if (magic) {
            bonus += stats.magicDamage() + stats.manaEfficiency() * 0.20;
        }
        if (isPoison(signature(event))) {
            bonus += stats.poisonDamage();
        }
        bonus += passiveDamage(player, event.getEntity(), event, projectile, thrown, magic);
        float finalAmount = event.getAmount();
        if (Math.abs(bonus) > 0.0001D) {
            finalAmount = (float) (event.getAmount() * Math.max(0.01D, 1.0D + bonus));
            event.setAmount(finalAmount);
        }
        applyLifeSteal(player, event.getEntity(), finalAmount, stats.lifeSteal());
        rememberRogueFinisherDamage(player, event.getEntity(), finalAmount);
    }

    private static boolean isManagedSummonStand(ArmorStand stand) {
        CompoundTag tag = stand.getPersistentData();
        return tag.getBoolean("CSTPirateSoul") || tag.getBoolean("CSTSummonedFighter");
    }

    private static void handleManagedSummonStandHit(Entity source, ArmorStand stand, float amount) {
        CompoundTag tag = stand.getPersistentData();
        if (tag.getInt("CSTSummonLastHitTick") == stand.tickCount) {
            return;
        }
        tag.putInt("CSTSummonLastHitTick", stand.tickCount);
        int maxHp = tag.getInt("CSTSummonMaxHP");
        if (maxHp <= 0) {
            maxHp = defaultSummonStandHp(tag);
            tag.putInt("CSTSummonMaxHP", maxHp);
        }
        int hp = tag.getInt("CSTSummonHP");
        if (hp <= 0 || hp > maxHp) {
            hp = maxHp;
        }
        int loss = Math.max(1, Math.round(Math.max(1.0F, amount) / 8.0F));
        hp -= loss;
        tag.putInt("CSTSummonHP", Math.max(0, hp));
        if (stand.getCommandSenderWorld() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.CRIT, stand.getX(), stand.getY() + stand.getBbHeight() * 0.55D, stand.getZ(), 10, 0.2D, 0.35D, 0.2D, 0.04D);
            level.playSound(null, stand.blockPosition(), SoundEvents.ARMOR_STAND_HIT, SoundSource.PLAYERS, 0.55F, 0.9F);
            if (hp <= 0) {
                level.sendParticles(ParticleTypes.POOF, stand.getX(), stand.getY() + stand.getBbHeight() * 0.5D, stand.getZ(), 34, 0.35D, 0.45D, 0.35D, 0.06D);
                level.playSound(null, stand.blockPosition(), SoundEvents.ARMOR_STAND_BREAK, SoundSource.PLAYERS, 0.9F, 0.82F);
            }
        }
        if (hp <= 0) {
            stand.discard();
        }
    }

    private static int defaultSummonStandHp(CompoundTag tag) {
        if (tag.getBoolean("CSTPirateSoul")) {
            int role = tag.getInt("CSTPirateSoulRole");
            return role == 3 ? 18 : role == 2 ? 8 : 4;
        }
        int role = tag.getInt("CSTSummonedFighterRole");
        return role == 2 ? 20 : role == 3 ? 5 : 6;
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (event.getEntity().getCommandSenderWorld().isClientSide) {
            return;
        }
        handleKillContractDeath(event);
        handleSaboteurMarkDeath(event);
        ServerPlayer player = attacker(event.getSource().getEntity());
        if (player == null && event.getSource().getDirectEntity() instanceof AbstractArrow arrow) {
            player = attacker(arrow.getOwner());
        }
        if (player == null && event.getSource().getDirectEntity() instanceof ThrowableProjectile projectile) {
            player = attacker(projectile.getOwner());
        }
        if (player == null) {
            return;
        }

        int xp = isBossLike(event.getEntity()) ? 140 : 55;
        if (event.getEntity().getTags().contains("PVEEnemy")) {
            xp += 35;
        }
        SkillTreeServer.addXp(player, xp);

        if (has(player, "warrior_banner_rally_passive")) {
            bannerRally(player);
            selfTrigger(player, "Banner Rally", ParticleTypes.HAPPY_VILLAGER, 22, SoundEvents.NOTE_BLOCK_BELL.value(), 0);
        }
        if (has(player, "warrior_oathbound_recovery_passive") && player.getRandom().nextDouble() < 0.20D) {
            selfTrigger(player, "Oathbound Recovery", ParticleTypes.TOTEM_OF_UNDYING, 18, SoundEvents.TOTEM_USE, 0);
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 40, 0, true, false));
        }
        if (has(player, "warrior_aldous_passive")) {
            addAldousStacks(player, event.getEntity());
        }
        if (has(player, "archer_throwers_flourish_passive") && isThrownWeapon(signature(event), event.getSource().getDirectEntity())) {
            grantRandomArcherBuff(player);
            selfTrigger(player, "Thrower's Flourish Finisher", ParticleTypes.CRIT, 16, SoundEvents.EXPERIENCE_ORB_PICKUP, 0);
        }
        if (has(player, "archer_scatter_finish_passive") && event.getSource().getDirectEntity() instanceof AbstractArrow deathArrow && !isGeneratedArcherArrow(deathArrow)) {
            scatterFinish(player, event.getEntity());
        }
        if (has(player, "archer_arrow_domain_passive") && event.getSource().getDirectEntity() instanceof AbstractArrow domainArrow && !isGeneratedArcherArrow(domainArrow) && cooldown(player, "CST_cd_arrow_domain", 900)) {
            startArrowDomain(player, event.getEntity());
        }
        if (has(player, "warrior_blade_colossus_passive") && isSwordLike(player.getMainHandItem()) && bladeColossusCount(player) < 5 && cooldownReady(player, "CST_cd_blade_colossus")) {
            addBladeColossusSword(player);
        }
        if (event.getEntity().getPersistentData().hasUUID("CSTExecutorPlayer") && event.getEntity().getPersistentData().getUUID("CSTExecutorPlayer").equals(player.getUUID())) {
            event.getEntity().getPersistentData().remove("CSTExecutorPlayer");
            event.getEntity().getPersistentData().remove("CSTExecutorCheck");
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 40, 2, true, false));
            player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 200, 0, true, false));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 0, true, false));
            selfTrigger(player, "Execution Confirmed", ParticleTypes.TOTEM_OF_UNDYING, 28, SoundEvents.EXPERIENCE_ORB_PICKUP, 0);
        }
        String mageKillSchool = mageLastKillSchool(player, event.getEntity());
        if (has(player, "mage_meteor_memory_passive") && (isSchool(mageKillSchool, "fire") || isSchool(mageKillSchool, "ender", "void") || isSchool(mageKillSchool, "nature")) && cooldown(player, "CST_cd_meteor_memory", 600)) {
            setFlag(player, "CSTMeteorMemory", 240);
            selfTrigger(player, "Meteor Memory Ready: Next Magic +100%", ParticleTypes.FLAME, 24, SoundEvents.BLAZE_SHOOT, 0);
        }
        if (has(player, "mage_rooted_mana_passive") && isSchool(mageKillSchool, "nature")) {
            MagicData.getPlayerMagicData(player).addMana(10.0f);
            selfTrigger(player, "Rooted Mana +10", ParticleTypes.HAPPY_VILLAGER, 18, SoundEvents.ENCHANTMENT_TABLE_USE, 0);
        }
        if (has(player, "mage_evokers_return_passive") && isSchool(mageKillSchool, "evocation")) {
            reduceLastSpellCooldown(player, 0.75D);
            selfTrigger(player, "Evoker's Return -75% CD", ParticleTypes.WITCH, 20, SoundEvents.EVOKER_CAST_SPELL, 0);
        }
        if (has(player, "mage_void_echo_passive") && (isSchool(mageKillSchool, "ender", "void"))) {
            voidEcho(player, event.getEntity());
        }
        if (hasAny(player, "rogue_tiger_claw_passive", "rogue_execution_chain_passive")) {
            tigerClawFinisher(player, event.getEntity());
        }
        if (has(player, "rogue_cutpurse_luck_passive")) {
            addCutpurseLuck(player);
        }
        if (has(player, "rogue_lotus_recovery_passive") && (event.getEntity().hasEffect(MobEffects.POISON) || isPoison(signature(event)))) {
            selfTrigger(player, "Lotus Recovery +1.5 HP", ParticleTypes.HEART, 16, SoundEvents.BREWING_STAND_BREW, 0);
            player.heal(1.5f);
        }
    }

    @SubscribeEvent
    public static void onLootingLevel(LootingLevelEvent event) {
        ServerPlayer player = attacker(event.getDamageSource().getEntity());
        if (player == null || !has(player, "rogue_cutpurse_luck_passive")) {
            return;
        }
        int tier = cutpurseLootingTier(player);
        if (tier > 0) {
            event.setLootingLevel(Math.max(event.getLootingLevel(), tier));
        }
    }

    @SubscribeEvent
    public static void onSpellCast(SpellOnCastEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.getCommandSenderWorld().isClientSide || !"mage".equals(SkillTreeServer.path(player))) {
            return;
        }
        String school = schoolKey(event.getSchoolType());
        CompoundTag tag = player.getPersistentData();
        tag.putString("CSTMageLastCastSchool", school);
        tag.putString("CSTMageLastCastSpell", event.getSpellId());
        tag.putInt("CSTMageLastManaCost", event.getManaCost());
        clearPendingElementalAvatar(player);

        if (isSchool(school, "fire")) CombatAbilities.beginFireCast(player);
        handleElementalAvatarCast(player, school, "mage_dire_wolf_passive", "lightning", "CSTDireWolfLightningCasts", "CST_cd_dire_wolf", "Dire Wolf", "dire_wolf", ParticleTypes.ELECTRIC_SPARK, SoundEvents.WOLF_GROWL, "lightning");
        handleElementalAvatarCast(player, school, "mage_frost_leviathan_passive", "ice", "CSTFrostLeviathanIceCasts", "CST_cd_frost_leviathan", "Frost Leviathan", "frost_leviathan", ParticleTypes.SNOWFLAKE, SoundRegistry.ICE_CAST.get(), "ice", "frost", "cryo");
        handleElementalAvatarCast(player, school, "mage_crimson_seraph_passive", "blood", "CSTCrimsonSeraphBloodCasts", "CST_cd_crimson_seraph", "Crimson Seraph", "crimson_seraph", ParticleTypes.DAMAGE_INDICATOR, SoundEvents.WITHER_SHOOT, "blood");
        handleElementalAvatarCast(player, school, "mage_solar_archangel_passive", "holy", "CSTSolarArchangelHolyCasts", "CST_cd_solar_archangel", "Solar Archangel", "solar_archangel", ParticleTypes.END_ROD, SoundEvents.BEACON_ACTIVATE, "holy");
        handleElementalAvatarCast(player, school, "mage_void_reaper_passive", "ender", "CSTVoidReaperEnderCasts", "CST_cd_void_reaper", "Void Reaper", "void_reaper", ParticleTypes.REVERSE_PORTAL, SoundEvents.ENDERMAN_SCREAM, "ender", "void");
        handleElementalAvatarCast(player, school, "mage_worldroot_titan_passive", "nature", "CSTWorldrootTitanNatureCasts", "CST_cd_worldroot_titan", "Worldroot Titan", "worldroot_titan", ParticleTypes.HAPPY_VILLAGER, SoundEvents.GRASS_BREAK, "nature", "poison");
        handleElementalAvatarCast(player, school, "mage_royal_evoker_court_passive", "evocation", "CSTRoyalEvokerCourtCasts", "CST_cd_royal_evoker_court", "Royal Evoker Court", "royal_evoker_court", ParticleTypes.WITCH, SoundEvents.EVOKER_PREPARE_ATTACK, "evocation");
        handleElementalAvatarCast(player, school, "mage_ocean_emperor_passive", "aqua", "CSTOceanEmperorAquaCasts", "CST_cd_ocean_emperor", "Ocean Emperor", "ocean_emperor", ParticleTypes.BUBBLE, SoundEvents.TRIDENT_THUNDER, "aqua", "water", "hydro");
        handleElementalAvatarCast(player, school, "mage_sculk_moon_horror_passive", "eldritch", "CSTSculkMoonHorrorCasts", "CST_cd_sculk_moon_horror", "Sculk Moon Horror", "sculk_moon_horror", ParticleTypes.SCULK_SOUL, SoundEvents.WARDEN_SONIC_BOOM, "eldritch", "sculk");
        handleElementalAvatarCast(player, school, "mage_abyss_kraken_passive", "abyssal", "CSTAbyssKrakenCasts", "CST_cd_abyss_kraken", "Abyss Kraken", "abyss_kraken", ParticleTypes.SQUID_INK, SoundEvents.ELDER_GUARDIAN_CURSE, "abyssal");
        handleElementalAvatarCast(player, school, "mage_orbital_cannon_passive", "technomancy", "CSTOrbitalCannonCasts", "CST_cd_orbital_cannon", "Orbital Cannon", "orbital_cannon", ParticleTypes.ELECTRIC_SPARK, SoundEvents.BEACON_POWER_SELECT, "technomancy", "techno");

        if (has(player, "mage_elemental_roulette_passive")) {
            String previous = tag.getString("CSTElementalRouletteLast");
            if (!previous.isBlank() && !previous.equals(school)) {
                setFlag(player, "CSTElementalRouletteBoost", 160);
                selfTrigger(player, "Elemental Roulette Ready: Next Magic +25%", ParticleTypes.WITCH, 22, SoundEvents.AMETHYST_BLOCK_CHIME, 0);
            }
            tag.putString("CSTElementalRouletteLast", school);
        }
        if (has(player, "mage_holy_pulse_passive") && isSchool(school, "holy") && pulse(player, "CSTHolyPulse", 2)) {
            holyPulse(player);
        }
        if (has(player, "mage_radiant_ward_passive") && event.getManaCost() > 300 && cooldown(player, "CST_cd_radiant_ward", 2400)) {
            setFlag(player, "CSTRadiantWard", 600);
            if (has(player, "mage_holy_pulse_passive")) {
                fakeFloorRing(player, player.position(), 7.5D, 0.9D, 160, List.of(Blocks.GOLD_BLOCK.defaultBlockState(), Blocks.WHITE_CONCRETE.defaultBlockState(), Blocks.SMOOTH_QUARTZ.defaultBlockState(), Blocks.GLOWSTONE.defaultBlockState()), 0.88D);
            }
            selfTrigger(player, "Radiant Ward Sphere", ParticleTypes.END_ROD, 44, SoundEvents.BEACON_ACTIVATE, 0);
            tickRadiantWard(player);
        }
    }

    @SubscribeEvent
    public static void onManaChange(ChangeManaEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || player.getCommandSenderWorld().isClientSide) {
            return;
        }
        boolean manaWell = has(player, "mage_mana_well_passive");
        boolean manaImplosion = has(player, "mage_mana_implosion_passive");
        if (!manaWell && !manaImplosion) {
            return;
        }
        float maxMana = maxMana(player);
        if (manaImplosion && event.getNewMana() < event.getOldMana() && event.getNewMana() <= 0.0f && cooldown(player, "CST_cd_mana_implosion", 600)) {
            event.setNewMana(maxMana * 0.25f);
            manaImplosion(player);
            return;
        }
        if (manaWell && event.getNewMana() < event.getOldMana() && event.getNewMana() <= maxMana * 0.20f && cooldown(player, "CST_cd_mana_well", 1800)) {
            event.setNewMana(maxMana);
            selfTrigger(player, "Mana Well Full", ParticleTypes.ENCHANT, 36, SoundEvents.ENCHANTMENT_TABLE_USE, 0);
        }
    }

    @SubscribeEvent
    public static void onSpellDamage(SpellDamageEvent event) {
        if (!(event.getSpellDamageSource().getEntity() instanceof ServerPlayer player) || player.getCommandSenderWorld().isClientSide || !"mage".equals(SkillTreeServer.path(player))) {
            return;
        }
        LivingEntity target = event.getEntity();
        AbstractSpell spell = event.getSpellDamageSource().spell();
        String school = spell == null ? "" : schoolKey(spell.getSchoolType());
        float original = event.getAmount();
        float bonus = 0.0f;
        rememberMageSpellDamage(player, target, event.getAmount(), school, spell);
        if (isSchool(school, "fire")) {
            player.getPersistentData().putFloat("CSTMageLastFireDamage", Math.max(1.0F, event.getAmount()));
        }
        if (isSchool(school, "lightning")) {
            player.getPersistentData().putFloat("CSTMageLastLightningDamage", Math.max(1.0F, event.getAmount()));
        }
        if (isSchool(school, "ice", "frost", "cryo")) {
            player.getPersistentData().putFloat("CSTMageLastIceDamage", Math.max(1.0F, event.getAmount()));
        }
        if (isSchool(school, "blood")) {
            player.getPersistentData().putFloat("CSTMageLastBloodDamage", Math.max(1.0F, event.getAmount()));
        }
        if (isSchool(school, "holy")) {
            player.getPersistentData().putFloat("CSTMageLastHolyDamage", Math.max(1.0F, event.getAmount()));
        }
        if (isSchool(school, "ender", "void")) {
            player.getPersistentData().putFloat("CSTMageLastEnderDamage", Math.max(1.0F, event.getAmount()));
        }
        if (isSchool(school, "nature", "poison")) {
            player.getPersistentData().putFloat("CSTMageLastNatureDamage", Math.max(1.0F, event.getAmount()));
        }
        if (isSchool(school, "evocation")) {
            player.getPersistentData().putFloat("CSTMageLastEvocationDamage", Math.max(1.0F, event.getAmount()));
        }
        if (isSchool(school, "aqua", "water", "hydro")) {
            player.getPersistentData().putFloat("CSTMageLastAquaDamage", Math.max(1.0F, event.getAmount()));
        }
        if (isSchool(school, "eldritch", "sculk")) {
            player.getPersistentData().putFloat("CSTMageLastEldritchDamage", Math.max(1.0F, event.getAmount()));
        }
        if (isSchool(school, "abyssal")) {
            player.getPersistentData().putFloat("CSTMageLastAbyssalDamage", Math.max(1.0F, event.getAmount()));
        }
        if (isSchool(school, "technomancy", "techno")) {
            player.getPersistentData().putFloat("CSTMageLastTechnomancyDamage", Math.max(1.0F, event.getAmount()));
        }
        if (has(player, "mage_unlawful_art_passive")) {
            trigger(player, target, "Unlawful Art -80% Magic", ParticleTypes.REVERSE_PORTAL, 18, SoundEvents.WITHER_SHOOT, 45);
        }
        if (has(player, "mage_elemental_roulette_passive") && flag(player, "CSTElementalRouletteBoost")) {
            clearFlag(player, "CSTElementalRouletteBoost");
            trigger(player, target, "Elemental Roulette Release +25%", ParticleTypes.WITCH, 20, SoundEvents.AMETHYST_BLOCK_CHIME, 0);
            bonus += 0.25f;
        }
        if (has(player, "mage_meteor_memory_passive") && flag(player, "CSTMeteorMemory")) {
            clearFlag(player, "CSTMeteorMemory");
            trigger(player, target, "Meteor Memory Release +100%", ParticleTypes.FLAME, 34, SoundEvents.GENERIC_EXPLODE, 0);
            bonus += 1.00f;
        }
        if (has(player, "mage_arcane_surge_passive") && player.getPersistentData().getInt("CSTArcaneSurgeStacks") > 0 && cooldown(player, "CST_cd_arcane_surge_release", 200)) {
            int stacks = Math.min(100, player.getPersistentData().getInt("CSTArcaneSurgeStacks"));
            player.getPersistentData().putInt("CSTArcaneSurgeStacks", 0);
            trigger(player, target, "Arcane Surge Release +" + stacks + "%", ParticleTypes.ENCHANT, 28, SoundEvents.ENCHANTMENT_TABLE_USE, 0);
            bonus += stacks * 0.01f;
        }
        if (has(player, "mage_night_witch_passive")) {
            if (isNight(player.serverLevel()) && isSchool(school, "ender", "void")) {
                trigger(player, target, "Night Witch Ender +350%", ParticleTypes.REVERSE_PORTAL, 34, SoundEvents.ENDERMAN_SCREAM, 30);
                bonus += 3.50f;
            } else if (!isNight(player.serverLevel())) {
                if (isSchool(school, "ender", "void")) {
                    trigger(player, target, "Night Witch Day Ender -75%", ParticleTypes.SMOKE, 12, SoundEvents.WITCH_HURT, 60);
                    bonus -= 0.75f;
                } else {
                    bonus -= 0.15f;
                }
            }
        }
        if (has(player, "mage_solar_eclipse_passive")) {
            boolean day = isDay(player.serverLevel());
            boolean empowered = day ? isSchool(school, "holy", "fire") : isSchool(school, "ender", "void", "blood");
            if (empowered) {
                trigger(player, target, day ? "Solar Eclipse Day +100%" : "Solar Eclipse Night +100%", day ? ParticleTypes.END_ROD : ParticleTypes.REVERSE_PORTAL, 30, day ? SoundEvents.BEACON_POWER_SELECT : SoundEvents.ENDERMAN_TELEPORT, 25);
                bonus += 1.00f;
            } else {
                trigger(player, target, day ? "Solar Eclipse Day Mismatch -100%" : "Solar Eclipse Night Mismatch -100%", ParticleTypes.SMOKE, 12, SoundEvents.WITCH_HURT, 60);
                bonus -= 1.00f;
            }
        }
        if (has(player, "mage_grand_archivum_passive") && grandArchivumEmpowered(player)) {
            trigger(player, target, "Grand Archivum x300%", ParticleTypes.ENCHANT, 26, SoundEvents.ENCHANTMENT_TABLE_USE, 45);
            bonus += 2.00f;
        }

        if (has(player, "mage_pyroclast_overload_passive") && isSchool(school, "fire") && cooldown(player, "CST_cd_pyroclast", 1800)) {
            boolean solarLink = has(player, "mage_solar_eclipse_passive") && isDay(player.serverLevel());
            trigger(player, target, solarLink ? "Solar Pyroclast Chain" : "Pyroclast Chain", ParticleTypes.FLAME, solarLink ? 54 : 34, SoundEvents.BLAZE_SHOOT, 0);
            chainFire(player, target, Math.max(2.0f, original * (solarLink ? 0.65f : 0.45f)), solarLink ? 14 : 10);
        }
        if (has(player, "mage_cryo_lock_passive") && isSchool(school, "ice") && cooldown(player, "CST_cd_cryo_lock", 900)) {
            boolean chronoLink = has(player, "mage_chrono_reversal_passive");
            trigger(player, target, chronoLink ? "Time Frost Cryo Lock" : "Cryo Lock Slowness III", ParticleTypes.SNOWFLAKE, chronoLink ? 48 : 30, SoundEvents.GLASS_BREAK, 0);
            fakeFloorCircle(player, target.position(), 3.0D, 160, List.of(Blocks.ICE.defaultBlockState(), Blocks.PACKED_ICE.defaultBlockState(), Blocks.SNOW_BLOCK.defaultBlockState(), Blocks.BLUE_ICE.defaultBlockState()), 0.62D);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, chronoLink ? 760 : 600, chronoLink ? 4 : 2, true, false));
            bonus += 0.20f;
        }
        if (has(player, "mage_storm_conduit_passive") && isSchool(school, "lightning") && cooldown(player, "CST_cd_storm_conduit", 2000)) {
            trigger(player, target, "Storm Conduit Chain", ParticleTypes.ELECTRIC_SPARK, 36, SoundEvents.TRIDENT_THUNDER, 0);
            chainLightning(player, target, Math.max(2.0f, original * 0.55f), 5);
        }
        if (has(player, "mage_blood_pact_passive") && isSchool(school, "blood") && cooldown(player, "CST_cd_blood_pact", 600)) {
            boolean abyssalLink = has(player, "mage_abyssal_bargain_passive");
            float heal = Math.max(1.0f, original * (abyssalLink ? 0.55f : 0.35f));
            player.heal(heal);
            markBleed(player, target);
            if (abyssalLink) {
                target.addEffect(new MobEffectInstance(MobEffects.WITHER, 160, 1, true, false));
                target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, 2, true, false));
                player.hurt(player.damageSources().magic(), 1.0F);
            }
            trigger(player, target, abyssalLink ? "Abyssal Blood Pact +" + Math.round(heal) + " HP" : "Blood Pact +" + Math.round(heal) + " HP", ParticleTypes.DAMAGE_INDICATOR, abyssalLink ? 46 : 28, SoundEvents.WITHER_SHOOT, 0);
            bonus += abyssalLink ? 0.55f : 0.30f;
        }

        if (Math.abs(bonus) > 0.0001f) {
            event.setAmount(event.getAmount() * Math.max(0.01f, 1.0f + bonus));
        }
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (entity.getCommandSenderWorld().isClientSide) {
            return;
        }
        if (entity.getPersistentData().getBoolean("CSTShadowClone") && entity.getPersistentData().getInt("CSTShadowCloneExpire") <= entity.tickCount) {
            if (entity.getCommandSenderWorld() instanceof ServerLevel level) {
                level.sendParticles(ParticleTypes.POOF, entity.getX(), entity.getY() + entity.getBbHeight() * 0.5D, entity.getZ(), 18, 0.35D, 0.45D, 0.35D, 0.04D);
                level.playSound(null, entity.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 0.7F, 1.35F);
            }
            entity.discard();
            return;
        }
        if (entity.getPersistentData().getBoolean("CSTShadowTheatreClone") && entity.getPersistentData().getInt("CSTShadowTheatreExpire") <= entity.tickCount) {
            if (entity.getCommandSenderWorld() instanceof ServerLevel level) {
                level.sendParticles(ParticleTypes.POOF, entity.getX(), entity.getY() + entity.getBbHeight() * 0.5D, entity.getZ(), 18, 0.35D, 0.45D, 0.35D, 0.04D);
            }
            entity.discard();
            return;
        }
        if (entity.getPersistentData().getBoolean("CSTAfterimage") && entity.getPersistentData().getInt("CSTAfterimageExpire") <= entity.tickCount) {
            if (entity.getCommandSenderWorld() instanceof ServerLevel level) {
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, entity.getX(), entity.getY() + entity.getBbHeight() * 0.5D, entity.getZ(), 14, 0.28D, 0.35D, 0.28D, 0.06D);
            }
            entity.discard();
            return;
        }
        if (entity instanceof ArmorStand image && entity.getPersistentData().getBoolean("CSTAfterimage")) {
            tickAfterimage(image);
            return;
        }
        recordTimeSnapshot(entity);
        tickActiveRewind(entity);
        CompoundTag tag = entity.getPersistentData();
        tickStackedBleed(entity);
        if (tag.hasUUID("CSTExecutorPlayer") && tag.getInt("CSTExecutorCheck") <= entity.tickCount && entity.isAlive()) {
            if (entity.getCommandSenderWorld() instanceof ServerLevel level) {
                if (level.getPlayerByUUID(tag.getUUID("CSTExecutorPlayer")) instanceof ServerPlayer player) {
                    punishExecutor(player);
                }
            }
            tag.remove("CSTExecutorPlayer");
            tag.remove("CSTExecutorCheck");
        }
    }

    private static void handleDefensePassives(LivingHurtEvent event, ServerPlayer defender) {
        SkillTreeDefinitions.StatBlock stats = SkillTreeServer.totalStats(defender);
        String sig = signature(event);
        boolean magic = sig.contains("magic") || sig.contains("spell") || sig.contains("irons_spellbooks");
        boolean fire = sig.contains("fire") || sig.contains("lava") || sig.contains("burn");
        boolean melee = event.getSource().getDirectEntity() instanceof LivingEntity && event.getSource().getDirectEntity() == event.getSource().getEntity();
        boolean low = defender.getHealth() <= defender.getMaxHealth() * 0.36f;
        boolean smokeLow = defender.getHealth() - event.getAmount() <= defender.getMaxHealth() * 0.20f;
        boolean recallLow = defender.getHealth() - event.getAmount() <= defender.getMaxHealth() * 0.10f;
        boolean poisonDamage = isPoison(sig) || sig.contains("potion") || sig.contains("wither");
        if (has(defender, "rogue_shadow_theatre_passive") && ACTIVE_SHADOW_THEATRES.containsKey(defender.getUUID())) {
            shadowTheatreSwap(defender);
            event.setAmount(event.getAmount() * 0.35f);
            selfTrigger(defender, "Shadow Theatre Swap", ParticleTypes.CAMPFIRE_COSY_SMOKE, 28, SoundEvents.ENDERMAN_TELEPORT, 25);
        }
        if (has(defender, "rogue_shadow_theatre_passive") && smokeLow && !ACTIVE_SHADOW_THEATRES.containsKey(defender.getUUID()) && cooldown(defender, "CST_cd_shadow_theatre", 1800)) {
            event.setCanceled(true);
            startShadowTheatre(defender);
            return;
        }
        if (has(defender, "mage_chrono_reversal_passive") && defender.getHealth() - event.getAmount() <= defender.getMaxHealth() * 0.10f && cooldown(defender, "CST_cd_chrono_reversal", 1200)) {
            event.setCanceled(true);
            triggerTimeReverse(defender);
            return;
        }
        if (has(defender, "warrior_shield_crush_passive") && isShieldBlocking(defender) && event.getSource().getEntity() instanceof LivingEntity attacker) {
            event.setAmount(event.getAmount() * 0.15f);
            boolean fireGiantCrush = has(defender, "warrior_fire_giant_passive");
            knockbackTarget(defender, attacker, fireGiantCrush ? 6.4D : 4.8D);
            attacker.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 255, true, false));
            attacker.hurt(defender.damageSources().thorns(defender), fireGiantCrush ? TreeSkillDamage.FIRE_THORNS : TreeSkillDamage.THORNS);
            if (fireGiantCrush) {
                attacker.setSecondsOnFire(7);
                defender.serverLevel().sendParticles(ParticleTypes.FLAME, attacker.getX(), attacker.getY() + attacker.getBbHeight() * 0.55D, attacker.getZ(), 26, 0.35D, 0.35D, 0.35D, 0.06D);
                Vec3 front = defender.position().add(defender.getLookAngle().normalize().scale(2.0D));
                fakeFloorCircle(defender, front, 2.6D, 160, List.of(Blocks.MAGMA_BLOCK.defaultBlockState(), Blocks.NETHERRACK.defaultBlockState(), Blocks.BLACKSTONE.defaultBlockState()), 0.72D);
            }
            trigger(defender, attacker, fireGiantCrush ? "Shield Crush + Fire Giant" : "Shield Crush", fireGiantCrush ? ParticleTypes.FLAME : ParticleTypes.CRIT, fireGiantCrush ? 42 : 28, SoundEvents.SHIELD_BLOCK, 25);
        }
        if (has(defender, "warrior_golem_heart_passive") && event.getAmount() > 0.0f) {
            addGolemWeight(defender);
        }
        if (has(defender, "warrior_mountain_blood_passive") && event.getAmount() > 0.0f) {
            addMountainBlood(defender);
        }
        if (has(defender, "warrior_last_stand_passive") && (defender.getHealth() <= defender.getMaxHealth() * 0.05f || event.getAmount() >= defender.getHealth()) && cooldown(defender, "CST_cd_last_stand", 2400)) {
            event.setCanceled(true);
            defender.setHealth(1.0f);
            defender.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 3, true, false));
            defender.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 255, true, false));
            defender.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 5, true, false));
            defender.addEffect(new MobEffectInstance(MobEffects.JUMP, 200, 2, true, false));
            knockbackNearby(defender, 4.0D, 2.25D);
            selfTrigger(defender, "Last Stand", ParticleTypes.TOTEM_OF_UNDYING, 36, SoundEvents.TOTEM_USE, 0);
            return;
        }
        if (has(defender, "warrior_shield_counter_passive") && defender.getRandom().nextDouble() < 0.08D) {
            event.setCanceled(true);
            selfTrigger(defender, "Shield Counter Nullify", ParticleTypes.ENCHANT, 20, SoundEvents.SHIELD_BLOCK, 0);
            return;
        }
        if (has(defender, "mage_spellguard_passive") && flag(defender, "CSTSpellguard") && incomingProjectile(event)) {
            event.setCanceled(true);
            selfTrigger(defender, "Spellguard Reflect", ParticleTypes.ENCHANT, 24, SoundEvents.SHIELD_BLOCK, 15);
            if (has(defender, "mage_storm_conduit_passive") && event.getSource().getEntity() instanceof LivingEntity attacker) {
                trigger(defender, attacker, "Spellguard Conduit", ParticleTypes.ELECTRIC_SPARK, 36, SoundEvents.TRIDENT_THUNDER, 20);
                chainLightning(defender, attacker, Math.max(3.0F, event.getAmount() * 0.75F), 3);
            }
            return;
        }
        if (has(defender, "mage_spellguard_passive") && has(defender, "mage_storm_conduit_passive") && flag(defender, "CSTSpellguard") && magic && event.getSource().getEntity() instanceof LivingEntity attacker) {
            trigger(defender, attacker, "Spellguard Storm Conduit", ParticleTypes.ELECTRIC_SPARK, 36, SoundEvents.TRIDENT_THUNDER, 20);
            chainLightning(defender, attacker, Math.max(3.0F, event.getAmount() * 0.60F), 3);
        }
        if (hasAny(defender, "rogue_specter_recall_passive", "rogue_specter_slip_passive") && recallLow && cooldown(defender, "CST_cd_specter_recall", 3600)) {
            event.setCanceled(true);
            specterRecall(defender);
            return;
        }
        if (has(defender, "rogue_smoke_veil_passive") && smokeLow && cooldown(defender, "CST_cd_smoke_veil", 2400)) {
            event.setCanceled(true);
            smokeVeil(defender);
            return;
        }
        if (hasAny(defender, "rogue_evasive_dodge_passive", "rogue_evasive_roll_passive") && incomingProjectile(event) && cooldown(defender, "CST_cd_evasive_dodge", 100)) {
            event.setCanceled(true);
            blinkSideways(defender);
            afterSuccessfulRogueDodge(defender, event, event.getAmount());
            selfTrigger(defender, "Evasive Dodge", ParticleTypes.CLOUD, 28, SoundEvents.ENDERMAN_TELEPORT, 0);
            return;
        }

        boolean shadowStep = has(defender, "rogue_shadow_step_passive");
        double evadeChance = stats.evasion() + (shadowStep ? 0.50D : 0.0D);
        if (evadeChance > 0.0D && defender.getRandom().nextDouble() < evadeChance) {
            if (shadowStep) {
                event.setCanceled(true);
                blinkSideways(defender);
                afterSuccessfulRogueDodge(defender, event, event.getAmount());
                selfTrigger(defender, "Shadow Step", ParticleTypes.PORTAL, 30, SoundEvents.ENDERMAN_TELEPORT, 0);
                return;
            }
            afterSuccessfulRogueDodge(defender, event, event.getAmount());
            event.setAmount(event.getAmount() * 0.20f);
            selfTrigger(defender, "Evasion -80%", ParticleTypes.POOF, 18, SoundEvents.PLAYER_ATTACK_SWEEP, 20);
        }
        if (has(defender, "mage_abyssal_bargain_passive")) {
            event.setAmount(event.getAmount() * 1.45f);
            selfTrigger(defender, "Abyssal Bargain Exposed", ParticleTypes.SOUL_FIRE_FLAME, 10, SoundEvents.WITHER_SHOOT, 100);
        }
        if (has(defender, "mage_arcane_surge_passive")) {
            addArcaneSurge(defender, magic ? 5 : 1);
        }

        if (has(defender, "warrior_dragonsteel_hide_passive") && (fire || magic || poisonDamage)) {
            event.setAmount(event.getAmount() * 0.50f);
            defender.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 120, 0, true, false));
            selfTrigger(defender, "Dragonsteel Hide -50%", ParticleTypes.FLAME, 16, SoundEvents.ARMOR_EQUIP_NETHERITE, 45);
        }
        if (has(defender, "warrior_wardens_revenge_passive") && !wardenReady(defender)) {
            int hits = defender.getPersistentData().getInt("CSTWardenHits") + 1;
            CombatAbilities.treeProgress(defender, "warrior_wardens_revenge_passive", hits, 10);
            defender.getPersistentData().putInt("CSTWardenHits", hits);
            if (hits < 10 && hits % 2 == 0) {
                defender.displayClientMessage(Component.literal("Warden's Revenge " + hits + "/10").withStyle(ChatFormatting.DARK_AQUA), true);
            }
            if (hits >= 10) {
                setWardenReady(defender, true);
                selfTrigger(defender, "Warden's Revenge Ready", ParticleTypes.ANGRY_VILLAGER, 18, SoundEvents.WARDEN_ANGRY, 0);
            }
        }
        if (has(defender, "warrior_trollhide_surge_passive")) {
            event.setAmount(event.getAmount() * 0.60f);
            selfTrigger(defender, "Trollhide Surge -40%", ParticleTypes.HAPPY_VILLAGER, 10, SoundEvents.RAVAGER_ROAR, 80);
        }
        if (has(defender, "warrior_paladin_vow_passive") && (low || fire || magic) && cooldown(defender, "CST_cd_paladin_vow", 180)) {
            defender.clearFire();
            defender.removeEffect(MobEffects.POISON);
            defender.removeEffect(MobEffects.WITHER);
            defender.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 90, 0, true, false));
            selfTrigger(defender, "Paladin Vow", ParticleTypes.TOTEM_OF_UNDYING, 16, SoundEvents.BEACON_POWER_SELECT, 80);
        }
        if (has(defender, "archer_skirmisher_step_passive") && cooldownReady(defender, "CST_cd_skirmisher")
                && defender.getRandom().nextDouble() < 0.35D && cooldown(defender, "CST_cd_skirmisher", 45)) {
            event.setCanceled(true);
            blinkSideways(defender);
            defender.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 1, true, false));
            selfTrigger(defender, "Skirmisher Step", ParticleTypes.CLOUD, 18, SoundEvents.ENDERMAN_TELEPORT, 0);
            return;
        }
        if (has(defender, "mage_spellguard_passive") && magic && cooldown(defender, "CST_cd_spellguard", 1200)) {
            event.setAmount(event.getAmount() * 0.25f);
            setFlag(defender, "CSTSpellguard", 240);
            defender.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 240, 0, true, false));
            selfTrigger(defender, "Spellguard -75% Magic", ParticleTypes.WITCH, 24, SoundEvents.EVOKER_CAST_SPELL, 0);
        }
    }

    private static double passiveDamage(ServerPlayer player, LivingEntity target, LivingHurtEvent event, boolean projectile, boolean thrown, boolean magic) {
        double bonus = 0.0;
        String sig = signature(event);
        Entity direct = event.getSource().getDirectEntity();
        boolean volleyArrow = direct != null && direct.getTags().contains("CSTVolleyArrow");
        boolean shotProjectile = projectile && !volleyArrow;
        boolean criticalArrow = isCriticalArrow(direct) && player.getRandom().nextDouble() < critChance(player);
        boolean thrownWeapon = isThrownWeapon(sig, direct);
        boolean melee = !projectile && !thrown && !magic;
        boolean low = player.getHealth() <= player.getMaxHealth() * 0.36f;
        boolean finalWhisperTarget = target.getHealth() <= target.getMaxHealth() * 0.50f;
        boolean executeTarget = target.getHealth() <= target.getMaxHealth() * 0.30f;
        boolean assassinTarget = target.getHealth() <= target.getMaxHealth() * 0.20f;
        boolean far = player.distanceTo(target) >= 16.0f;
        boolean veryFar = player.distanceTo(target) >= 22.0f;
        boolean poison = isPoison(sig) || target.hasEffect(MobEffects.POISON);
        boolean boss = isBossLike(target);
        boolean siege = isGateSiegeTarget(target);
        boolean commander = isCommander(target);

        if (has(player, "rogue_time_freeze_passive") && melee && player.isShiftKeyDown() && isMeleeCritical(player) && !ACTIVE_TIME_FREEZES.containsKey(player.getUUID()) && cooldown(player, "CST_cd_time_freeze", 1500)) {
            startTimeFreeze(player);
        }
        if ("mage".equals(SkillTreeServer.path(player)) && melee && !player.isShiftKeyDown() && isMeleeCritical(player)) {
            if (has(player, "mage_grimoire_aegis_passive") && !ACTIVE_GRIMOIRE_AEGIS.containsKey(player.getUUID()) && cooldown(player, "CST_cd_grimoire_aegis", 1500)) {
                trigger(player, target, "Grimoire Aegis", ParticleTypes.ENCHANT, 58, SoundEvents.ENCHANTMENT_TABLE_USE, 0);
                startGrimoireAegis(player);
                bonus += 0.15D;
            }
            if (has(player, "mage_grand_archivum_passive") && !ACTIVE_GRAND_ARCHIVUMS.containsKey(player.getUUID()) && cooldown(player, "CST_cd_grand_archivum", 2400)) {
                trigger(player, target, "Grand Archivum", ParticleTypes.ENCHANT, 120, SoundEvents.EVOKER_PREPARE_SUMMON, 0);
                startGrandArchivum(player, target);
                bonus += 0.20D;
            }
        }
        ActiveTimeFreeze timeFreeze = ACTIVE_TIME_FREEZES.get(player.getUUID());
        if (timeFreeze != null && melee && isPveEnemy(target)) {
            addTimeFreezeDamage(player, target, event.getAmount());
            event.setAmount(0.0F);
            return 0.0D;
        }

        if (melee && !isMeleeCritical(player) && player.getRandom().nextDouble() < critChance(player)) {
            double critDamage = critDamageBonus(player);
            double multiplier = 2.0D + critDamage;
            trigger(player, target, "Critical Hit x" + String.format(Locale.ROOT, "%.1f", multiplier), ParticleTypes.CRIT, 18, SoundEvents.PLAYER_ATTACK_CRIT, 8);
            bonus += 1.0D + critDamage;
        }

        if (has(player, "warrior_aldous_passive")) {
            bonus -= 0.90D;
            if (melee) {
                int hits = player.getPersistentData().getInt("CSTAldousHits") + 1;
                if (hits >= 6) {
                    player.getPersistentData().putInt("CSTAldousHits", 0);
                    int stacks = Math.min(2000, player.getPersistentData().getInt("CSTAldousStacks"));
                    double stackBonus = stacks * 0.01D;
                    trigger(player, target, "Aldous Damage Stack +" + stacks + "%", ParticleTypes.SONIC_BOOM, 28, SoundEvents.WARDEN_SONIC_BOOM, 0);
                    target.getPersistentData().putUUID("CSTAldousBurstKiller", player.getUUID());
                    bonus += 0.90D + stackBonus;
                } else {
                    player.getPersistentData().putInt("CSTAldousHits", hits);
                    if (target.getPersistentData().hasUUID("CSTAldousBurstKiller") && target.getPersistentData().getUUID("CSTAldousBurstKiller").equals(player.getUUID())) {
                        target.getPersistentData().remove("CSTAldousBurstKiller");
                    }
                }
            }
        }
        if (has(player, "warrior_golem_heart_passive")) {
            bonus -= 0.75D;
        }
        if (has(player, "warrior_fire_giant_passive")) {
            bonus -= 0.30D;
        }
        if (has(player, "warrior_golem_slam_passive") && melee) {
            boolean golemHeart = has(player, "warrior_golem_heart_passive");
            if (pulse(player, "CSTGolemSlam", golemHeart ? 2 : 10)) {
                trigger(player, target, golemHeart ? "Golem Slam 4x4" : "Golem Slam 3x3", ParticleTypes.EXPLOSION, 28, SoundEvents.ANVIL_LAND, 0);
                golemSlam(player, target, golemHeart ? 2.0D : 1.5D);
                bonus += 0.35D;
            }
        }
        if (has(player, "warrior_golems_vow_passive") && melee && !ACTIVE_GOLEM_VOWS.containsKey(player.getUUID()) && pulse(player, "CSTGolemsVowHits", 3) && cooldown(player, "CST_cd_golems_vow", 1800)) {
            boolean golemHeart = has(player, "warrior_golem_heart_passive");
            trigger(player, target, golemHeart ? "Golem's Vow: Star Collapse" : "Golem's Vow", golemHeart ? ParticleTypes.END_ROD : ParticleTypes.CAMPFIRE_COSY_SMOKE, golemHeart ? 70 : 42, golemHeart ? SoundEvents.BEACON_ACTIVATE : SoundEvents.ANVIL_LAND, 0);
            startGolemsVow(player, target, TreeSkillDamage.scaled(event.getAmount(), golemHeart ? TreeSkillDamage.GOLEM_VOW_LINK : TreeSkillDamage.GOLEM_VOW, 2), golemHeart);
        }
        if (has(player, "warrior_heaven_splitter_passive") && melee && !ACTIVE_HEAVEN_SPLITTERS.containsKey(player.getUUID()) && pulse(player, "CSTHeavenSplitterHits", 2) && cooldown(player, "CST_cd_heaven_splitter", 1800)) {
            trigger(player, target, has(player, "warrior_blade_colossus_passive") && bladeColossusCount(player) > 0 ? "Heaven Splitter + Blade Colossus" : "Heaven Splitter", ParticleTypes.FLASH, 72, SoundEvents.WARDEN_SONIC_BOOM, 0);
            startHeavenSplitter(player, TreeSkillDamage.scaled(event.getAmount(), TreeSkillDamage.HEAVEN, 4));
            bonus += 0.50D;
        }
        if (has(player, "warrior_castle_rook_passive") && melee && !player.isShiftKeyDown() && isMeleeCritical(player) && !ACTIVE_CASTLE_ROOKS.containsKey(player.getUUID()) && cooldown(player, "CST_cd_castle_rook", 1000)) {
            boolean golemHeart = has(player, "warrior_golem_heart_passive");
            boolean emperor = has(player, "warrior_kingdom_emperor_passive");
            trigger(player, target, golemHeart ? "Castle Rook + Golem Heart" : emperor ? "Castle Rook + Kingdom Emperor" : "Castle Rook", emperor ? ParticleTypes.ENCHANT : ParticleTypes.CRIT, golemHeart ? 76 : emperor ? 68 : 48, SoundEvents.ANVIL_LAND, 0);
            startCastleRook(player, golemHeart, emperor);
            bonus += golemHeart ? 0.55D : emperor ? 0.70D : 0.25D;
        }
        if (has(player, "warrior_kingdom_emperor_passive") && melee && !player.isShiftKeyDown() && isMeleeCritical(player) && cooldown(player, "CST_cd_kingdom_emperor", 1200)) {
            trigger(player, target, "Kingdom Emperor Battalion", ParticleTypes.ENCHANT, 110, SoundEvents.RAID_HORN.value(), 0);
            startKingdomEmperor(player, target);
            bonus += 0.40D;
        }
        if (has(player, "warrior_banner_of_last_war_passive") && melee && !player.isShiftKeyDown() && isMeleeCritical(player) && !ACTIVE_WAR_BANNERS.containsKey(player.getUUID()) && cooldown(player, "CST_cd_banner_of_last_war", 2000)) {
            boolean rally = has(player, "warrior_banner_rally_passive");
            trigger(player, target, rally ? "Banner of Last War + Banner Rally" : "Banner of Last War", rally ? ParticleTypes.TOTEM_OF_UNDYING : ParticleTypes.ENCHANT, rally ? 110 : 80, SoundEvents.RAID_HORN.value(), 0);
            startBannerOfLastWar(player, rally);
            bonus += rally ? 0.25D : 0.12D;
        }
        if (has(player, "warrior_ice_field_passive") && melee && player.isShiftKeyDown() && isMeleeCritical(player) && cooldown(player, "CST_cd_ice_field", 3300)) {
            trigger(player, target, "Ice Field 60x60", ParticleRegistry.SNOWFLAKE_PARTICLE.get(), 110, SoundRegistry.FROSTBITE_FREEZE.get(), 0);
            reactionElement(player, target, "cryo", event.getAmount(), 220, 1.25F, "Ice Field");
            startIceField(player, target);
            bonus += 0.35D;
        }
        if (melee && ACTIVE_ICE_FIELDS.containsKey(player.getUUID())) {
            iceHitBurst(player, target);
        }
        if (has(player, "warrior_hell_passive") && melee && player.isShiftKeyDown() && isMeleeCritical(player) && cooldown(player, "CST_cd_hell", 3600)) {
            trigger(player, target, "Hell Field", ParticleTypes.LAVA, 120, SoundEvents.GENERIC_EXPLODE, 0);
            reactionElement(player, target, "fire", event.getAmount(), 220, 1.35F, "Hell Field");
            startHellField(player, target);
            bonus += 0.45D;
        }
        if (melee && ACTIVE_HELL_FIELDS.containsKey(player.getUUID())) {
            hellHitBurst(player, target);
        }
        ActiveFrostMonarch frostMonarch = ACTIVE_FROST_MONARCHS.get(player.getUUID());
        if (frostMonarch != null && melee) {
            frostShardCone(player, target);
            if (pulse(player, "CSTFrostMonarchHits", 6)) {
                frostPrison(player, target);
                bonus += 0.45D;
            }
        }
        ActiveKingbreakerDuel duel = ACTIVE_KINGBREAKER_DUELS.get(player.getUUID());
        if (duel != null && duel.target.equals(target.getUUID())) {
            trigger(player, target, "Kingbreaker Duel +300%", ParticleTypes.ENCHANT, 20, SoundEvents.NOTE_BLOCK_BELL.value(), 30);
            bonus += 3.00D;
        }
        if (has(player, "warrior_kingbreaker_duel_passive") && melee && !ACTIVE_KINGBREAKER_DUELS.containsKey(player.getUUID()) && (commander || boss || target.getMaxHealth() >= 40.0F) && cooldown(player, "CST_cd_kingbreaker_duel", 1200)) {
            trigger(player, target, "Kingbreaker Duel Arena", ParticleTypes.ENCHANT, 52, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 0);
            startKingbreakerDuel(player, target);
            bonus += 3.00D;
        }
        if (has(player, "warrior_blade_colossus_passive") && melee && bladeColossusCount(player) >= 5 && cooldown(player, "CST_cd_blade_colossus", 900)) {
            trigger(player, target, "Blade Colossus Barrage", ParticleTypes.CRIT, 48, SoundEvents.TRIDENT_THROW, 0);
            float bladeDamage = launchBladeColossus(player, target);
            event.setAmount(event.getAmount() + bladeDamage);
        }
        if (has(player, "warrior_blazing_lion_passive") && melee && target.getHealth() <= target.getMaxHealth() * 0.50f && pulse(player, "CSTBlazingLionHits", 5) && cooldown(player, "CST_cd_blazing_lion", 200)) {
            trigger(player, target, has(player, "warrior_fire_giant_passive") ? "Blazing Lion + Fire Giant" : "Blazing Lion", ParticleTypes.FLAME, has(player, "warrior_fire_giant_passive") ? 70 : 42, SoundEvents.ENDER_DRAGON_GROWL, 0);
            reactionElement(player, target, "fire", event.getAmount(), 180, has(player, "warrior_fire_giant_passive") ? 1.35F : 1.0F, "Blazing Lion");
            blazingLion(player, target);
            bonus += has(player, "warrior_fire_giant_passive") ? 1.35D : 0.75D;
        }
        if (has(player, "warrior_general_quake_passive") && melee && holdingNamedItem(player, "fantasy_weapons:weapon_royal_greatsword", "General Great Sword") && pulse(player, "CSTGeneralQuakeHits", 5) && cooldown(player, "CST_cd_general_quake", 900)) {
            trigger(player, target, "Secret Technique: General Quake", ParticleTypes.EXPLOSION, 58, SoundEvents.GENERIC_EXPLODE, 0);
            startGeneralQuake(player, target, Math.max(2.0f, event.getAmount() * 0.35f));
            bonus += 0.50D;
        }
        if (has(player, "warrior_musou_no_hitotachi_passive") && melee && holdingNamedItem(player, "spartanfire:lightning_dragon_bone_pike", "Engulfing Lightning") && pulse(player, "CSTMusouHits", 5) && cooldown(player, "CST_cd_musou_no_hitotachi", 2200)) {
            trigger(player, target, "Secret Technique: Musou no Hitotachi", ParticleTypes.FLASH, 72, SoundEvents.TRIDENT_THUNDER, 0);
            startMusouNoHitotachi(player, target);
            event.setAmount(0.0f);
        }
        if (has(player, "warrior_siege_guardian_passive") && melee && isEnemyRecruit(target)) {
            if (commander || isCommanderRecruit(target)) {
                trigger(player, target, "Siege Guardian Commander +100%", ParticleTypes.EXPLOSION, 14, SoundEvents.ANVIL_LAND, 20);
                bonus += 1.00;
            } else {
                trigger(player, target, "Siege Guardian Recruit +35%", ParticleTypes.CRIT, 10, SoundEvents.IRON_GOLEM_ATTACK, 35);
                bonus += 0.35;
            }
            if (player.getRandom().nextDouble() < 0.40D) {
                stunTarget(player, target);
            }
        }
        if (has(player, "warrior_blood_oath_passive") && melee && isMeleeCritical(player)) {
            float heal = Math.max(0.1f, event.getAmount() * 0.01f);
            trigger(player, target, "Blood Oath +" + Math.round(heal * 10.0f) / 10.0f + " HP", ParticleTypes.DAMAGE_INDICATOR, 14, SoundEvents.PLAYER_ATTACK_CRIT, 0);
            player.heal(heal);
        }
        if (has(player, "warrior_wardens_revenge_passive")) {
            if (wardenReady(player)) {
                trigger(player, target, "Warden's Revenge +300%", ParticleTypes.SONIC_BOOM, 20, SoundEvents.WARDEN_SONIC_BOOM, 0);
                setWardenReady(player, false);
                player.getPersistentData().putInt("CSTWardenHits", 0);
                bonus += 3.00;
            } else {
                int hits = player.getPersistentData().getInt("CSTWardenHits");
                player.displayClientMessage(Component.literal("Warden's Revenge " + hits + "/10").withStyle(ChatFormatting.DARK_AQUA), true);
            }
        }
        if (has(player, "warrior_colossus_grip_passive") && melee && player.getRandom().nextDouble() < 0.20D) {
            trigger(player, target, "Colossus Grip +676%", ParticleTypes.EXPLOSION, 18, SoundEvents.GENERIC_EXPLODE, 0);
            knockbackTarget(player, target, 1.8D);
            bonus += 6.76D;
        }
        if (has(player, "warrior_crownbreaker_passive") && melee && isEnemyRecruit(target)) {
            if (commander || isCommanderRecruit(target)) {
                trigger(player, target, "Crownbreaker Commander +100%", ParticleTypes.ENCHANT, 16, SoundEvents.ANVIL_LAND, 20);
                bonus += 1.00;
            } else {
                trigger(player, target, "Crownbreaker Recruit +35%", ParticleTypes.ENCHANT, 10, SoundEvents.IRON_GOLEM_ATTACK, 35);
                bonus += 0.35;
            }
        }
        if (has(player, "warrior_cavalier_rush_passive") && melee && (player.isSprinting() || player.getVehicle() != null)) {
            trigger(player, target, "Cavalier Rush Impact", ParticleTypes.EXPLOSION, 16, SoundEvents.HORSE_GALLOP, 20);
            knockbackTarget(player, target, 2.6D);
            bonus += 0.50;
        }
        if (has(player, "warrior_paladin_vow_passive") && melee && isUndeadLike(target)) {
            trigger(player, target, "Paladin Vow +50%", ParticleTypes.END_ROD, 14, SoundEvents.BEACON_POWER_SELECT, 25);
            bonus += 0.50;
        }
        if (has(player, "warrior_war_cry_passive") && melee && player.getHealth() <= player.getMaxHealth() * 0.75f && player.getRandom().nextDouble() < 0.25D) {
            trigger(player, target, "War Cry", ParticleTypes.ANGRY_VILLAGER, 24, SoundEvents.RAVAGER_ROAR, 0);
            knockForwardEnemies(player, 3.0D, 4.0D);
            player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 40, 1, true, false));
            bonus += 0.20;
        }

        if (has(player, "archer_sniper_passive") && shotProjectile) {
            double distance = player.distanceTo(target);
            if (distance < 10.0D) {
                trigger(player, target, "Sniper Too Close: 0 Damage", ParticleTypes.SMOKE, 10, SoundEvents.ARROW_HIT, 20);
                event.setAmount(0.0f);
                return -1.0D;
            }
            double sniperBonus = (distance - 10.0D) * 0.30D;
            trigger(player, target, "Sniper +" + Math.round(sniperBonus * 100.0D) + "%", ParticleTypes.END_ROD, veryFar ? 22 : 12, SoundEvents.ARROW_HIT_PLAYER, veryFar ? 20 : 45);
            if (has(player, "archer_longshot_discipline_passive") && distance >= 16.0D) {
                trigger(player, target, "Railshot Discipline", ParticleTypes.SONIC_BOOM, 28, SoundEvents.WARDEN_SONIC_BOOM, 25);
                railShotVisual(player, target);
                player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.25F, 1.35F);
                player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.65F, 1.65F);
                Vec3 shotPath = target.position().subtract(player.position());
                fakeFloorPath(player, player.position(), shotPath, Math.min(42.0D, shotPath.horizontalDistance()), 0.9D, 160, List.of(Blocks.NETHERRACK.defaultBlockState(), Blocks.BLACKSTONE.defaultBlockState(), Blocks.BASALT.defaultBlockState(), Blocks.COAL_BLOCK.defaultBlockState()), 0.62D);
                fakeFloorCircle(player, target.position(), 2.2D, 160, List.of(Blocks.BLACKSTONE.defaultBlockState(), Blocks.NETHERRACK.defaultBlockState(), Blocks.COAL_BLOCK.defaultBlockState()), 0.55D);
                player.serverLevel().sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, target.getX(), target.getY() + 0.18D, target.getZ(), 28, 0.9D, 0.08D, 0.9D, 0.04D);
                sniperBonus *= 2.0D;
            }
            bonus += sniperBonus;
        }
        if (direct != null && direct.getTags().contains("CSTMagicArrow")) {
            trigger(player, target, "Magic Archer Pierce", ParticleTypes.END_ROD, 24, SoundEvents.BEACON_POWER_SELECT, 10);
            Vec3 magicPath = target.position().subtract(player.position());
            fakeFloorPath(player, player.position(), magicPath, Math.min(34.0D, magicPath.horizontalDistance()), 0.85D, 160, List.of(Blocks.AMETHYST_BLOCK.defaultBlockState(), Blocks.LAPIS_BLOCK.defaultBlockState(), Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState(), Blocks.GLOWSTONE.defaultBlockState()), 0.56D);
            magicArrowAoe(player, target, Math.max(1.0F, event.getAmount() * 0.45F));
            if (has(player, "archer_ricochet_shot_passive")) {
                trigger(player, target, "Magic Ricochet", ParticleTypes.END_ROD, 28, SoundEvents.CROSSBOW_HIT, 20);
                ricochetShot(player, target, Math.max(1.0F, event.getAmount() * 0.70F), 8);
            }
        }
        if (has(player, "archer_ricochet_shot_passive") && shotProjectile && player.getRandom().nextDouble() < 0.75D) {
            trigger(player, target, "Ricochet Shot", ParticleTypes.CRIT, 18, SoundEvents.CROSSBOW_HIT, 20);
            ricochetShot(player, target, Math.max(1.0f, event.getAmount() * 0.60f), 8);
        }
        if (isArcher(player) && projectile && criticalArrow) {
            trigger(player, target, "Critical Arrow x2", ParticleTypes.CRIT, 18, SoundEvents.PLAYER_ATTACK_CRIT, 12);
            bonus += 1.00;
        }
        if (has(player, "archer_supershot_passive") && shotProjectile && pulse(player, "CSTSuperShot", 6)) {
            trigger(player, target, "Supershot", ParticleTypes.CRIT, 18, SoundEvents.TRIDENT_THUNDER, 0);
            bonus += 5.00;
        }
        if (has(player, "archer_bodkin_pierce_passive") && projectile && isArmored(target)) {
            trigger(player, target, "Bodkin Pierce +30%", ParticleTypes.CRIT, 10, SoundEvents.CROSSBOW_SHOOT, 25);
            bonus += 0.30;
        }
        if (has(player, "archer_hunters_mark_passive") && projectile) {
            if (markTarget(player, target)) {
                trigger(player, target, "Hunter's Mark", ParticleTypes.GLOW, 18, SoundEvents.AMETHYST_BLOCK_CHIME, 0);
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 220, 0, true, false));
                bonus += 0.35;
            } else if (isMarked(player, target)) {
                bonus += 0.20;
            }
        }
        if (has(player, "archer_volley_rhythm_passive") && shotProjectile && pulse(player, "CSTVolleyRhythm", 4)) {
            trigger(player, target, "Volley Rhythm", ParticleTypes.CRIT, 22, SoundEvents.CROSSBOW_LOADING_END, 0);
            fakeFloorCircle(player, target.position(), 4.4D, 160, List.of(Blocks.TARGET.defaultBlockState(), Blocks.SMOOTH_STONE.defaultBlockState(), Blocks.LIGHT_GRAY_CONCRETE.defaultBlockState(), Blocks.CALCITE.defaultBlockState()), 0.58D);
            rainArrowVolley(player, target);
            bonus += 0.25;
        }
        if (has(player, "archer_royal_formation_passive") && shotProjectile && pulse(player, "CSTRoyalFormationHits", 7) && cooldown(player, "CST_cd_royal_formation", 1200)) {
            trigger(player, target, "Royal Formation", ParticleTypes.ENCHANT, 72, SoundEvents.GOAT_HORN_SOUND_VARIANTS.get(0).value(), 0);
            startRoyalFormation(player, target, Math.max(1.0F, event.getAmount() * 0.25F));
            bonus += 0.15D;
        }
        if (has(player, "archer_fire_work_show_passive") && shotProjectile && pulse(player, "CSTFireWorkShowHits", 8) && cooldown(player, "CST_cd_fire_work_show", 1200)) {
            trigger(player, target, "Fire Work Show", ParticleTypes.FIREWORK, 42, SoundEvents.FIREWORK_ROCKET_LAUNCH, 0);
            reactionElement(player, target, "fire", event.getAmount(), 160, 0.9F, "Fire Work Show");
            startFireWorkShow(player, target, Math.max(1.0f, event.getAmount() * 0.32f));
            bonus += 0.15D;
        }
        if (has(player, "archer_constellation_hunt_passive") && shotProjectile) {
            markConstellationHunt(player, target);
        }
        if (has(player, "archer_heavenly_pin_passive") && shotProjectile && cooldown(player, "CST_cd_heavenly_pin", 900)) {
            trigger(player, target, "Heavenly Pin", ParticleTypes.END_ROD, 56, SoundEvents.BEACON_ACTIVATE, 0);
            reactionElement(player, target, "holy", event.getAmount(), 180, 1.0F, "Heavenly Pin");
            startHeavenlyPin(player, target, Math.max(1.0F, event.getAmount() * 0.75F));
            bonus += 0.35D;
        }
        if (has(player, "archer_falcon_focus_passive") && projectile && far) {
            trigger(player, target, "Falcon Focus", ParticleTypes.END_ROD, 12, SoundEvents.AMETHYST_BLOCK_CHIME, 45);
            bonus += 0.35;
        }
        if (has(player, "archer_dragonpiercer_passive") && projectile && (boss || entityKey(target).contains("dragon") || !target.onGround() || target.getY() - player.getY() >= 4.0D)) {
            trigger(player, target, "Dragonpiercer", ParticleTypes.DRAGON_BREATH, 12, SoundEvents.ENDER_DRAGON_GROWL, 45);
            bonus += 0.75;
        }
        if (has(player, "archer_trappers_snare_passive") && projectile && cooldown(player, "CST_cd_trap_snare", 60)) {
            trigger(player, target, "Trapper's Snare", ParticleTypes.SPORE_BLOSSOM_AIR, 14, SoundEvents.CROSSBOW_HIT, 0);
            reactionElement(player, target, "nature", event.getAmount(), 120, 0.55F, "Trapper's Snare");
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1, true, false));
            bonus += 0.10;
        }
        if (has(player, "archer_stormbow_charge_passive") && shotProjectile && player.getRandom().nextDouble() < 0.08D) {
            trigger(player, target, "Stormbow Charge", ParticleTypes.ELECTRIC_SPARK, 18, SoundEvents.TRIDENT_THUNDER, 0);
            reactionElement(player, target, "lightning", event.getAmount(), 160, 1.0F, "Stormbow Charge");
            fakeFloorCircle(player, target.position(), 2.5D, 160, List.of(Blocks.YELLOW_CONCRETE.defaultBlockState(), Blocks.GLOWSTONE.defaultBlockState(), Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState()), 0.62D);
            player.serverLevel().sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, target.getX(), target.getY() + 0.16D, target.getZ(), 18, 0.7D, 0.08D, 0.7D, 0.035D);
            callLightning(player, target);
            bonus += 0.75;
        }
        if (has(player, "archer_needle_rain_passive") && projectile && criticalArrow && player.getRandom().nextDouble() < 0.35D) {
            trigger(player, target, "Needle Rain", ParticleTypes.CRIT, 20, SoundEvents.CROSSBOW_QUICK_CHARGE_3, 0);
            bonus += 0.60;
        }
        if (has(player, "archer_longshot_discipline_passive") && projectile && far) {
            double distanceBonus = Math.min(1.25D, Math.max(0.0D, (player.distanceTo(target) - 16.0D) * 0.04D));
            if (distanceBonus > 0.0D) {
                trigger(player, target, "Longshot +" + Math.round(distanceBonus * 100.0D) + "%", ParticleTypes.ENCHANT, veryFar ? 18 : 10, SoundEvents.ARROW_HIT_PLAYER, veryFar ? 25 : 45);
                if (has(player, "archer_constellation_hunt_passive") && isConstellationLinkedTarget(player, target)) {
                    float echoDamage = (float) Math.max(1.0D, event.getAmount() * distanceBonus * 1.5D);
                    trigger(player, target, "Constellation Longshot x1.5", ParticleTypes.END_ROD, 36, SoundEvents.AMETHYST_BLOCK_RESONATE, 25);
                    propagateConstellationBonus(player, target, echoDamage);
                }
                bonus += distanceBonus;
            }
        }
        if (has(player, "archer_throwers_flourish_passive") && thrownWeapon && player.getRandom().nextDouble() < 0.25D) {
            trigger(player, target, "Thrower's Flourish", ParticleTypes.CRIT, 12, SoundEvents.TRIDENT_THROW, 40);
            duplicateThrownWeapon(player, target, sig);
            bonus += 1.00;
        }
        if (has(player, "archer_clean_kill_passive") && projectile && executeTarget && player.getRandom().nextDouble() < 0.10D) {
            trigger(player, target, "Clean Kill Execute", ParticleTypes.CRIT, 24, SoundEvents.PLAYER_ATTACK_CRIT, 0);
            event.setAmount(Math.max(event.getAmount(), target.getHealth() + target.getAbsorptionAmount() + 100.0f));
        }
        if (has(player, "archer_predator_calm_passive") && projectile && criticalArrow && !player.isSprinting() && player.getDeltaMovement().horizontalDistanceSqr() < 0.006) {
            trigger(player, target, "Predator Calm +50% Crit", ParticleTypes.ENCHANT, 10, SoundEvents.AMETHYST_BLOCK_CHIME, 25);
            bonus += 0.50;
        }

        if (has(player, "rogue_venom_edge_passive") && (melee || thrown)) {
            trigger(player, target, "Venom Edge", ParticleTypes.SPORE_BLOSSOM_AIR, 22, SoundEvents.SPIDER_HURT, 18);
            reactionElement(player, target, "nature", event.getAmount(), 180, 0.85F, "Venom Edge");
            target.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 0, true, false));
            bonus += 0.25;
        }
        if (has(player, "rogue_true_assassin_passive")) {
            bonus -= 0.65D;
            if ((melee || thrown) && player.getRandom().nextDouble() < 0.10D) {
                boolean blackVenom = has(player, "rogue_venom_edge_passive");
                applyStackingBleed(player, target, blackVenom ? "Black Venom" : "True Assassin Bleed", blackVenom);
                reactionElement(player, target, blackVenom ? "nature" : "blood", event.getAmount(), 180, blackVenom ? 0.9F : 0.75F, blackVenom ? "Black Venom" : "True Assassin Bleed");
                if (blackVenom) {
                    target.addEffect(new MobEffectInstance(MobEffects.POISON, 180, 1, true, false));
                }
            }
        }
        double tierBleedChance = SkillTreeServer.stats(player).getOrDefault("bleed_chance", 0.0D);
        if (tierBleedChance > 0.0D && (melee || thrown) && player.getRandom().nextDouble() < tierBleedChance) {
            applyStackingBleed(player, target, "Tier Bleed", has(player, "rogue_venom_edge_passive") && has(player, "rogue_true_assassin_passive"));
        }
        if (has(player, "rogue_pirates_graveyard_passive") && melee && player.isShiftKeyDown() && isMeleeCritical(player) && cooldown(player, "CST_cd_pirates_graveyard", 4800)) {
            trigger(player, target, "Pirate's Graveyard", ParticleTypes.SOUL, 92, SoundEvents.WITHER_SPAWN, 0);
            reactionElement(player, target, "abyssal", event.getAmount(), 220, 1.0F, "Pirate's Graveyard");
            startPirateGraveyard(player, target);
            bonus += 0.30D;
        }
        if (has(player, "rogue_mirror_self_passive") && melee && player.isShiftKeyDown() && isPveEnemy(target) && cooldown(player, "CST_cd_mirror_self", 1500)) {
            if (MirrorSelfEntity.spawnFor(player, target, 600, 1.0F) != null) {
                trigger(player, target, "Mirror Self", ParticleTypes.REVERSE_PORTAL, 64, SoundEvents.ILLUSIONER_MIRROR_MOVE, 0);
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0, true, false));
            }
        }
        if (has(player, "rogue_executor_passive") && melee && assassinTarget && player.isShiftKeyDown() && cooldown(player, "CST_cd_executor", 600)) {
            trigger(player, target, "Executor +950%", ParticleTypes.SWEEP_ATTACK, 38, SoundEvents.PLAYER_ATTACK_CRIT, 0);
            slashParticles(player, target, ParticleTypes.SWEEP_ATTACK, 42);
            markExecutorPending(player, target);
            bonus += 9.50D;
        }
        if (has(player, "rogue_kill_all_at_once_passive") && melee && assassinTarget && !ACTIVE_KILL_ALL.containsKey(player.getUUID()) && cooldown(player, "CST_cd_kill_all_at_once", 900)) {
            trigger(player, target, "Kill All At Once", ParticleTypes.SWEEP_ATTACK, 44, SoundEvents.PLAYER_ATTACK_SWEEP, 0);
            startKillAllAtOnce(player, target, TreeSkillDamage.scaled(event.getAmount(), TreeSkillDamage.BLINK, 1), 33, false);
        }
        if (has(player, "rogue_dazzling_cut_passive") && melee && player.isShiftKeyDown() && cooldown(player, "CST_cd_dazzling_cut", 900)) {
            dazzlingCut(player);
            if (has(player, "rogue_final_whisper_passive") && finalWhisperTarget) {
                trigger(player, target, "Dazzling Whisper", ParticleTypes.SOUL, 44, SoundEvents.PLAYER_ATTACK_CRIT, 0);
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 160, 255, true, false));
                bonus += 12.00D;
            } else {
                bonus += 7.00D;
            }
        }
        if (has(player, "rogue_thorned_rose_passive") && melee && !ACTIVE_THORNED_ROSES.containsKey(player.getUUID())) {
            if (cooldownReady(player, "CST_cd_thorned_rose")) {
                int thornHits = player.getPersistentData().getInt("CSTThornedRoseHits") + 1;
                CombatAbilities.treeProgress(player, "rogue_thorned_rose_passive", thornHits, 9);
                if (thornHits >= 9 && cooldown(player, "CST_cd_thorned_rose", 500)) {
                    player.getPersistentData().putInt("CSTThornedRoseHits", 0);
                    trigger(player, target, "Thorned Rose", ParticleTypes.SWEEP_ATTACK, 72, SoundEvents.PLAYER_ATTACK_SWEEP, 0);
                    startThornedRose(player, Math.max(event.getAmount(), (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE)) * 3.0F);
                    bonus += 0.25D;
                } else {
                    player.getPersistentData().putInt("CSTThornedRoseHits", thornHits);
                }
            } else {
                player.getPersistentData().putInt("CSTThornedRoseHits", 0);
            }
        }
        if (has(player, "rogue_ninjutsu_passive") && melee && !player.isShiftKeyDown() && isMeleeCritical(player) && cooldown(player, "CST_cd_ninjutsu", 900)) {
            trigger(player, target, "Ninjutsu: Shadow Squadron", ParticleTypes.LARGE_SMOKE, 96, SoundEvents.ILLUSIONER_MIRROR_MOVE, 0);
            startNinjutsu(player, target);
            bonus += 0.35D;
        }
        if (has(player, "rogue_thunder_bite_passive") && melee && target.getHealth() <= target.getMaxHealth() * 0.50F && pulse(player, "CSTThunderBiteHits", 5) && cooldown(player, "CST_cd_thunder_bite", 600)) {
            trigger(player, target, "Thunder Bite +500%", ParticleTypes.ELECTRIC_SPARK, 58, SoundEvents.TRIDENT_THUNDER, 0);
            reactionElement(player, target, "lightning", event.getAmount(), 180, 1.2F, "Thunder Bite");
            thunderBite(player, target);
            bonus += 5.00D;
        }
        if (has(player, "rogue_backstab_ambush_passive") && melee && isBehind(player, target)) {
            trigger(player, target, "Backstab Ambush x3", ParticleTypes.REVERSE_PORTAL, 24, SoundEvents.PLAYER_ATTACK_CRIT, 0);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 2, true, false));
            bonus += 2.00;
        }
        if (has(player, "rogue_nightblade_rhythm_passive") && melee && pulse(player, "CSTNightblade", 5)) {
            int deathStacks = addNightbladeDeathStack(player, target);
            trigger(player, target, "Nightblade Death Stack " + deathStacks, ParticleTypes.SOUL, 26, SoundEvents.WARDEN_HEARTBEAT, 0);
            target.addEffect(new MobEffectInstance(MobEffects.WITHER, 120, 0, true, false));
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 45, 255, true, false));
            bonus += 0.35;
            if (deathStacks >= 10) {
                trigger(player, target, "Nightblade Execution", ParticleTypes.SOUL_FIRE_FLAME, 38, SoundEvents.WITHER_DEATH, 0);
                event.setAmount(Math.max(event.getAmount(), target.getHealth() + target.getAbsorptionAmount() + 100.0f));
            }
        }
        if (has(player, "rogue_silent_needle_passive") && thrown) {
            trigger(player, target, "Silent Needle Toxic x3", ParticleTypes.WITCH, 24, SoundEvents.TRIDENT_HIT, 0);
            target.addEffect(new MobEffectInstance(MobEffects.POISON, 160, 2, true, false));
            bonus += 0.75;
        }
        if (has(player, "rogue_glass_cannon_passive")) {
            trigger(player, target, "Glass Cannon +200%", ParticleTypes.CRIT, 16, SoundEvents.PLAYER_ATTACK_CRIT, 55);
            bonus += 2.00;
        }
        if (has(player, "rogue_saboteurs_mark_passive") && isSaboteurMarkTarget(target)) {
            if (markSaboteurTarget(player, target)) {
                trigger(player, target, "Saboteur's Mark", ParticleTypes.SMOKE, 28, SoundEvents.ANVIL_LAND, 0);
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 260, 0, true, false));
            }
            if (isSaboteurMarked(player, target)) {
                bonus += siege ? 0.75 : 6.00;
            }
        }
        if (has(player, "rogue_moonlit_crit_passive") && melee && (isNight(player.serverLevel()) || isDark(player))) {
            double moonBonus = moonlitCritBonus(player);
            boolean forcedCrit = isMeleeCritical(player) || player.getRandom().nextDouble() < 0.50D;
            if (forcedCrit) {
                trigger(player, target, "Moonlit Crit +" + Math.round(moonBonus * 100.0D) + "%", ParticleTypes.ENCHANT, 20, SoundEvents.AMETHYST_BLOCK_CHIME, 25);
                bonus += moonBonus;
            }
        }
        if (has(player, "rogue_poison_bloom_passive") && poison && pulse(player, "CSTPoisonBloom", 4)) {
            trigger(player, target, "Poison Bloom", ParticleTypes.SPORE_BLOSSOM_AIR, 18, SoundEvents.SNIFFER_DROP_SEED, 20);
            reactionElement(player, target, "nature", event.getAmount(), 180, 0.9F, "Poison Bloom");
            target.addEffect(new MobEffectInstance(MobEffects.POISON, 100, 1, true, false));
            bonus += 0.35;
        }
        if (has(player, "rogue_final_whisper_passive") && finalWhisperTarget && cooldown(player, "CST_cd_final_whisper", 1200)) {
            trigger(player, target, "Final Whisper Slash +800%", ParticleTypes.SOUL, 34, SoundEvents.PLAYER_ATTACK_CRIT, 0);
            dashSlash(player, target);
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 255, true, false));
            target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 2, true, false));
            bonus += 8.00;
        }
        if (has(player, "rogue_pirate_armada_passive") && melee && holdingNamedItem(player, "lfpirates:poison_bone_cutlass", "Pirate Commander Cutlass") && pulse(player, "CSTPirateArmadaHits", 5) && cooldown(player, "CST_cd_pirate_armada", 1200)) {
            trigger(player, target, "Secret Technique: Pirate Armada", ParticleTypes.EXPLOSION, 64, SoundEvents.GENERIC_EXPLODE, 0);
            reactionElement(player, target, "abyssal", event.getAmount(), 180, 1.1F, "Pirate Armada");
            startPirateArmada(player, target, Math.max(1.0f, event.getAmount() * 0.50f));
            bonus += 0.35D;
        }

        return bonus;
    }

    private static boolean isArcher(ServerPlayer player) {
        return "archer".equals(SkillTreeServer.path(player));
    }

    private static boolean isCriticalArrow(Entity direct) {
        return direct instanceof AbstractArrow arrow && arrow.isCritArrow();
    }

    private static double critChance(ServerPlayer player) {
        double eventCardBonus = player.getPersistentData().getInt("SEC_EventCritChancePercent") / 100.0D;
        return Math.min(0.95D, Math.max(0.05D,
                0.05D + SkillTreeServer.stats(player).getOrDefault("crit_chance", 0.0D) + eventCardBonus));
    }

    private static double critDamageBonus(ServerPlayer player) {
        double eventCardBonus = player.getPersistentData().getInt("SEC_EventCritDamagePercent") / 100.0D;
        return Math.max(0.0D, SkillTreeServer.stats(player).getOrDefault("crit_damage", 0.0D)
                + eventCardBonus + CombatAbilities.bloodCriticalBonus(player));
    }

    private static boolean isArmored(LivingEntity target) {
        return target.getArmorValue() > 0 || target.getAttributeValue(Attributes.ARMOR) > 0.0D;
    }

    private static boolean isThrownWeapon(String sig, Entity direct) {
        return direct instanceof ThrowableProjectile
                || sig.contains("trident")
                || sig.contains("throw")
                || sig.contains("javelin")
                || sig.contains("spear")
                || sig.contains("knife")
                || sig.contains("dagger");
    }

    private static void stackWindstring(ServerPlayer player) {
        CompoundTag tag = player.getPersistentData();
        boolean started = CombatAbilities.treeTriggered(player, "archer_windstring_passive", 160, 240);
        int stacks = Math.min(250, tag.getInt("CSTWindstringStacks") + 1);
        tag.putInt("CSTWindstringStacks", stacks);
        if (started) tag.putInt("CSTWindstringExpire", player.tickCount + 160);
        applyWindstring(player, stacks);
        selfTrigger(player, "Windstring +" + (stacks * 2) + "%", ParticleTypes.CLOUD, 8, SoundEvents.ARROW_SHOOT, 8);
    }


    private static void tickWindstring(ServerPlayer player) {
        CompoundTag tag = player.getPersistentData();
        if (tag.getInt("CSTWindstringStacks") <= 0) {
            return;
        }
        if (tag.getInt("CSTWindstringExpire") > player.tickCount && has(player, "archer_windstring_passive")) {
            return;
        }
        tag.putInt("CSTWindstringStacks", 0);
        tag.remove("CSTWindstringExpire");
        applyWindstring(player, 0);
    }

    private static void applyWindstring(ServerPlayer player, int stacks) {
        double amount = Math.min(5.0D, Math.max(0, stacks) * 0.02D);
        apply(player, Attributes.MOVEMENT_SPEED, WINDSTRING_SPEED_ID, "Class Skill Tree Windstring", amount, AttributeModifier.Operation.MULTIPLY_TOTAL);
    }

    private static void applyLifeSteal(ServerPlayer player, LivingEntity target, float damage, double lifeSteal) {
        if (lifeSteal <= 0.0D || damage <= 0.0F || target == player || player.getHealth() >= player.getMaxHealth()) {
            return;
        }
        float heal = (float) Math.min(player.getMaxHealth() - player.getHealth(), damage * lifeSteal);
        if (heal <= 0.01F) {
            return;
        }
        player.heal(heal);
        ServerLevel level = player.serverLevel();
        level.sendParticles(ParticleTypes.HEART, player.getX(), player.getY() + player.getBbHeight() * 0.75D, player.getZ(), 2, 0.25D, 0.35D, 0.25D, 0.02D);
        selfTrigger(player, "Lifesteal +" + String.format(Locale.ROOT, "%.1f", heal), ParticleTypes.HEART, 4, SoundEvents.GENERIC_DRINK, 20);
    }

    private static void rainArrowVolley(ServerPlayer player, LivingEntity target) {
        if (!(target.getCommandSenderWorld() instanceof ServerLevel level)) {
            return;
        }
        for (int wave = 0; wave < 8; wave++) {
            double y = target.getY() + target.getBbHeight() + 7.0D + wave * 1.15D;
            for (int x = -2; x <= 1; x++) {
                for (int z = -2; z <= 1; z++) {
                    Arrow arrow = new Arrow(level, player);
                    arrow.setPos(target.getX() + (x + 0.5D) * 0.95D, y, target.getZ() + (z + 0.5D) * 0.95D);
                    arrow.shoot(0.0D, -1.0D, 0.0D, 1.65F + wave * 0.08F, 0.0F);
                    arrow.setCritArrow(true);
                    arrow.setBaseDamage(4.5D);
                    arrow.addTag("CSTVolleyArrow");
                    level.addFreshEntity(arrow);
                }
            }
        }
    }

    private static void ricochetShot(ServerPlayer player, LivingEntity first, float damage, int maxBounces) {
        LivingEntity current = first;
        Set<UUID> hit = new HashSet<>();
        hit.add(first.getUUID());
        for (int i = 0; i < maxBounces && player.getRandom().nextDouble() < 0.75D; i++) {
            LivingEntity next = nearestEnemy(current, player, 6.0D, hit);
            if (next == null) {
                return;
            }
            hit.add(next.getUUID());
            slashLine(player.serverLevel(), current.position().add(0.0D, current.getBbHeight() * 0.6D, 0.0D), next.position().add(0.0D, next.getBbHeight() * 0.6D, 0.0D), ParticleTypes.CRIT);
            next.hurt(player.damageSources().playerAttack(player), damage);
            next.addEffect(new MobEffectInstance(MobEffects.GLOWING, 50, 0, true, false));
            player.serverLevel().playSound(null, next.blockPosition(), SoundEvents.CROSSBOW_HIT, SoundSource.PLAYERS, 1.0F, 1.35F);
            current = next;
            damage *= 0.60f;
        }
    }

    private static void magicArrowAoe(ServerPlayer player, LivingEntity center, float damage) {
        ServerLevel level = player.serverLevel();
        AABB area = center.getBoundingBox().inflate(2.0D);
        Vec3 fallback = new Vec3(player.getLookAngle().x, 0.0D, player.getLookAngle().z);
        if (fallback.lengthSqr() < 0.001D) {
            fallback = Vec3.directionFromRotation(0.0F, player.getYRot());
        }
        fallback = fallback.normalize();
        int hits = 0;
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, candidate -> candidate != player && candidate != center && candidate.isAlive() && isPveEnemy(candidate))) {
            Vec3 push = entity.position().subtract(center.position());
            if (push.horizontalDistanceSqr() < 0.01D) {
                push = fallback;
            } else {
                push = new Vec3(push.x, 0.0D, push.z).normalize();
            }
            entity.hurt(player.damageSources().magic(), damage);
            entity.push(push.x * 1.55D, 0.35D, push.z * 1.55D);
            entity.hurtMarked = true;
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 35, 0, true, false));
            level.sendParticles(ParticleTypes.END_ROD, entity.getX(), entity.getY() + entity.getBbHeight() * 0.55D, entity.getZ(), 18, 0.35D, 0.32D, 0.35D, 0.08D);
            hits++;
        }
        level.sendParticles(ParticleTypes.ENCHANT, center.getX(), center.getY() + center.getBbHeight() * 0.55D, center.getZ(), 34, 1.35D, 0.5D, 1.35D, 0.08D);
        if (hits > 0) {
            level.playSound(null, center.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.1F, 1.35F);
            selfTrigger(player, "Magic Archer Burst x" + hits, ParticleTypes.END_ROD, 18, SoundEvents.AMETHYST_BLOCK_CHIME, 12);
        }
    }

    private static void railShotVisual(ServerPlayer player, LivingEntity target) {
        ServerLevel level = player.serverLevel();
        Vec3 from = player.position().add(0.0D, player.getEyeHeight(), 0.0D);
        Vec3 to = target.position().add(0.0D, target.getBbHeight() * 0.62D, 0.0D);
        slashLine(level, from, to, ParticleTypes.SONIC_BOOM);
        slashLine(level, from, to, ParticleTypes.END_ROD);
        level.sendParticles(ParticleTypes.FLASH, target.getX(), target.getY() + target.getBbHeight() * 0.6D, target.getZ(), 2, 0.08D, 0.08D, 0.08D, 0.0D);
        level.playSound(null, target.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.35F, 1.45F);
        level.playSound(null, player.blockPosition(), SoundEvents.CROSSBOW_HIT, SoundSource.PLAYERS, 1.0F, 0.75F);
    }

    private static void scatterFinish(ServerPlayer player, LivingEntity killed) {
        if (!(killed.getCommandSenderWorld() instanceof ServerLevel level)) {
            return;
        }
        if (!CombatAbilities.treeTriggered(player, "archer_scatter_finish_passive", 20, 240)) return;
        for (int i = 0; i < 8; i++) {
            double angle = Math.PI * 2.0D * i / 8.0D;
            Arrow arrow = new Arrow(level, player);
            arrow.setPos(killed.getX(), killed.getY() + killed.getBbHeight() * 0.65D, killed.getZ());
            arrow.shoot(Math.cos(angle), 0.12D, Math.sin(angle), 1.4F, 4.0F);
            arrow.setBaseDamage(1.75D);
            arrow.addTag("CSTScatterArrow");
            level.addFreshEntity(arrow);
        }
        if (has(player, "archer_arrow_domain_passive") && ACTIVE_ARROW_DOMAINS.containsKey(player.getUUID())) {
            for (int i = 0; i < 8; i++) {
                double angle = Math.PI * 2.0D * (i + 0.5D) / 8.0D;
                Arrow arrow = new Arrow(level, player);
                arrow.setPos(killed.getX(), killed.getY() + killed.getBbHeight() * 0.65D, killed.getZ());
                arrow.shoot(Math.cos(angle), 0.2D, Math.sin(angle), 1.65F, 3.0F);
                arrow.setBaseDamage(1.35D);
                arrow.addTag("CSTScatterArrow");
                level.addFreshEntity(arrow);
            }
            trigger(player, killed, "Arrow Domain Scatter", ParticleTypes.END_ROD, 54, SoundEvents.BEACON_POWER_SELECT, 0);
        }
        trigger(player, killed, "Scatter Finish", ParticleTypes.CRIT, 38, SoundEvents.CROSSBOW_SHOOT, 0);
    }

    private static void markConstellationHunt(ServerPlayer player, LivingEntity target) {
        ActiveConstellation constellation = ACTIVE_CONSTELLATIONS.get(player.getUUID());
        if (constellation == null) {
            if (!cooldownReady(player, "CST_cd_constellation_hunt")) {
                return;
            }
            constellation = new ActiveConstellation(new ArrayList<>(), player.tickCount + 200, false);
            ACTIVE_CONSTELLATIONS.put(player.getUUID(), constellation);
            selfTrigger(player, "Constellation Hunt: Find 3", ParticleTypes.END_ROD, 24, SoundEvents.AMETHYST_BLOCK_CHIME, 0);
        }
        if (constellation.linked || player.tickCount > constellation.expireTick || constellation.targets.contains(target.getUUID())) {
            return;
        }
        constellation.targets.add(target.getUUID());
        CombatAbilities.treeProgress(player, "archer_constellation_hunt_passive", constellation.targets.size(), 3);
        target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 220, 0, true, false));
        trigger(player, target, "Constellation Mark " + constellation.targets.size() + "/3", ParticleTypes.END_ROD, 24, SoundEvents.AMETHYST_BLOCK_CHIME, 0);
        if (constellation.targets.size() >= 3 && cooldown(player, "CST_cd_constellation_hunt", 300)) {
            constellation.linked = true;
            constellation.expireTick = player.tickCount + 1200;
            selfTrigger(player, "Constellation Hunt Linked", ParticleTypes.END_ROD, 56, SoundEvents.BEACON_ACTIVATE, 0);
        }
    }

    private static void tickConstellationHunt(ServerPlayer player) {
        ActiveConstellation constellation = ACTIVE_CONSTELLATIONS.get(player.getUUID());
        if (constellation == null) {
            return;
        }
        if (!has(player, "archer_constellation_hunt_passive")) {
            ACTIVE_CONSTELLATIONS.remove(player.getUUID());
            return;
        }
        if (!constellation.linked && player.tickCount > constellation.expireTick) {
            for (LivingEntity entity : constellationEntities(player, constellation)) {
                entity.removeEffect(MobEffects.GLOWING);
            }
            ACTIVE_CONSTELLATIONS.remove(player.getUUID());
            selfTrigger(player, "Constellation Hunt Lost", ParticleTypes.SMOKE, 14, SoundEvents.NOTE_BLOCK_BASS.value(), 0);
            return;
        }
        List<LivingEntity> alive = constellationEntities(player, constellation);
        if (constellation.linked && (alive.size() <= 1 || player.tickCount >= constellation.expireTick)) {
            ACTIVE_CONSTELLATIONS.remove(player.getUUID());
            CombatAbilities.treeEnded(player, "archer_constellation_hunt_passive");
            selfTrigger(player, "Constellation Hunt Ended", ParticleTypes.END_ROD, 18, SoundEvents.AMETHYST_BLOCK_CHIME, 0);
            return;
        }
        for (LivingEntity entity : alive) {
            entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, 40, 0, true, false));
            player.serverLevel().sendParticles(ParticleTypes.END_ROD, entity.getX(), entity.getY() + entity.getBbHeight() + 0.25D, entity.getZ(), 5, 0.18D, 0.12D, 0.18D, 0.02D);
        }
        if (constellation.linked) {
            for (int i = 0; i < alive.size(); i++) {
                LivingEntity a = alive.get(i);
                LivingEntity b = alive.get((i + 1) % alive.size());
                slashLine(player.serverLevel(), a.position().add(0.0D, a.getBbHeight() * 0.72D, 0.0D), b.position().add(0.0D, b.getBbHeight() * 0.72D, 0.0D), ParticleTypes.END_ROD);
                if (player.tickCount % 4 == 0) {
                    slashLine(player.serverLevel(), a.position().add(0.0D, a.getBbHeight() * 0.55D, 0.0D), b.position().add(0.0D, b.getBbHeight() * 0.55D, 0.0D), ParticleTypes.ENCHANT);
                }
            }
        }
    }

    private static boolean isConstellationLinkedTarget(ServerPlayer player, LivingEntity target) {
        ActiveConstellation constellation = ACTIVE_CONSTELLATIONS.get(player.getUUID());
        return constellation != null && constellation.linked && constellation.targets.contains(target.getUUID());
    }

    private static void propagateConstellationBonus(ServerPlayer player, LivingEntity source, float damage) {
        ActiveConstellation constellation = ACTIVE_CONSTELLATIONS.get(player.getUUID());
        if (constellation == null || !constellation.linked || !constellation.targets.contains(source.getUUID())) {
            return;
        }
        ServerLevel level = player.serverLevel();
        for (UUID id : constellation.targets) {
            if (id.equals(source.getUUID())) {
                continue;
            }
            Entity raw = level.getEntity(id);
            if (raw instanceof LivingEntity other && other.isAlive()) {
                CONSTELLATION_PROPAGATING.add(other.getUUID());
                other.hurt(player.damageSources().magic(), damage);
                CONSTELLATION_PROPAGATING.remove(other.getUUID());
                slashLine(level, source.position().add(0.0D, source.getBbHeight() * 0.7D, 0.0D), other.position().add(0.0D, other.getBbHeight() * 0.7D, 0.0D), ParticleTypes.END_ROD);
                level.sendParticles(ParticleTypes.SONIC_BOOM, other.getX(), other.getY() + other.getBbHeight() * 0.55D, other.getZ(), 2, 0.12D, 0.12D, 0.12D, 0.0D);
            }
        }
        level.playSound(null, source.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.1F, 1.6F);
    }

    private static List<LivingEntity> constellationEntities(ServerPlayer player, ActiveConstellation constellation) {
        List<LivingEntity> alive = new ArrayList<>();
        for (UUID id : new ArrayList<>(constellation.targets)) {
            Entity raw = player.serverLevel().getEntity(id);
            if (raw instanceof LivingEntity living && living.isAlive()) {
                alive.add(living);
            }
        }
        return alive;
    }

    private static void propagateConstellationDamage(LivingEntity hurtTarget, float damage) {
        if (damage <= 0.0F || hurtTarget.getCommandSenderWorld().isClientSide) {
            return;
        }
        for (Map.Entry<UUID, ActiveConstellation> entry : ACTIVE_CONSTELLATIONS.entrySet()) {
            ActiveConstellation constellation = entry.getValue();
            if (!constellation.linked || !constellation.targets.contains(hurtTarget.getUUID())) {
                continue;
            }
            if (!(hurtTarget.getCommandSenderWorld() instanceof ServerLevel level) || !(level.getPlayerByUUID(entry.getKey()) instanceof ServerPlayer owner)) {
                continue;
            }
            for (UUID id : constellation.targets) {
                if (id.equals(hurtTarget.getUUID())) {
                    continue;
                }
                Entity raw = level.getEntity(id);
                if (raw instanceof LivingEntity other && other.isAlive()) {
                    CONSTELLATION_PROPAGATING.add(other.getUUID());
                    other.hurt(owner.damageSources().magic(), damage);
                    CONSTELLATION_PROPAGATING.remove(other.getUUID());
                    level.sendParticles(ParticleTypes.END_ROD, other.getX(), other.getY() + other.getBbHeight() * 0.65D, other.getZ(), 18, 0.25D, 0.35D, 0.25D, 0.08D);
                }
            }
            level.playSound(null, hurtTarget.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 0.85F, 1.45F);
        }
    }

    private static void startArrowDomain(ServerPlayer player, LivingEntity killed) {
        ACTIVE_ARROW_DOMAINS.put(player.getUUID(), new ActiveArrowDomain(killed.position().add(0.0D, 1.35D, 0.0D), player.tickCount + 300));
        fakeFloorCircle(player, killed.position(), 3.4D, 160, List.of(Blocks.AMETHYST_BLOCK.defaultBlockState(), Blocks.LAPIS_BLOCK.defaultBlockState(), Blocks.SMOOTH_STONE.defaultBlockState(), Blocks.CALCITE.defaultBlockState(), Blocks.GLOWSTONE.defaultBlockState()), 0.54D);
        fakeFloorRing(player, killed.position(), 3.0D, 0.55D, 160, List.of(Blocks.AMETHYST_BLOCK.defaultBlockState(), Blocks.LAPIS_BLOCK.defaultBlockState(), Blocks.GLOWSTONE.defaultBlockState()), 0.82D);
        trigger(player, killed, "Arrow Domain", ParticleTypes.ENCHANT, 48, SoundEvents.BEACON_ACTIVATE, 0);
    }

    private static void startRoyalFormation(ServerPlayer player, LivingEntity target, float arrowDamage) {
        ActiveRoyalFormation old = ACTIVE_ROYAL_FORMATIONS.remove(player.getUUID());
        if (old != null) {
            discardRoyalFormation(player.serverLevel(), old, true);
        }
        ServerLevel level = player.serverLevel();
        Vec3 look = new Vec3(player.getLookAngle().x, 0.0D, player.getLookAngle().z);
        if (look.lengthSqr() < 0.001D) {
            look = Vec3.directionFromRotation(0.0F, player.getYRot());
        }
        look = look.normalize();
        Vec3 right = new Vec3(-look.z, 0.0D, look.x).normalize();
        Vec3 origin = player.position().subtract(look.scale(3.8D));
        ActiveRoyalFormation formation = new ActiveRoyalFormation(target.getUUID(), Math.max(1.0F, arrowDamage),
                player.tickCount + CombatTreeRules.activeTicks("archer_royal_formation_passive"), player.tickCount + 20);
        ACTIVE_ROYAL_FORMATIONS.put(player.getUUID(), formation);
        fakeFloorCircle(player, origin, 5.8D, 300, List.of(Blocks.STONE_BRICKS.defaultBlockState(), Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), Blocks.MOSSY_STONE_BRICKS.defaultBlockState(), Blocks.GRAVEL.defaultBlockState(), Blocks.SMOOTH_STONE.defaultBlockState()), 0.54D);
        fakeFloorRing(player, origin, 5.4D, 0.55D, 300, List.of(Blocks.STONE_BRICKS.defaultBlockState(), Blocks.GOLD_BLOCK.defaultBlockState(), Blocks.SMOOTH_STONE.defaultBlockState()), 0.72D);
        for (int row = 0; row < 2; row++) {
            for (int col = 0; col < 6; col++) {
                double side = (col - 2.5D) * 1.55D;
                double back = row * 1.45D;
                Vec3 pos = origin.add(right.scale(side)).subtract(look.scale(back));
                ArmorStand stand = EntityType.ARMOR_STAND.create(level);
                if (stand == null) {
                    continue;
                }
                stand.moveTo(pos.x, pos.y, pos.z, player.getYRot(), 0.0F);
                stand.setCustomName(Component.literal("Royal Archer").withStyle(ChatFormatting.GOLD));
                stand.setCustomNameVisible(false);
                stand.setNoGravity(true);
                stand.setInvulnerable(true);
                stand.setSilent(true);
                stand.setShowArms(true);
                stand.setNoBasePlate(true);
                stand.getPersistentData().putBoolean("CSTRoyalArcher", true);
                stand.getPersistentData().putUUID("CSTRoyalOwner", player.getUUID());
                stand.getPersistentData().putInt("CSTRoyalExpire", formation.endTick);
                stand.setItemSlot(EquipmentSlot.HEAD, playerHead(player));
                stand.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.GOLDEN_CHESTPLATE));
                stand.setItemSlot(EquipmentSlot.LEGS, new ItemStack(Items.IRON_LEGGINGS));
                stand.setItemSlot(EquipmentSlot.FEET, new ItemStack(Items.GOLDEN_BOOTS));
                stand.setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(Items.BOW));
                stand.setRightArmPose(new net.minecraft.core.Rotations(-70.0F, 0.0F, 0.0F));
                level.addFreshEntity(stand);
                formation.archers.add(stand.getUUID());
                level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.x, pos.y + 0.8D, pos.z, 18, 0.3D, 0.45D, 0.3D, 0.035D);
            }
        }
        target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 320, 0, true, false));
        level.playSound(null, player.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.35F, 0.75F);
        level.playSound(null, target.blockPosition(), SoundEvents.RAID_HORN.value(), SoundSource.PLAYERS, 1.25F, 1.15F);
        selfTrigger(player, "Royal Formation Army", ParticleTypes.ENCHANT, 72, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 0);
    }

    private static void tickRoyalFormation(ServerPlayer player) {
        ActiveRoyalFormation formation = ACTIVE_ROYAL_FORMATIONS.get(player.getUUID());
        if (formation == null) {
            return;
        }
        ServerLevel level = player.serverLevel();
        Entity raw = level.getEntity(formation.target);
        LivingEntity target = raw instanceof LivingEntity living && living.isAlive() ? living : null;
        if (!has(player, "archer_royal_formation_passive") || player.tickCount >= formation.endTick) {
            ACTIVE_ROYAL_FORMATIONS.remove(player.getUUID());
            discardRoyalFormation(level, formation, true);
            return;
        }
        if (target == null) {
            target = findRoyalFormationTarget(player);
            if (target != null) {
                formation.target = target.getUUID();
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0, true, false));
                level.playSound(null, target.blockPosition(), SoundEvents.RAID_HORN.value(), SoundSource.PLAYERS, 1.05F, 1.35F);
                selfTrigger(player, "Royal Formation Retarget", ParticleTypes.ENCHANT, 34, SoundEvents.CROSSBOW_LOADING_END, 8);
            }
        }
        if (target != null) {
            target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 30, 0, true, false));
            drawRoyalTargetMark(level, target);
        }
        formation.archers.removeIf(id -> !(level.getEntity(id) instanceof ArmorStand stand) || !stand.isAlive());
        for (UUID id : formation.archers) {
            if (level.getEntity(id) instanceof ArmorStand stand) {
                stand.setYRot(player.getYRot());
                stand.setRightArmPose(new net.minecraft.core.Rotations(-75.0F + (player.tickCount % 20) * 1.8F, 0.0F, 0.0F));
                if (player.tickCount % 8 == 0) {
                    level.sendParticles(ParticleTypes.ENCHANT, stand.getX(), stand.getY() + 1.35D, stand.getZ(), 5, 0.18D, 0.18D, 0.18D, 0.04D);
                }
            }
        }
        if (target != null && player.tickCount >= formation.nextVolleyTick) {
            formation.nextVolleyTick = player.tickCount + 40;
            royalFormationVolley(player, formation, target);
        } else if (target == null && player.tickCount >= formation.nextVolleyTick) {
            formation.nextVolleyTick = player.tickCount + 20;
        }
    }

    private static LivingEntity findRoyalFormationTarget(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        List<LivingEntity> candidates = level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(72.0D), candidate -> candidate.isAlive() && candidate != player && isPveEnemy(candidate));
        if (candidates.isEmpty()) {
            return null;
        }
        return candidates.get(player.getRandom().nextInt(candidates.size()));
    }

    private static void royalFormationVolley(ServerPlayer player, ActiveRoyalFormation formation, LivingEntity target) {
        ServerLevel level = player.serverLevel();
        level.playSound(null, player.blockPosition(), SoundEvents.RAID_HORN.value(), SoundSource.PLAYERS, 1.1F, 1.25F);
        int index = 0;
        for (UUID id : formation.archers) {
            Entity raw = level.getEntity(id);
            if (!(raw instanceof ArmorStand stand)) {
                continue;
            }
            Vec3 sky = new Vec3(stand.getX(), stand.getY() + 5.0D, stand.getZ());
            slashLine(level, stand.position().add(0.0D, 1.45D, 0.0D), sky, ParticleTypes.END_ROD);
            double angle = Math.PI * 2.0D * index / Math.max(1, formation.archers.size());
            double radius = 1.2D + (index % 3) * 0.55D;
            Arrow arrow = new Arrow(level, player);
            arrow.setPos(target.getX() + Math.cos(angle) * radius, target.getY() + target.getBbHeight() + 8.0D + (index % 2), target.getZ() + Math.sin(angle) * radius);
            arrow.shoot(0.0D, -1.0D, 0.0D, 2.4F, 0.0F);
            arrow.setBaseDamage(Math.max(1.0D, formation.arrowDamage));
            arrow.setCritArrow(true);
            arrow.addTag("CSTRoyalFormationArrow");
            level.addFreshEntity(arrow);
            level.sendParticles(ParticleTypes.END_ROD, arrow.getX(), arrow.getY(), arrow.getZ(), 10, 0.12D, 0.35D, 0.12D, 0.02D);
            index++;
        }
        target.hurt(player.damageSources().magic(), Math.max(1.0F, formation.arrowDamage * 3.0F));
        level.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY() + target.getBbHeight() * 0.55D, target.getZ(), 42, 0.65D, 0.65D, 0.65D, 0.12D);
    }

    private static void drawRoyalTargetMark(ServerLevel level, LivingEntity target) {
        double y = target.getY() + target.getBbHeight() + 0.5D;
        for (int i = 0; i < 18; i++) {
            double angle = target.tickCount * 0.12D + Math.PI * 2.0D * i / 18.0D;
            level.sendParticles(ParticleTypes.ENCHANT, target.getX() + Math.cos(angle) * 0.85D, y, target.getZ() + Math.sin(angle) * 0.85D, 1, 0.02D, 0.02D, 0.02D, 0.0D);
        }
        if (target.tickCount % 10 == 0) {
            level.sendParticles(ParticleTypes.GLOW, target.getX(), y, target.getZ(), 12, 0.28D, 0.18D, 0.28D, 0.03D);
        }
    }

    private static void discardRoyalFormation(ServerLevel level, ActiveRoyalFormation formation, boolean particles) {
        for (UUID id : formation.archers) {
            if (level.getEntity(id) instanceof ArmorStand stand) {
                if (particles) {
                    level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, stand.getX(), stand.getY() + 0.8D, stand.getZ(), 18, 0.3D, 0.45D, 0.3D, 0.035D);
                }
                stand.discard();
            }
        }
        formation.archers.clear();
    }

    private static void tickArrowDomain(ServerPlayer player) {
        ActiveArrowDomain domain = ACTIVE_ARROW_DOMAINS.get(player.getUUID());
        if (domain == null) {
            return;
        }
        if (!has(player, "archer_arrow_domain_passive") || player.tickCount > domain.endTick) {
            ACTIVE_ARROW_DOMAINS.remove(player.getUUID());
            return;
        }
        ServerLevel level = player.serverLevel();
        Vec3 toPlayer = player.position().subtract(domain.center);
        Vec3 forward = new Vec3(toPlayer.x, 0.0D, toPlayer.z);
        if (forward.lengthSqr() < 0.001D) {
            forward = Vec3.directionFromRotation(0.0F, player.getYRot());
        }
        Vec3 right = new Vec3(-forward.z, 0.0D, forward.x).normalize();
        Vec3 up = new Vec3(0.0D, 1.0D, 0.0D);
        for (int i = 0; i < 64; i++) {
            double angle = Math.PI * 2.0D * i / 64.0D;
            Vec3 ring = domain.center.add(right.scale(Math.cos(angle) * 2.7D)).add(up.scale(Math.sin(angle) * 2.7D));
            level.sendParticles(ParticleTypes.END_ROD, ring.x, ring.y, ring.z, 1, 0.02D, 0.02D, 0.02D, 0.0D);
            if (i % 4 == 0) {
                Vec3 inner = domain.center.add(right.scale(Math.cos(angle) * 2.0D)).add(up.scale(Math.sin(angle) * 2.0D));
                level.sendParticles(ParticleTypes.ENCHANT, inner.x, inner.y, inner.z, 1, 0.02D, 0.08D, 0.02D, 0.02D);
            }
        }
        AABB area = new AABB(domain.center.x - 3.4D, domain.center.y - 3.4D, domain.center.z - 3.4D, domain.center.x + 3.4D, domain.center.y + 3.4D, domain.center.z + 3.4D);
        int processed = 0;
        for (AbstractArrow arrow : level.getEntitiesOfClass(AbstractArrow.class, area, arrow -> arrow.isAlive() && !isGeneratedArcherArrow(arrow))) {
            if (processed++ >= 8) {
                break;
            }
            arrow.addTag("CSTArrowDomainSplit");
            duplicateDomainArrow(player, arrow, 0.18D);
            duplicateDomainArrow(player, arrow, -0.18D);
            level.playSound(null, arrow.blockPosition(), SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 0.9F, 1.65F);
        }
    }

    private static void startArrowCloud(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        ActiveArrowCloud old = ACTIVE_ARROW_CLOUDS.remove(player.getUUID());
        if (old != null) {
            restoreArrowCloud(level, old);
        }
        Vec3 dir = Vec3.directionFromRotation(0.0F, player.getYRot());
        if (dir.horizontalDistanceSqr() < 0.001D) {
            dir = new Vec3(player.getLookAngle().x, 0.0D, player.getLookAngle().z);
        }
        if (dir.horizontalDistanceSqr() < 0.001D) {
            dir = new Vec3(0.0D, 0.0D, 1.0D);
        }
        dir = new Vec3(dir.x, 0.0D, dir.z).normalize();
        ActiveArrowCloud cloud = new ActiveArrowCloud(player.getX(), player.getY() + 10.0D, player.getZ(), dir.x, dir.z, player.tickCount, player.tickCount + 540, buildArrowCloudOffsets(player));
        ACTIVE_ARROW_CLOUDS.put(player.getUUID(), cloud);
        renderArrowCloud(player, cloud, Math.min(12, cloud.offsets.size()));
        cloud.nextRenderTick = player.tickCount + 10;
        selfTrigger(player, "Arrow Cloud", ParticleTypes.CLOUD, 48, SoundEvents.LIGHTNING_BOLT_THUNDER, 0);
        level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THUNDER, SoundSource.PLAYERS, 1.25F, 1.55F);
    }

    private static List<CloudBlockOffset> buildArrowCloudOffsets(ServerPlayer player) {
        List<BlockState> palette = List.of(
                Blocks.WHITE_WOOL.defaultBlockState(),
                Blocks.WHITE_CONCRETE.defaultBlockState(),
                Blocks.SNOW_BLOCK.defaultBlockState(),
                Blocks.POWDER_SNOW.defaultBlockState(),
                Blocks.LIGHT_GRAY_WOOL.defaultBlockState()
        );
        ArrayList<CloudBlockOffset> offsets = new ArrayList<>();
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -5; dx <= 5; dx++) {
                for (int dz = -4; dz <= 4; dz++) {
                    double shape = (dx * dx) / 25.0D + (dz * dz) / 18.0D + (dy * dy) / 2.25D;
                    double raggedEdge = 0.78D + player.getRandom().nextDouble() * 0.42D;
                    if (shape > raggedEdge || player.getRandom().nextDouble() > 0.72D) {
                        continue;
                    }
                    offsets.add(new CloudBlockOffset(dx, dy, dz, palette.get(player.getRandom().nextInt(palette.size()))));
                    if (offsets.size() >= 82) {
                        return offsets;
                    }
                }
            }
        }
        if (offsets.isEmpty()) {
            offsets.add(new CloudBlockOffset(0, 0, 0, Blocks.WHITE_WOOL.defaultBlockState()));
        }
        return offsets;
    }

    private static void tickArrowCloud(ServerPlayer player) {
        ActiveArrowCloud cloud = ACTIVE_ARROW_CLOUDS.get(player.getUUID());
        if (cloud == null) {
            return;
        }
        ServerLevel level = player.serverLevel();
        if (!has(player, "archer_arrow_cloud_passive") || !player.isAlive() || player.tickCount >= cloud.endTick) {
            ACTIVE_ARROW_CLOUDS.remove(player.getUUID());
            restoreArrowCloud(level, cloud);
            return;
        }
        int age = player.tickCount - cloud.startTick;
        Vec3 center = arrowCloudCenter(cloud, player.tickCount);
        if (player.tickCount >= cloud.nextRenderTick) {
            cloud.nextRenderTick = player.tickCount + 10;
            renderArrowCloud(player, cloud, arrowCloudVisibleBlocks(cloud, player.tickCount));
        }
        if (player.tickCount % 5 == 0) {
            level.sendParticles(ParticleTypes.CLOUD, center.x, center.y, center.z, 34, 4.4D, 1.0D, 3.6D, 0.035D);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, center.x, center.y - 0.4D, center.z, 14, 3.4D, 0.45D, 2.8D, 0.08D);
        }
        if (!cloud.stormStarted && age >= 80) {
            cloud.stormStarted = true;
            selfTrigger(player, "Arrow Cloud Storm", ParticleTypes.ELECTRIC_SPARK, 60, SoundEvents.LIGHTNING_BOLT_THUNDER, 0);
            level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.8F, 1.65F);
        }
        if (age >= 80 && age <= 480 && player.tickCount >= cloud.nextRainTick) {
            cloud.nextRainTick = player.tickCount + 10;
            arrowCloudRain(player, cloud, center);
        }
        if (player.tickCount >= cloud.nextSoundTick) {
            cloud.nextSoundTick = player.tickCount + 20;
            level.playSound(null, new BlockPos((int) Math.floor(center.x), (int) Math.floor(center.y), (int) Math.floor(center.z)), SoundEvents.PHANTOM_FLAP, SoundSource.PLAYERS, 0.65F, 0.55F);
            if (age >= 80) {
                level.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.45F, 1.75F);
            }
        }
    }

    private static Vec3 arrowCloudCenter(ActiveArrowCloud cloud, int tick) {
        int age = tick - cloud.startTick;
        double distance = age <= 80 ? 0.0D : Math.min(40.0D, (age - 80) / 10.0D);
        return new Vec3(cloud.x + cloud.dx * distance, cloud.y, cloud.z + cloud.dz * distance);
    }

    private static int arrowCloudVisibleBlocks(ActiveArrowCloud cloud, int tick) {
        int age = tick - cloud.startTick;
        int size = cloud.offsets.size();
        if (age < 80) {
            return Math.max(8, Math.min(size, (int) Math.ceil(size * (age / 80.0D))));
        }
        if (age > 480) {
            double fade = Math.max(0.0D, (cloud.endTick - tick) / 60.0D);
            return Math.max(0, Math.min(size, (int) Math.ceil(size * fade)));
        }
        return size;
    }

    private static void renderArrowCloud(ServerPlayer player, ActiveArrowCloud cloud, int visibleBlocks) {
        ServerLevel level = player.serverLevel();
        restoreArrowCloud(level, cloud);
        cloud.blocks.clear();
        if (visibleBlocks <= 0) {
            return;
        }
        Vec3 center = arrowCloudCenter(cloud, player.tickCount);
        int baseX = (int) Math.floor(center.x);
        int baseY = (int) Math.floor(center.y);
        int baseZ = (int) Math.floor(center.z);
        int limit = Math.min(visibleBlocks, cloud.offsets.size());
        for (int i = 0; i < limit; i++) {
            CloudBlockOffset offset = cloud.offsets.get(i);
            cloud.blocks.add(new FakeFloorBlock(new BlockPos(baseX + offset.dx, baseY + offset.dy, baseZ + offset.dz), offset.state));
        }
        cloud.lastX = center.x;
        cloud.lastY = center.y;
        cloud.lastZ = center.z;
        sendArrowCloudBlocks(level, cloud, false);
    }

    private static void restoreArrowCloud(ServerLevel level, ActiveArrowCloud cloud) {
        if (!cloud.blocks.isEmpty()) {
            sendArrowCloudBlocks(level, cloud, true);
        }
    }

    private static void sendArrowCloudBlocks(ServerLevel level, ActiveArrowCloud cloud, boolean restore) {
        double viewRadiusSq = 160.0D * 160.0D;
        for (ServerPlayer viewer : level.players()) {
            if (viewer.distanceToSqr(cloud.lastX, cloud.lastY, cloud.lastZ) > viewRadiusSq) {
                continue;
            }
            for (FakeFloorBlock block : cloud.blocks) {
                viewer.connection.send(new ClientboundBlockUpdatePacket(block.pos, restore ? level.getBlockState(block.pos) : block.state));
            }
        }
    }

    private static void arrowCloudRain(ServerPlayer player, ActiveArrowCloud cloud, Vec3 center) {
        ServerLevel level = player.serverLevel();
        for (int i = 0; i < 5; i++) {
            double side = (player.getRandom().nextDouble() - 0.5D) * 8.2D;
            double forward = (player.getRandom().nextDouble() - 0.5D) * 6.2D;
            Vec3 right = new Vec3(-cloud.dz, 0.0D, cloud.dx);
            double x = center.x + right.x * side + cloud.dx * forward;
            double z = center.z + right.z * side + cloud.dz * forward;
            Arrow arrow = new Arrow(level, player);
            arrow.setPos(x, center.y - 1.8D + player.getRandom().nextDouble() * 0.7D, z);
            arrow.shoot((player.getRandom().nextDouble() - 0.5D) * 0.08D, -1.0D, (player.getRandom().nextDouble() - 0.5D) * 0.08D, 2.15F, 1.8F);
            arrow.setBaseDamage(4.25D);
            arrow.setCritArrow(true);
            arrow.addTag("CSTArrowCloudArrow");
            level.addFreshEntity(arrow);
            level.sendParticles(ParticleTypes.CRIT, x, center.y - 1.0D, z, 8, 0.12D, 0.55D, 0.12D, 0.02D);
        }
        if (player.tickCount % 20 == 0) {
            Vec3 impact = center.add((player.getRandom().nextDouble() - 0.5D) * 6.0D, -10.0D, (player.getRandom().nextDouble() - 0.5D) * 6.0D);
            fakeFloorCircle(player, impact, 1.9D, 120, List.of(Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState(), Blocks.COBBLED_DEEPSLATE.defaultBlockState(), Blocks.GRAY_CONCRETE.defaultBlockState()), 0.58D);
        }
        if (player.getRandom().nextDouble() < 0.28D) {
            arrowCloudLightning(player, center);
        } else {
            level.playSound(null, player.blockPosition(), SoundEvents.ARROW_SHOOT, SoundSource.PLAYERS, 0.55F, 1.45F);
        }
    }

    private static void arrowCloudLightning(ServerPlayer player, Vec3 center) {
        ServerLevel level = player.serverLevel();
        double x = center.x + (player.getRandom().nextDouble() - 0.5D) * 8.5D;
        double z = center.z + (player.getRandom().nextDouble() - 0.5D) * 8.5D;
        BlockPos floor = findIceFieldFloor(level, (int) Math.floor(x), (int) Math.floor(player.getY()), (int) Math.floor(z));
        double y = floor == null ? player.getY() : floor.getY() + 1.0D;
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(x, y, z);
            bolt.setCause(player);
            level.addFreshEntity(bolt);
        }
        fakeFloorCircle(player, new Vec3(x, y, z), 2.4D, 140, List.of(Blocks.YELLOW_CONCRETE.defaultBlockState(), Blocks.GLOWSTONE.defaultBlockState(), Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState(), Blocks.BLACKSTONE.defaultBlockState()), 0.64D);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, x, y + 0.3D, z, 42, 1.1D, 0.3D, 1.1D, 0.16D);
        level.playSound(null, player.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 0.9F, 1.35F);
    }

    static boolean isGeneratedArcherArrow(AbstractArrow arrow) {
        return arrow.getTags().contains(RangerDuelistAbilities.FAR_PROJECTILE)
                || arrow.getTags().contains("CSTScatterArrow")
                || arrow.getTags().contains("CSTArrowDomainSplit")
                || arrow.getTags().contains("CSTVolleyArrow")
                || arrow.getTags().contains("CSTArrowCloudArrow")
                || arrow.getTags().contains("CSTPirateSoulArrow")
                || arrow.getTags().contains("CSTRoyalFormationArrow")
                || arrow.getTags().contains("CSTHeavenlyPinArrow")
                || arrow.getTags().contains("CSTFireworkArrow");
    }

    private static void duplicateDomainArrow(ServerPlayer player, AbstractArrow original, double sideOffset) {
        if (!(original.getCommandSenderWorld() instanceof ServerLevel level)) {
            return;
        }
        Arrow arrow = new Arrow(level, player);
        arrow.setPos(original.getX(), original.getY(), original.getZ());
        arrow.setOwner(original.getOwner() == null ? player : original.getOwner());
        Vec3 velocity = original.getDeltaMovement();
        Vec3 side = new Vec3(-velocity.z, 0.0D, velocity.x);
        if (side.lengthSqr() > 0.0001D) {
            velocity = velocity.add(side.normalize().scale(sideOffset));
        }
        arrow.setDeltaMovement(velocity);
        arrow.setCritArrow(original.isCritArrow());
        arrow.setBaseDamage(Math.max(1.0D, original.getBaseDamage() * 0.85D));
        arrow.addTag("CSTArrowDomainSplit");
        level.addFreshEntity(arrow);
        level.sendParticles(ParticleTypes.ENCHANT, original.getX(), original.getY(), original.getZ(), 18, 0.22D, 0.22D, 0.22D, 0.08D);
    }

    private static void startHeavenlyPin(ServerPlayer player, LivingEntity target, float damage) {
        ACTIVE_HEAVENLY_PINS.put(player.getUUID(), new ActiveHeavenlyPin(target.getUUID(), damage, player.tickCount));
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 255, true, false));
        target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0, true, false));
        List<BlockState> holyPalette = List.of(Blocks.GOLD_BLOCK.defaultBlockState(), Blocks.YELLOW_CONCRETE.defaultBlockState(), Blocks.SMOOTH_QUARTZ.defaultBlockState(), Blocks.GLOWSTONE.defaultBlockState());
        fakeFloorCircle(player, target.position(), 4.0D, 160, holyPalette, 0.62D);
        Vec3 look = new Vec3(player.getLookAngle().x, 0.0D, player.getLookAngle().z);
        if (look.lengthSqr() < 0.001D) {
            look = Vec3.directionFromRotation(0.0F, player.getYRot());
        }
        look = look.normalize();
        Vec3 right = new Vec3(-look.z, 0.0D, look.x).normalize();
        fakeFloorPath(player, target.position().subtract(look.scale(4.2D)), look, 8.4D, 0.65D, 160, holyPalette, 0.82D);
        fakeFloorPath(player, target.position().subtract(right.scale(4.2D)), right, 8.4D, 0.65D, 160, holyPalette, 0.82D);
    }

    private static void tickHeavenlyPin(ServerPlayer player) {
        ActiveHeavenlyPin pin = ACTIVE_HEAVENLY_PINS.get(player.getUUID());
        if (pin == null) {
            return;
        }
        Entity raw = player.serverLevel().getEntity(pin.target);
        if (!has(player, "archer_heavenly_pin_passive") || !(raw instanceof LivingEntity target) || !target.isAlive()) {
            ACTIVE_HEAVENLY_PINS.remove(player.getUUID());
            return;
        }
        ServerLevel level = player.serverLevel();
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 255, true, false));
        target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0, true, false));
        level.sendParticles(ParticleTypes.END_ROD, target.getX(), target.getY() + target.getBbHeight() + 3.0D, target.getZ(), 22, 0.18D, 1.4D, 0.18D, 0.02D);
        slashLine(level, target.position().add(0.0D, target.getBbHeight() + 5.0D, 0.0D), target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D), ParticleTypes.END_ROD);
        if (player.tickCount >= pin.nextStrikeTick) {
            boolean fireworksLink = has(player, "archer_fire_work_show_passive");
            pin.nextStrikeTick = player.tickCount + (fireworksLink ? 10 : 16);
            rainHeavenlyPinArrows(player, target, pin.damage);
            if (fireworksLink) {
                heavenlyFireworkLock(player, target, pin.damage);
            }
        }
    }

    private static void heavenlyFireworkLock(ServerPlayer player, LivingEntity target, float damage) {
        ServerLevel level = player.serverLevel();
        for (int i = 0; i < 6; i++) {
            double angle = Math.PI * 2.0D * i / 6.0D + player.tickCount * 0.12D;
            Vec3 from = target.position().add(Math.cos(angle) * 3.5D, target.getBbHeight() + 3.0D, Math.sin(angle) * 3.5D);
            Vec3 to = target.position().add(0.0D, target.getBbHeight() * 0.55D, 0.0D);
            slashLine(level, from, to, ParticleTypes.FIREWORK);
            level.sendParticles(ParticleTypes.FIREWORK, to.x, to.y, to.z, 8, 0.22D, 0.22D, 0.22D, 0.05D);
        }
        target.hurt(player.damageSources().magic(), Math.max(1.0F, damage * 0.35F));
        level.playSound(null, target.blockPosition(), SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.PLAYERS, 0.95F, 1.35F);
        trigger(player, target, "Heavenly Firework Pin", ParticleTypes.FIREWORK, 34, SoundEvents.FIREWORK_ROCKET_TWINKLE, 35);
    }

    private static void rainHeavenlyPinArrows(ServerPlayer player, LivingEntity target, float damage) {
        ServerLevel level = player.serverLevel();
        AABB area = target.getBoundingBox().inflate(4.0D);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity != player && entity.isAlive() && !isDefenderRecruit(entity))) {
            Arrow arrow = new Arrow(level, player);
            arrow.setPos(entity.getX(), entity.getY() + entity.getBbHeight() + 5.5D, entity.getZ());
            arrow.shoot(0.0D, -1.0D, 0.0D, 2.1F, 0.0F);
            arrow.setBaseDamage(Math.max(1.0D, damage));
            arrow.setCritArrow(true);
            arrow.addTag("CSTHeavenlyPinArrow");
            level.addFreshEntity(arrow);
            entity.hurt(player.damageSources().arrow(arrow, player), damage * 0.55F);
            level.sendParticles(ParticleTypes.END_ROD, entity.getX(), entity.getY() + entity.getBbHeight() + 0.5D, entity.getZ(), 18, 0.22D, 0.55D, 0.22D, 0.04D);
        }
        level.playSound(null, target.blockPosition(), SoundEvents.TRIDENT_HIT, SoundSource.PLAYERS, 1.0F, 1.55F);
    }

    private static void startKingbreakerDuel(ServerPlayer player, LivingEntity target) {
        ACTIVE_KINGBREAKER_DUELS.put(player.getUUID(), new ActiveKingbreakerDuel(target.getUUID(), target.getX(), target.getY(), target.getZ(), player.tickCount + 300));
        target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 320, 0, true, false));
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1, true, false));
        ServerLevel level = player.serverLevel();
        fakeFloorRing(player, new Vec3(target.getX(), target.getY(), target.getZ()), 7.5D, 0.9D, 160, List.of(Blocks.GOLD_BLOCK.defaultBlockState(), Blocks.OBSIDIAN.defaultBlockState(), Blocks.BLACKSTONE.defaultBlockState()), 0.92D);
        sendRing(level, target.getX(), target.getY() + 0.1D, target.getZ(), 7.5D, ParticleTypes.ENCHANT, 128);
        level.sendParticles(ParticleTypes.END_ROD, target.getX(), target.getY() + target.getBbHeight() * 0.75D, target.getZ(), 70, 1.0D, 0.9D, 1.0D, 0.08D);
        level.playSound(null, target.blockPosition(), SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.PLAYERS, 1.35F, 0.8F);
        selfTrigger(player, "Kingbreaker Duel", ParticleTypes.ENCHANT, 48, SoundEvents.NOTE_BLOCK_BELL.value(), 0);
    }

    private static void tickKingbreakerDuel(ServerPlayer player) {
        ActiveKingbreakerDuel duel = ACTIVE_KINGBREAKER_DUELS.get(player.getUUID());
        if (duel == null) {
            return;
        }
        ServerLevel level = player.serverLevel();
        Entity raw = level.getEntity(duel.target);
        if (!has(player, "warrior_kingbreaker_duel_passive") || player.tickCount > duel.endTick || !(raw instanceof LivingEntity target) || !target.isAlive()) {
            ACTIVE_KINGBREAKER_DUELS.remove(player.getUUID());
            selfTrigger(player, "Kingbreaker Duel End", ParticleTypes.POOF, 18, SoundEvents.BEACON_DEACTIVATE, 0);
            return;
        }
        Vec3 center = new Vec3(duel.x, duel.y, duel.z);
        double radius = 7.5D;
        if (player.tickCount % 2 == 0) {
            sendRing(level, duel.x, duel.y + 0.08D, duel.z, radius, ParticleTypes.ENCHANT, 72);
            sendRing(level, duel.x, duel.y + 0.85D, duel.z, radius * 0.96D, ParticleTypes.CRIT, 48);
        }
        target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 40, 0, true, false));
        if (target.position().distanceToSqr(center) > radius * radius) {
            Vec3 pull = center.subtract(target.position());
            if (pull.lengthSqr() > 0.001D) {
                target.push(pull.normalize().x * 0.45D, 0.08D, pull.normalize().z * 0.45D);
                target.hurtMarked = true;
            }
        }
        AABB area = new AABB(duel.x - radius - 1.0D, duel.y - 3.0D, duel.z - radius - 1.0D, duel.x + radius + 1.0D, duel.y + 5.0D, duel.z + radius + 1.0D);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity.isAlive() && entity != player && entity != target && !isDefenderRecruit(entity))) {
            Vec3 away = entity.position().subtract(center);
            if (away.lengthSqr() < 0.001D) {
                away = player.getLookAngle();
            }
            Vec3 push = away.normalize().scale(0.85D);
            entity.push(push.x, 0.15D, push.z);
            entity.hurtMarked = true;
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 25, 1, true, false));
            level.sendParticles(ParticleTypes.POOF, entity.getX(), entity.getY() + entity.getBbHeight() * 0.45D, entity.getZ(), 10, 0.25D, 0.22D, 0.25D, 0.04D);
        }
    }

    private static int bladeColossusCount(ServerPlayer player) {
        List<UUID> swords = ACTIVE_BLADE_COLOSSUS.get(player.getUUID());
        if (swords == null) {
            return 0;
        }
        swords.removeIf(id -> !(player.serverLevel().getEntity(id) instanceof ArmorStand stand) || !stand.isAlive());
        return swords.size();
    }

    private static void addBladeColossusSword(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        ArmorStand sword = EntityType.ARMOR_STAND.create(level);
        if (sword == null) {
            return;
        }
        int count = bladeColossusCount(player);
        Vec3 pos = bladeColossusPosition(player, count, Math.min(5, count + 1));
        sword.moveTo(pos.x, pos.y, pos.z, player.getYRot(), 0.0F);
        sword.setInvisible(true);
        sword.setInvulnerable(true);
        sword.setNoGravity(true);
        sword.setSilent(true);
        sword.setShowArms(true);
        sword.setNoBasePlate(true);
        sword.getPersistentData().putBoolean("CSTBladeColossusSword", true);
        sword.getPersistentData().putUUID("CSTBladeColossusOwner", player.getUUID());
        sword.getPersistentData().putFloat("CSTBladeColossusDamage", (float) swordStoredDamage(player));
        ItemStack weapon = player.getMainHandItem().copy();
        if (weapon.isEmpty()) {
            weapon = new ItemStack(Items.DIAMOND_SWORD);
        }
        sword.setItemSlot(EquipmentSlot.MAINHAND, weapon);
        level.addFreshEntity(sword);
        setPehkuiBaseScale(sword, 2.8F);
        ACTIVE_BLADE_COLOSSUS.computeIfAbsent(player.getUUID(), id -> new ArrayList<>()).add(sword.getUUID());
        selfTrigger(player, "Blade Colossus " + Math.min(5, count + 1) + "/5", ParticleTypes.CRIT, 22, SoundEvents.ANVIL_PLACE, 0);
    }

    private static void tickBladeColossus(ServerPlayer player) {
        List<UUID> swords = ACTIVE_BLADE_COLOSSUS.get(player.getUUID());
        if (swords == null || swords.isEmpty()) {
            return;
        }
        if (!has(player, "warrior_blade_colossus_passive")) {
            discardBladeColossus(player);
            return;
        }
        ServerLevel level = player.serverLevel();
        swords.removeIf(id -> !(level.getEntity(id) instanceof ArmorStand stand) || !stand.isAlive());
        int total = Math.max(1, swords.size());
        for (int i = 0; i < swords.size(); i++) {
            Entity raw = level.getEntity(swords.get(i));
            if (!(raw instanceof ArmorStand sword)) {
                continue;
            }
            Vec3 pos = bladeColossusPosition(player, i, total);
            sword.teleportTo(pos.x, pos.y, pos.z);
            sword.setYRot(player.getYRot() + (i - total / 2.0F) * 9.0F);
            if (player.tickCount % 4 == 0) {
                level.sendParticles(ParticleTypes.CRIT, pos.x, pos.y + 0.6D, pos.z, 5, 0.1D, 0.18D, 0.1D, 0.02D);
            }
        }
    }

    private static Vec3 bladeColossusPosition(ServerPlayer player, int index, int total) {
        Vec3 look = player.getLookAngle();
        Vec3 back = new Vec3(-look.x, 0.0D, -look.z);
        if (back.lengthSqr() < 0.001D) {
            back = new Vec3(0.0D, 0.0D, 1.0D);
        }
        back = back.normalize();
        Vec3 right = new Vec3(-back.z, 0.0D, back.x);
        double spread = (index - (total - 1) / 2.0D) * 0.72D;
        double arc = Math.abs(index - (total - 1) / 2.0D) * 0.18D;
        return player.position().add(back.scale(1.7D + arc)).add(right.scale(spread)).add(0.0D, 2.25D + index * 0.08D, 0.0D);
    }

    private static float launchBladeColossus(ServerPlayer player, LivingEntity target) {
        List<UUID> swords = ACTIVE_BLADE_COLOSSUS.remove(player.getUUID());
        if (swords == null || swords.isEmpty()) {
            return 0.0F;
        }
        ServerLevel level = player.serverLevel();
        int launched = 0;
        float storedDamage = 0.0F;
        for (UUID id : swords) {
            Entity raw = level.getEntity(id);
            if (!(raw instanceof ArmorStand sword)) {
                continue;
            }
            storedDamage += Math.max(1.0F, sword.getPersistentData().getFloat("CSTBladeColossusDamage"));
            Vec3 from = sword.position().add(0.0D, 0.8D, 0.0D);
            Vec3 to = target.position().add(0.0D, target.getBbHeight() * 0.62D, 0.0D);
            slashLine(level, from, to, ParticleTypes.CRIT);
            slashLine(level, from, to, ParticleTypes.ENCHANT);
            Vec3 dive = to.subtract(from);
            if (dive.lengthSqr() > 0.001D) {
                for (int step = 1; step <= 5; step++) {
                    Vec3 point = from.add(dive.scale(step / 5.0D));
                    level.sendParticles(ParticleTypes.SWEEP_ATTACK, point.x, point.y, point.z, 3, 0.12D, 0.12D, 0.12D, 0.02D);
                }
            }
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY() + target.getBbHeight() * 0.55D, target.getZ(), 16, 0.35D, 0.35D, 0.35D, 0.05D);
            sword.discard();
            launched++;
        }
        float finalDamage = Math.max(0.0F, storedDamage * 8.0F);
        if (launched > 0) {
            level.playSound(null, target.blockPosition(), SoundEvents.TRIDENT_THUNDER, SoundSource.PLAYERS, 1.25F, 1.25F);
            level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.35F, 0.75F);
            trigger(player, target, "Blade Colossus " + Math.round(finalDamage) + " DMG", ParticleTypes.CRIT, 34, SoundEvents.TRIDENT_THROW, 0);
        }
        return finalDamage;
    }

    private static void discardBladeColossus(ServerPlayer player) {
        List<UUID> swords = ACTIVE_BLADE_COLOSSUS.remove(player.getUUID());
        if (swords == null) {
            return;
        }
        for (UUID id : swords) {
            Entity raw = player.serverLevel().getEntity(id);
            if (raw != null) {
                raw.discard();
            }
        }
    }

    private static boolean isSwordLike(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        String id = key == null ? stack.getDescriptionId().toLowerCase(Locale.ROOT) : key.toString().toLowerCase(Locale.ROOT);
        return id.contains("sword") || id.contains("katana") || id.contains("blade") || id.contains("greatsword") || id.contains("cutlass") || id.contains("rapier");
    }

    private static double swordStoredDamage(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        double damage = 1.0D;
        double multiplyTotal = 1.0D;
        for (AttributeModifier modifier : stack.getAttributeModifiers(EquipmentSlot.MAINHAND).get(Attributes.ATTACK_DAMAGE)) {
            if (modifier.getOperation() == AttributeModifier.Operation.ADDITION) {
                damage += modifier.getAmount();
            } else if (modifier.getOperation() == AttributeModifier.Operation.MULTIPLY_BASE) {
                damage += modifier.getAmount();
            } else if (modifier.getOperation() == AttributeModifier.Operation.MULTIPLY_TOTAL) {
                multiplyTotal *= 1.0D + modifier.getAmount();
            }
        }
        return Math.max(1.0D, damage * multiplyTotal);
    }

    private static void startShadowTheatre(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        ActiveShadowTheatre theatre = new ActiveShadowTheatre(player.getX(), player.getY(), player.getZ(), player.tickCount + 360, new ArrayList<>());
        ACTIVE_SHADOW_THEATRES.put(player.getUUID(), theatre);
        fakeFloorCircle(player, player.position(), 7.5D, 160, List.of(Blocks.BLACK_CONCRETE.defaultBlockState(), Blocks.COAL_BLOCK.defaultBlockState(), Blocks.BLACKSTONE.defaultBlockState(), Blocks.GRAY_CONCRETE.defaultBlockState()), 0.58D);
        player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 380, 0, true, false));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 380, 2, true, false));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 380, 2, true, false));
        boolean afterimageLink = has(player, "rogue_afterimage_massacre_passive");
        int cloneCount = afterimageLink ? 16 : 10;
        for (int i = 0; i < cloneCount; i++) {
            ArmorStand clone = EntityType.ARMOR_STAND.create(level);
            if (clone == null) {
                continue;
            }
            double angle = Math.PI * 2.0D * i / cloneCount + player.getRandom().nextDouble() * 0.65D;
            double radius = 1.5D + player.getRandom().nextDouble() * 5.5D;
            clone.moveTo(theatre.x + Math.cos(angle) * radius, theatre.y, theatre.z + Math.sin(angle) * radius, player.getYRot(), player.getXRot());
            clone.setCustomName(Component.literal(player.getName().getString() + "'s Smoke Clone").withStyle(ChatFormatting.DARK_GRAY));
            clone.setCustomNameVisible(false);
            clone.setNoGravity(true);
            clone.setSilent(true);
            clone.setShowArms(true);
            clone.setNoBasePlate(true);
            clone.setHealth(1.0F);
            clone.getPersistentData().putBoolean("CSTShadowTheatreClone", true);
            clone.getPersistentData().putUUID("CSTShadowTheatreOwner", player.getUUID());
            clone.getPersistentData().putInt("CSTShadowTheatreExpire", theatre.endTick);
            clone.setItemSlot(EquipmentSlot.HEAD, playerHead(player));
            clone.setItemSlot(EquipmentSlot.CHEST, player.getItemBySlot(EquipmentSlot.CHEST).copy());
            clone.setItemSlot(EquipmentSlot.LEGS, player.getItemBySlot(EquipmentSlot.LEGS).copy());
            clone.setItemSlot(EquipmentSlot.FEET, player.getItemBySlot(EquipmentSlot.FEET).copy());
            clone.setItemSlot(EquipmentSlot.MAINHAND, player.getMainHandItem().copy());
            level.addFreshEntity(clone);
            theatre.clones.add(clone.getUUID());
        }
        sendRing(level, theatre.x, theatre.y + 0.08D, theatre.z, 7.5D, ParticleTypes.CAMPFIRE_COSY_SMOKE, 128);
        selfTrigger(player, afterimageLink ? "Shadow Theatre: Afterimage Stage" : "Shadow Theatre", ParticleTypes.CAMPFIRE_COSY_SMOKE, afterimageLink ? 110 : 80, SoundEvents.ILLUSIONER_PREPARE_BLINDNESS, 0);
    }

    private static void tickShadowTheatre(ServerPlayer player) {
        ActiveShadowTheatre theatre = ACTIVE_SHADOW_THEATRES.get(player.getUUID());
        if (theatre == null) {
            return;
        }
        ServerLevel level = player.serverLevel();
        if (!has(player, "rogue_shadow_theatre_passive") || player.tickCount > theatre.endTick || !player.isAlive()) {
            endShadowTheatre(player);
            return;
        }
        player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 45, 0, true, false));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 45, 2, true, false));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 45, 2, true, false));
        if (player.tickCount % 2 == 0) {
            sendRing(level, theatre.x, theatre.y + 0.12D, theatre.z, 7.5D, ParticleTypes.SMOKE, 90);
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, theatre.x, theatre.y + 0.65D, theatre.z, 46, 6.6D, 0.45D, 6.6D, 0.025D);
        }
        AABB smoke = new AABB(theatre.x - 7.5D, theatre.y - 3.0D, theatre.z - 7.5D, theatre.x + 7.5D, theatre.y + 5.0D, theatre.z + 7.5D);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, smoke, entity -> entity.isAlive() && entity != player && !isDefenderRecruit(entity))) {
            entity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 45, 0, true, false));
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 45, 2, true, false));
            if (entity instanceof Mob mob) {
                LivingEntity clone = randomShadowTheatreClone(player);
                if (clone != null) {
                    mob.setTarget(clone);
                }
            }
        }
        theatre.clones.removeIf(id -> !(level.getEntity(id) instanceof ArmorStand clone) || !clone.isAlive());
        for (UUID id : theatre.clones) {
            Entity raw = level.getEntity(id);
            if (raw instanceof ArmorStand clone && clone.tickCount % 4 == 0) {
                level.sendParticles(ParticleTypes.SMOKE, clone.getX(), clone.getY() + 1.0D, clone.getZ(), 6, 0.2D, 0.32D, 0.2D, 0.03D);
            }
        }
    }

    private static void shadowTheatreSwap(ServerPlayer player) {
        LivingEntity clone = randomShadowTheatreClone(player);
        if (clone == null) {
            return;
        }
        ServerLevel level = player.serverLevel();
        double px = player.getX();
        double py = player.getY();
        double pz = player.getZ();
        player.teleportTo(clone.getX(), clone.getY(), clone.getZ());
        clone.teleportTo(px, py, pz);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY() + 1.0D, player.getZ(), 42, 0.45D, 0.65D, 0.45D, 0.08D);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, clone.getX(), clone.getY() + 1.0D, clone.getZ(), 30, 0.4D, 0.55D, 0.4D, 0.06D);
        level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 0.55F);
        if (has(player, "rogue_afterimage_massacre_passive") && cooldown(player, "CST_cd_afterimage_massacre", 900)) {
            LivingEntity target = nearestEnemy(player, player, 10.0D, Set.of());
            if (target != null) {
                selfTrigger(player, "Shadow Theatre Massacre", ParticleTypes.REVERSE_PORTAL, 42, SoundEvents.ILLUSIONER_CAST_SPELL, 0);
                afterimageMassacre(player, target, Math.max(3.0F, (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.5F));
            }
        }
    }

    private static LivingEntity randomShadowTheatreClone(ServerPlayer player) {
        ActiveShadowTheatre theatre = ACTIVE_SHADOW_THEATRES.get(player.getUUID());
        if (theatre == null || theatre.clones.isEmpty()) {
            return null;
        }
        ServerLevel level = player.serverLevel();
        theatre.clones.removeIf(id -> !(level.getEntity(id) instanceof LivingEntity clone) || !clone.isAlive());
        if (theatre.clones.isEmpty()) {
            return null;
        }
        Entity raw = level.getEntity(theatre.clones.get(player.getRandom().nextInt(theatre.clones.size())));
        return raw instanceof LivingEntity clone ? clone : null;
    }

    private static void endShadowTheatre(ServerPlayer player) {
        ActiveShadowTheatre theatre = ACTIVE_SHADOW_THEATRES.remove(player.getUUID());
        if (theatre == null) {
            return;
        }
        ServerLevel level = player.serverLevel();
        for (UUID id : theatre.clones) {
            Entity raw = level.getEntity(id);
            if (raw != null) {
                level.sendParticles(ParticleTypes.POOF, raw.getX(), raw.getY() + raw.getBbHeight() * 0.5D, raw.getZ(), 12, 0.25D, 0.32D, 0.25D, 0.04D);
                raw.discard();
            }
        }
        level.playSound(null, player.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 1.0F, 0.85F);
    }

    private static void startPirateGraveyard(ServerPlayer player, LivingEntity target) {
        ServerLevel level = player.serverLevel();
        ActivePirateGraveyard old = ACTIVE_PIRATE_GRAVEYARDS.remove(player.getUUID());
        if (old != null) {
            endPirateGraveyard(player, old, true);
        }
        Vec3 look = new Vec3(player.getLookAngle().x, 0.0D, player.getLookAngle().z);
        if (look.lengthSqr() < 0.001D) {
            look = Vec3.directionFromRotation(0.0F, player.getYRot());
        }
        look = look.normalize();
        ActivePirateGraveyard field = new ActivePirateGraveyard(target.getX(), target.getY(), target.getZ(), look.x, look.z, player.tickCount, player.tickCount + 600);
        ACTIVE_PIRATE_GRAVEYARDS.put(player.getUUID(), field);
        addPirateBlocks(player, field, buildPirateGraveyardBase(player, field));
        sendRing(level, field.x, field.y + 0.18D, field.z, PIRATE_GRAVEYARD_RADIUS, ParticleTypes.SOUL, 220);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, field.x, field.y + 0.4D, field.z, 150, 14.0D, 0.45D, 14.0D, 0.03D);
        level.playSound(null, target.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 1.05F, 0.62F);
        level.playSound(null, player.blockPosition(), SoundEvents.AMBIENT_SOUL_SAND_VALLEY_MOOD.value(), SoundSource.PLAYERS, 1.2F, 0.75F);
        selfTrigger(player, "Pirate's Graveyard Rises", ParticleTypes.SOUL, 88, SoundEvents.BELL_BLOCK, 0);
    }

    private static List<FakeFloorBlock> buildPirateGraveyardBase(ServerPlayer player, ActivePirateGraveyard field) {
        ServerLevel level = player.serverLevel();
        HashSet<BlockPos> seen = new HashSet<>();
        ArrayList<FakeFloorBlock> blocks = new ArrayList<>();
        List<BlockState> ground = List.of(
                Blocks.COARSE_DIRT.defaultBlockState(),
                Blocks.SOUL_SAND.defaultBlockState(),
                Blocks.SOUL_SOIL.defaultBlockState(),
                Blocks.PODZOL.defaultBlockState(),
                Blocks.ROOTED_DIRT.defaultBlockState(),
                Blocks.GRAVEL.defaultBlockState(),
                Blocks.MUD.defaultBlockState()
        );
        int baseY = (int) Math.floor(field.y);
        int radius = (int) PIRATE_GRAVEYARD_RADIUS;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double distSq = dx * dx + dz * dz;
                if (distSq > radius * radius || player.getRandom().nextDouble() > 0.42D) {
                    continue;
                }
                BlockPos floor = findIceFieldFloor(level, (int) Math.floor(field.x) + dx, baseY, (int) Math.floor(field.z) + dz);
                if (floor != null) {
                    addPirateBlock(blocks, seen, floor, ground.get(player.getRandom().nextInt(ground.size())));
                    if (blocks.size() >= 2400) {
                        break;
                    }
                }
            }
            if (blocks.size() >= 2400) {
                break;
            }
        }
        int graves = 70 + player.getRandom().nextInt(11);
        for (int i = 0; i < graves; i++) {
            BlockPos floor = randomPirateFloorSquare(player, field, 6.0D, 34, true);
            if (floor != null) {
                buildPirateGrave(blocks, seen, player, floor);
            }
            if (blocks.size() >= 5600) {
                break;
            }
        }
        int trees = 34 + player.getRandom().nextInt(18);
        for (int i = 0; i < trees; i++) {
            BlockPos floor = randomPirateFloorSquare(player, field, 5.0D, 34, false);
            if (floor != null) {
                buildDeadPirateTree(blocks, seen, player, floor);
            }
            if (blocks.size() >= 6800) {
                break;
            }
        }
        int decorations = 180 + player.getRandom().nextInt(90);
        for (int i = 0; i < decorations; i++) {
            BlockPos floor = randomPirateFloorSquare(player, field, 1.0D, 34, false);
            if (floor != null) {
                buildPirateGraveyardDecor(blocks, seen, player, floor);
            }
            if (blocks.size() >= 7600) {
                break;
            }
        }
        return blocks;
    }

    private static void buildPirateGrave(List<FakeFloorBlock> blocks, Set<BlockPos> seen, ServerPlayer player, BlockPos floor) {
        List<BlockState> stones = List.of(
                Blocks.COBBLESTONE_WALL.defaultBlockState(),
                Blocks.MOSSY_COBBLESTONE_WALL.defaultBlockState(),
                Blocks.STONE_BRICK_WALL.defaultBlockState(),
                Blocks.DEEPSLATE_BRICK_WALL.defaultBlockState(),
                Blocks.BLACKSTONE_WALL.defaultBlockState(),
                Blocks.CRACKED_STONE_BRICKS.defaultBlockState(),
                Blocks.CHISELED_STONE_BRICKS.defaultBlockState(),
                Blocks.POLISHED_BLACKSTONE_BRICKS.defaultBlockState()
        );
        BlockState main = stones.get(player.getRandom().nextInt(stones.size()));
        BlockPos base = floor.above();
        int style = player.getRandom().nextInt(7);
        addPirateBlock(blocks, seen, base, main);
        if (style != 0 && style != 5) {
            addPirateBlock(blocks, seen, base.above(), main);
        }
        if (style == 1 || style == 3) {
            addPirateBlock(blocks, seen, base.east(), Blocks.STONE_BRICK_SLAB.defaultBlockState());
            addPirateBlock(blocks, seen, base.west(), Blocks.STONE_BRICK_SLAB.defaultBlockState());
        }
        if (style == 2 || style == 3) {
            addPirateBlock(blocks, seen, base.north(), Blocks.COBWEB.defaultBlockState());
        }
        if (player.getRandom().nextDouble() < 0.45D) {
            addPirateBlock(blocks, seen, base.south(), Blocks.SOUL_SAND.defaultBlockState());
        }
        if (style == 4) {
            addPirateBlock(blocks, seen, base.above(2), Blocks.SKELETON_SKULL.defaultBlockState());
        } else if (style == 5) {
            addPirateBlock(blocks, seen, base.east(), Blocks.COBBLESTONE_WALL.defaultBlockState());
            addPirateBlock(blocks, seen, base.west(), Blocks.COBBLESTONE_WALL.defaultBlockState());
            addPirateBlock(blocks, seen, base.north(), Blocks.MOSSY_COBBLESTONE.defaultBlockState());
        } else if (style == 6) {
            addPirateBlock(blocks, seen, base.above(), Blocks.CHAIN.defaultBlockState());
            addPirateBlock(blocks, seen, base.above(2), Blocks.SOUL_LANTERN.defaultBlockState());
        }
    }

    private static void buildDeadPirateTree(List<FakeFloorBlock> blocks, Set<BlockPos> seen, ServerPlayer player, BlockPos floor) {
        BlockPos base = floor.above();
        int height = 4 + player.getRandom().nextInt(4);
        for (int y = 0; y < height; y++) {
            addPirateBlock(blocks, seen, base.above(y), player.getRandom().nextDouble() < 0.35D ? Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState() : Blocks.DARK_OAK_LOG.defaultBlockState());
        }
        int branches = 3 + player.getRandom().nextInt(3);
        for (int i = 0; i < branches; i++) {
            double angle = Math.PI * 2.0D * i / branches + player.getRandom().nextDouble() * 0.55D;
            int len = 2 + player.getRandom().nextInt(3);
            BlockPos anchor = base.above(Math.max(2, height - 1 - player.getRandom().nextInt(2)));
            for (int s = 1; s <= len; s++) {
                BlockPos branch = anchor.offset((int) Math.round(Math.cos(angle) * s), s / 3, (int) Math.round(Math.sin(angle) * s));
                addPirateBlock(blocks, seen, branch, player.getRandom().nextDouble() < 0.5D ? Blocks.DARK_OAK_FENCE.defaultBlockState() : Blocks.OAK_FENCE.defaultBlockState());
            }
        }
        if (player.getRandom().nextDouble() < 0.7D) {
            addPirateBlock(blocks, seen, base.above(height), Blocks.COBWEB.defaultBlockState());
        }
    }

    private static void buildPirateGraveyardDecor(List<FakeFloorBlock> blocks, Set<BlockPos> seen, ServerPlayer player, BlockPos floor) {
        BlockPos base = floor.above();
        switch (player.getRandom().nextInt(7)) {
            case 0 -> addPirateBlock(blocks, seen, base, Blocks.COBWEB.defaultBlockState());
            case 1 -> addPirateBlock(blocks, seen, base, Blocks.SOUL_LANTERN.defaultBlockState());
            case 2 -> addPirateBlock(blocks, seen, base, Blocks.SKELETON_SKULL.defaultBlockState());
            case 3 -> {
                addPirateBlock(blocks, seen, base, Blocks.BONE_BLOCK.defaultBlockState());
                addPirateBlock(blocks, seen, base.east(), Blocks.GRAVEL.defaultBlockState());
            }
            case 4 -> {
                addPirateBlock(blocks, seen, base, Blocks.CHAIN.defaultBlockState());
                addPirateBlock(blocks, seen, base.above(), Blocks.CHAIN.defaultBlockState());
            }
            case 5 -> addPirateBlock(blocks, seen, base, Blocks.DEAD_BUSH.defaultBlockState());
            default -> {
                addPirateBlock(blocks, seen, base, Blocks.MOSSY_COBBLESTONE.defaultBlockState());
                if (player.getRandom().nextBoolean()) {
                    addPirateBlock(blocks, seen, base.above(), Blocks.COBWEB.defaultBlockState());
                }
            }
        }
    }

    private static void tickPirateGraveyard(ServerPlayer player) {
        ActivePirateGraveyard field = ACTIVE_PIRATE_GRAVEYARDS.get(player.getUUID());
        if (field == null) {
            return;
        }
        ServerLevel level = player.serverLevel();
        if (!has(player, "rogue_pirates_graveyard_passive") || !player.isAlive()) {
            ACTIVE_PIRATE_GRAVEYARDS.remove(player.getUUID());
            endPirateGraveyard(player, field, true);
            return;
        }
        if (player.tickCount >= field.endTick) {
            ACTIVE_PIRATE_GRAVEYARDS.remove(player.getUUID());
            endPirateGraveyard(player, field, true);
            selfTrigger(player, "Pirate's Graveyard Fades", ParticleTypes.POOF, 42, SoundEvents.BEACON_DEACTIVATE, 0);
            return;
        }
        if (player.tickCount >= field.endTick - 60 && player.tickCount >= field.nextFadeTick) {
            field.nextFadeTick = player.tickCount + 4;
            restorePirateBlocks(level, field, Math.max(18, field.blocks.size() / 12));
        } else if (player.tickCount >= field.nextRefreshTick) {
            field.nextRefreshTick = player.tickCount + 80;
            sendPirateBlocks(level, field, field.blocks, false);
        }
        if (player.tickCount >= field.nextCurseTick) {
            field.nextCurseTick = player.tickCount + 20;
            cursePirateGraveyardEnemies(player, field);
        }
        if (player.tickCount >= field.nextAmbienceTick) {
            field.nextAmbienceTick = player.tickCount + 35;
            sendRing(level, field.x, field.y + 0.22D, field.z, PIRATE_GRAVEYARD_RADIUS, ParticleTypes.SOUL, 120);
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, field.x, field.y + 0.35D, field.z, 58, 13.0D, 0.22D, 13.0D, 0.02D);
            level.playSound(null, new BlockPos((int) field.x, (int) field.y, (int) field.z), SoundEvents.AMBIENT_SOUL_SAND_VALLEY_ADDITIONS.value(), SoundSource.PLAYERS, 0.85F, 0.72F + player.getRandom().nextFloat() * 0.18F);
        }
        if (!field.shipBuilt && player.tickCount >= field.startTick + 200) {
            field.shipBuilt = true;
            addPirateBlocks(player, field, buildPirateShip(player, field));
            selfTrigger(player, "Undead Armada Arrives", ParticleTypes.CAMPFIRE_COSY_SMOKE, 110, SoundEvents.BELL_BLOCK, 0);
            level.playSound(null, player.blockPosition(), SoundEvents.RAID_HORN.value(), SoundSource.PLAYERS, 1.25F, 0.72F);
        }
        if (player.tickCount >= field.nextSummonTick) {
            field.nextSummonTick = player.tickCount + 20;
            if (field.captainsSpawned < 4 && player.getRandom().nextDouble() < 0.24D && livingPirateSouls(level, field) < 110) {
                spawnPirateCaptainGroup(player, field);
                field.captainsSpawned++;
            }
            if (field.giantsSpawned < 3 && player.getRandom().nextDouble() < 0.18D && livingPirateSouls(level, field) < 112) {
                spawnPirateSoul(player, field, 3, null, randomPirateFloor(player, field, 4.0D, 33.0D));
                field.giantsSpawned++;
            }
            for (int i = 0; i < 4 && livingPirateSouls(level, field) < 112; i++) {
                spawnPirateSoul(player, field);
            }
        }
        tickPirateSouls(player, field);
        if (field.shipBuilt && player.tickCount >= field.nextCannonTick) {
            field.nextCannonTick = player.tickCount + 20;
            LivingEntity target = randomPirateTarget(player, field);
            if (target != null) {
                pirateShipCannon(player, field, target);
            }
        }
    }

    private static List<FakeFloorBlock> buildPirateShip(ServerPlayer player, ActivePirateGraveyard field) {
        HashSet<BlockPos> seen = new HashSet<>();
        ArrayList<FakeFloorBlock> blocks = new ArrayList<>();
        for (int f = -15; f <= 15; f++) {
            double taper = 1.0D - Math.min(1.0D, Math.abs(f) / 16.0D);
            int halfWidth = Math.max(2, (int) Math.round(3.0D + taper * 6.0D));
            for (int s = -halfWidth; s <= halfWidth; s++) {
                if (Math.abs(s) == halfWidth && player.getRandom().nextDouble() < 0.18D) {
                    continue;
                }
                addPirateBlock(blocks, seen, pirateShipPos(field, f, 0, s), player.getRandom().nextDouble() < 0.55D ? Blocks.DARK_OAK_PLANKS.defaultBlockState() : Blocks.SPRUCE_PLANKS.defaultBlockState());
                if (Math.abs(s) >= halfWidth - 1) {
                    addPirateBlock(blocks, seen, pirateShipPos(field, f, 1, s), Blocks.DARK_OAK_LOG.defaultBlockState());
                    if (player.getRandom().nextDouble() < 0.55D) {
                        addPirateBlock(blocks, seen, pirateShipPos(field, f, 2, s), Blocks.DARK_OAK_FENCE.defaultBlockState());
                    }
                }
            }
        }
        for (int f : new int[] {-7, 6}) {
            for (int y = 1; y <= 11; y++) {
                addPirateBlock(blocks, seen, pirateShipPos(field, f, y, 0), Blocks.STRIPPED_DARK_OAK_LOG.defaultBlockState());
            }
            for (int y = 5; y <= 10; y++) {
                int width = y <= 7 ? 7 : 5;
                for (int s = -width; s <= width; s++) {
                    if (player.getRandom().nextDouble() < 0.16D) {
                        continue;
                    }
                    BlockState sail = player.getRandom().nextDouble() < 0.22D ? Blocks.LIGHT_GRAY_WOOL.defaultBlockState() : Blocks.GRAY_WOOL.defaultBlockState();
                    addPirateBlock(blocks, seen, pirateShipPos(field, f, y, s), sail);
                }
            }
        }
        for (int f = -13; f <= 13; f += 3) {
            addPirateBlock(blocks, seen, pirateShipPos(field, f, 2, -7), Blocks.CHAIN.defaultBlockState());
            addPirateBlock(blocks, seen, pirateShipPos(field, f, 2, 7), Blocks.CHAIN.defaultBlockState());
            if (player.getRandom().nextDouble() < 0.32D) {
                addPirateBlock(blocks, seen, pirateShipPos(field, f, 3, player.getRandom().nextBoolean() ? -6 : 6), Blocks.COBWEB.defaultBlockState());
            }
        }
        return blocks;
    }

    private static BlockPos pirateShipPos(ActivePirateGraveyard field, double forward, double up, double side) {
        Vec3 dir = new Vec3(field.dx, 0.0D, field.dz).normalize();
        Vec3 right = new Vec3(-dir.z, 0.0D, dir.x).normalize();
        double x = field.x + dir.x * forward + right.x * side;
        double y = field.y + 14.0D + up;
        double z = field.z + dir.z * forward + right.z * side;
        return new BlockPos((int) Math.round(x), (int) Math.round(y), (int) Math.round(z));
    }

    private static void spawnPirateSoul(ServerPlayer player, ActivePirateGraveyard field) {
        spawnPirateSoul(player, field, player.getRandom().nextDouble() < 0.45D ? 1 : 0, null, randomPirateFloor(player, field, 2.0D, 33.0D));
    }

    private static void spawnPirateCaptainGroup(ServerPlayer player, ActivePirateGraveyard field) {
        BlockPos floor = randomPirateFloor(player, field, 4.0D, 33.0D);
        UUID captain = spawnPirateSoul(player, field, 2, null, floor);
        if (captain == null || floor == null) {
            return;
        }
        for (int i = 0; i < 4; i++) {
            BlockPos around = floor.offset(player.getRandom().nextInt(7) - 3, 0, player.getRandom().nextInt(7) - 3);
            BlockPos actual = findIceFieldFloor(player.serverLevel(), around.getX(), around.getY(), around.getZ());
            spawnPirateSoul(player, field, i < 2 ? 0 : 1, captain, actual == null ? floor : actual);
        }
        player.serverLevel().playSound(null, floor, SoundEvents.RAID_HORN.value(), SoundSource.PLAYERS, 1.0F, 0.58F);
    }

    private static UUID spawnPirateSoul(ServerPlayer player, ActivePirateGraveyard field, int role, UUID leader, BlockPos floor) {
        ServerLevel level = player.serverLevel();
        if (floor == null) {
            return null;
        }
        ArmorStand soul = EntityType.ARMOR_STAND.create(level);
        if (soul == null) {
            return null;
        }
        boolean bow = role == 1;
        soul.moveTo(floor.getX() + 0.5D, floor.getY() + 1.0D, floor.getZ() + 0.5D, player.getRandom().nextFloat() * 360.0F, 0.0F);
        String name = switch (role) {
            case 2 -> "Lost Pirate Captain";
            case 3 -> "Giant Skeleton Pirate";
            default -> bow ? "Lost Pirate Deadeye" : "Lost Pirate Soul";
        };
        soul.setCustomName(Component.literal(name).withStyle(role == 3 ? ChatFormatting.DARK_RED : role == 2 ? ChatFormatting.GOLD : ChatFormatting.DARK_AQUA));
        soul.setCustomNameVisible(false);
        soul.setNoGravity(true);
        soul.setInvulnerable(true);
        soul.setSilent(true);
        soul.setShowArms(true);
        soul.setNoBasePlate(true);
        soul.getPersistentData().putBoolean("CSTPirateSoul", true);
        soul.getPersistentData().putUUID("CSTPirateSoulOwner", player.getUUID());
        soul.getPersistentData().putInt("CSTPirateSoulRole", role);
        int summonHp = role == 3 ? 18 : role == 2 ? 8 : 4;
        soul.getPersistentData().putInt("CSTSummonMaxHP", summonHp);
        soul.getPersistentData().putInt("CSTSummonHP", summonHp);
        soul.setItemSlot(EquipmentSlot.HEAD, role == 3 ? new ItemStack(Items.WITHER_SKELETON_SKULL) : pirateSoulHead(player));
        int tier = 1 + player.getRandom().nextInt(3);
        soul.setItemSlot(EquipmentSlot.CHEST, pirateStack("lfpirates:pirate_tier_" + tier + "_chestplate", new ItemStack(Items.LEATHER_CHESTPLATE)));
        soul.setItemSlot(EquipmentSlot.LEGS, pirateStack("lfpirates:pirate_tier_" + tier + "_leggings", new ItemStack(Items.LEATHER_LEGGINGS)));
        soul.setItemSlot(EquipmentSlot.FEET, pirateStack("lfpirates:pirate_tier_" + tier + "_boots", new ItemStack(Items.LEATHER_BOOTS)));
        soul.setItemSlot(EquipmentSlot.MAINHAND, bow ? new ItemStack(Items.BOW) : role >= 2 ? new ItemStack(Items.IRON_AXE) : pirateStack(player.getRandom().nextBoolean() ? "lfpirates:bone_cutlass" : "lfpirates:iron_cutlass", new ItemStack(Items.IRON_SWORD)));
        soul.setRightArmPose(new net.minecraft.core.Rotations(bow ? -65.0F : role >= 2 ? -35.0F : -18.0F, 0.0F, 0.0F));
        level.addFreshEntity(soul);
        if (role == 2) {
            setPehkuiBaseScale(soul, 1.25F);
        } else if (role == 3) {
            setPehkuiBaseScale(soul, 2.35F);
        }
        field.souls.add(new PirateSoulData(soul.getUUID(), bow, role, leader, player.tickCount + 10 + player.getRandom().nextInt(12)));
        level.sendParticles(role == 3 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.SOUL, soul.getX(), soul.getY() + 1.0D, soul.getZ(), role == 3 ? 58 : 34, 0.35D, 0.55D, 0.35D, 0.06D);
        level.playSound(null, soul.blockPosition(), role >= 2 ? SoundEvents.WITHER_SKELETON_AMBIENT : SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, role == 3 ? 1.05F : 0.8F, 0.7F + player.getRandom().nextFloat() * 0.25F);
        return soul.getUUID();
    }

    private static void tickPirateSouls(ServerPlayer player, ActivePirateGraveyard field) {
        ServerLevel level = player.serverLevel();
        Iterator<PirateSoulData> iterator = field.souls.iterator();
        while (iterator.hasNext()) {
            PirateSoulData soulData = iterator.next();
            Entity raw = level.getEntity(soulData.id);
            if (!(raw instanceof ArmorStand soul) || !soul.isAlive()) {
                iterator.remove();
                continue;
            }
            LivingEntity target = nearestPirateTarget(player, field, soul.position(), soulData.bow ? 22.0D : soulData.role == 3 ? 16.0D : soulData.role == 2 ? 15.0D : 12.0D);
            if (target == null) {
                if (soulData.leader != null) {
                    Entity leader = level.getEntity(soulData.leader);
                    if (leader != null && leader.isAlive() && soul.distanceTo(leader) > 5.0F) {
                        moveArmorStandToward(player, soul, leader.position(), 0.28D);
                    }
                }
                level.sendParticles(ParticleTypes.SOUL, soul.getX(), soul.getY() + 1.0D, soul.getZ(), 3, 0.15D, 0.25D, 0.15D, 0.02D);
                continue;
            }
            facePirateSoul(soul, target);
            if (!soulData.bow && soul.distanceTo(target) > (soulData.role == 3 ? 3.2F : 2.1F)) {
                moveArmorStandToward(player, soul, target.position(), soulData.role == 3 ? 0.22D : soulData.role == 2 ? 0.30D : 0.32D);
                level.sendParticles(soulData.role == 3 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.SOUL, soul.getX(), soul.getY() + 0.2D, soul.getZ(), soulData.role == 3 ? 9 : 4, 0.12D, 0.08D, 0.12D, 0.01D);
                if (soulData.role == 3 && player.tickCount >= soulData.nextStompTick) {
                    soulData.nextStompTick = player.tickCount + 14;
                    giantPirateStomp(player, soul, field);
                }
            }
            if (player.tickCount < soulData.nextAttackTick) {
                continue;
            }
            soulData.nextAttackTick = player.tickCount + (soulData.bow ? 35 : soulData.role == 3 ? 32 : soulData.role == 2 ? 26 : 22);
            if (soulData.bow) {
                pirateSoulShoot(player, soul, target);
            } else if (soul.distanceTo(target) <= (soulData.role == 3 ? 4.2F : 2.5F)) {
                pirateSoulSlash(player, soul, target);
            }
        }
    }

    private static void moveArmorStandToward(ServerPlayer player, ArmorStand stand, Vec3 target, double speed) {
        ServerLevel level = player.serverLevel();
        Vec3 step = target.subtract(stand.position());
        if (step.horizontalDistanceSqr() <= 0.01D) {
            return;
        }
        step = new Vec3(step.x, 0.0D, step.z).normalize().scale(speed);
        BlockPos floor = findIceFieldFloor(level, (int) Math.floor(stand.getX() + step.x), (int) Math.floor(stand.getY()), (int) Math.floor(stand.getZ() + step.z));
        double y = floor == null ? stand.getY() : floor.getY() + 1.0D;
        stand.teleportTo(stand.getX() + step.x, y, stand.getZ() + step.z);
    }

    private static void giantPirateStomp(ServerPlayer player, ArmorStand giant, ActivePirateGraveyard field) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = giant.position();
        level.sendParticles(ParticleTypes.EXPLOSION, pos.x, pos.y + 0.15D, pos.z, 3, 0.35D, 0.1D, 0.35D, 0.0D);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.x, pos.y + 0.2D, pos.z, 32, 1.1D, 0.25D, 1.1D, 0.04D);
        level.playSound(null, giant.blockPosition(), SoundEvents.ZOMBIE_ATTACK_IRON_DOOR, SoundSource.PLAYERS, 1.1F, 0.55F);
        fakeFloorCircle(player, pos, 2.2D, 90, List.of(Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), Blocks.GRAVEL.defaultBlockState(), Blocks.COARSE_DIRT.defaultBlockState()), 0.62D);
        AABB area = giant.getBoundingBox().inflate(3.2D);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity.isAlive() && entity != player && isPveEnemy(entity))) {
            entity.hurt(player.damageSources().mobAttack(giant), 7.0F);
            Vec3 away = entity.position().subtract(pos);
            if (away.lengthSqr() < 0.01D) {
                away = new Vec3(field.dx, 0.0D, field.dz);
            }
            away = away.normalize();
            entity.push(away.x * 0.9D, 0.55D, away.z * 0.9D);
            entity.hurtMarked = true;
        }
    }

    static boolean auditWarriorLifetimes(ServerLevel level) {
        String emperor = "warrior_kingdom_emperor_passive";
        String banner = "warrior_banner_of_last_war_passive";
        for (String id : List.of(emperor, banner)) {
            var uuid = UUID.nameUUIDFromBytes(id.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            var player = net.minecraftforge.common.util.FakePlayerFactory.get(level,
                    new com.mojang.authlib.GameProfile(uuid, id.equals(emperor) ? "EmperorAudit" : "BannerAudit"));
            player.setPos(Vec3.atBottomCenterOf(level.getSharedSpawnPos()));
            var data = new CompoundTag();
            data.putString("path", "warrior");
            var skills = new net.minecraft.nbt.ListTag();
            skills.add(net.minecraft.nbt.StringTag.valueOf(id));
            data.put("equippedPassives", skills);
            data.put("unlocked", skills.copy());
            player.getPersistentData().put("ClassSkillTree", data);
            int startTick = player.tickCount;
            int duration = id.equals(emperor) ? 600 : 500;
            String key = id.equals(emperor) ? "CST_cd_kingdom_emperor" : "CST_cd_banner_of_last_war";
            try {
                CombatAbilities.press(player, 3);
                if (!has(player, id) || !cooldown(player, key, 1200)
                        || CombatTreeRules.remaining(player, id) != duration + 1200) return false;
                if (id.equals(emperor)) {
                    startKingdomEmperor(player, player);
                    var soldiers = ACTIVE_SUMMONED_FIGHTERS.get(uuid);
                    if (soldiers == null || soldiers.size() != 39
                            || soldiers.stream().anyMatch(soldier -> level.getEntity(soldier.id) == null
                                    || soldier.endTick != startTick + duration)) return false;
                    player.tickCount = startTick + duration;
                    tickSummonedFighters(player);
                    if (!soldiers.isEmpty()) return false;
                } else {
                    startBannerOfLastWar(player, false);
                    var placed = ACTIVE_WAR_BANNERS.get(uuid);
                    if (placed == null || placed.blocks.isEmpty() || placed.endTick != startTick + duration) return false;
                    placed.nextPulseTick = placed.nextSoundTick = placed.nextRefreshTick = Integer.MAX_VALUE;
                    player.tickCount = startTick + duration - 1;
                    tickBannerOfLastWar(player);
                    if (!ACTIVE_WAR_BANNERS.containsKey(uuid)) return false;
                    player.tickCount++;
                    tickBannerOfLastWar(player);
                    if (ACTIVE_WAR_BANNERS.containsKey(uuid) || !placed.blocks.isEmpty()) return false;
                }
            } finally {
                clearSummonedFighters(player, "kingdom");
                ACTIVE_SUMMONED_FIGHTERS.remove(uuid);
                var placed = ACTIVE_WAR_BANNERS.remove(uuid);
                if (placed != null) restoreManagedFakeBlocks(level, placed.blocks);
                CombatAbilities.logout(new net.minecraftforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent(player));
                player.tickCount = startTick;
            }
        }
        return true;
    }

    private static void startKingdomEmperor(ServerPlayer player, LivingEntity firstTarget) {
        ServerLevel level = player.serverLevel();
        clearSummonedFighters(player, "kingdom");
        int endTick = player.tickCount + CombatTreeRules.activeTicks("warrior_kingdom_emperor_passive");
        Vec3 center = firstTarget.position();
        for (int i = 0; i < 24; i++) {
            spawnSummonedFighter(player, 0, center, endTick, randomOffsetAround(player, player.position(), 4.5D, 9.0D));
        }
        for (int i = 0; i < 12; i++) {
            spawnSummonedFighter(player, 1, center, endTick, randomOffsetAround(player, player.position(), 5.5D, 11.0D));
        }
        for (int i = 0; i < 3; i++) {
            spawnSummonedFighter(player, 2, center, endTick, randomOffsetAround(player, player.position(), 3.0D, 7.0D));
        }
        sendRing(level, player.getX(), player.getY() + 0.18D, player.getZ(), 7.0D, ParticleTypes.ENCHANT, 130);
        level.playSound(null, player.blockPosition(), SoundEvents.RAID_HORN.value(), SoundSource.PLAYERS, 1.35F, 0.62F);
    }

    private static void startNinjutsu(ServerPlayer player, LivingEntity target) {
        ServerLevel level = player.serverLevel();
        clearSummonedFighters(player, "ninja");
        int endTick = player.tickCount + 400;
        for (int i = 0; i < 4; i++) {
            spawnSummonedFighter(player, 3, target.position(), endTick, randomOffsetAround(player, player.position(), 1.8D, 4.0D));
        }
        level.sendParticles(ParticleTypes.LARGE_SMOKE, player.getX(), player.getY() + 0.8D, player.getZ(), 110, 1.4D, 0.9D, 1.4D, 0.08D);
        level.playSound(null, player.blockPosition(), SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.PLAYERS, 1.25F, 0.82F);
    }

    private static Vec3 randomOffsetAround(ServerPlayer player, Vec3 origin, double minRadius, double maxRadius) {
        double angle = player.getRandom().nextDouble() * Math.PI * 2.0D;
        double radius = minRadius + player.getRandom().nextDouble() * Math.max(1.0D, maxRadius - minRadius);
        return new Vec3(origin.x + Math.cos(angle) * radius, origin.y, origin.z + Math.sin(angle) * radius);
    }

    private static void spawnSummonedFighter(ServerPlayer player, int role, Vec3 origin, int endTick, Vec3 spawn) {
        ServerLevel level = player.serverLevel();
        BlockPos floor = findIceFieldFloor(level, (int) Math.floor(spawn.x), (int) Math.floor(spawn.y), (int) Math.floor(spawn.z));
        if (floor == null) {
            floor = player.blockPosition().below();
        }
        ArmorStand stand = EntityType.ARMOR_STAND.create(level);
        if (stand == null) {
            return;
        }
        stand.moveTo(floor.getX() + 0.5D, floor.getY() + 1.0D, floor.getZ() + 0.5D, player.getRandom().nextFloat() * 360.0F, 0.0F);
        stand.setNoGravity(true);
        stand.setInvulnerable(true);
        stand.setSilent(true);
        stand.setShowArms(true);
        stand.setNoBasePlate(true);
        stand.getPersistentData().putBoolean("CSTSummonedFighter", true);
        stand.getPersistentData().putUUID("CSTSummonedFighterOwner", player.getUUID());
        stand.getPersistentData().putInt("CSTSummonedFighterRole", role);
        int summonHp = role == 2 ? 20 : role == 3 ? 5 : 6;
        stand.getPersistentData().putInt("CSTSummonMaxHP", summonHp);
        stand.getPersistentData().putInt("CSTSummonHP", summonHp);
        if (role == 3) {
            stand.setCustomName(Component.literal("Ninjutsu Afterimage").withStyle(ChatFormatting.DARK_PURPLE));
            copyPlayerGear(player, stand);
            setPehkuiBaseScale(stand, 0.96F);
        } else if (role == 2) {
            stand.setCustomName(Component.literal("Kingdom's Warden").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
            equipKingdomFighter(player, stand, role);
            setPehkuiBaseScale(stand, 2.0F);
        } else {
            stand.setCustomName(Component.literal(role == 1 ? "Kingdom Longbow" : "Kingdom Vanguard").withStyle(ChatFormatting.YELLOW));
            equipKingdomFighter(player, stand, role);
        }
        stand.setCustomNameVisible(false);
        stand.setRightArmPose(new net.minecraft.core.Rotations(role == 1 ? -65.0F : -25.0F, 0.0F, 0.0F));
        level.addFreshEntity(stand);
        ACTIVE_SUMMONED_FIGHTERS.computeIfAbsent(player.getUUID(), ignored -> new ArrayList<>()).add(new SummonedFighterData(stand.getUUID(), role, origin.x, origin.y, origin.z, endTick, player.tickCount + 8 + player.getRandom().nextInt(10)));
        level.sendParticles(role == 3 ? ParticleTypes.LARGE_SMOKE : ParticleTypes.ENCHANT, stand.getX(), stand.getY() + 1.0D, stand.getZ(), role == 2 ? 48 : 28, 0.35D, 0.45D, 0.35D, 0.05D);
    }

    private static void equipKingdomFighter(ServerPlayer player, ArmorStand stand, int role) {
        String[][] armorSets = {
                {"magistuarmory:knight_chestplate", "magistuarmory:knight_leggings", "magistuarmory:knight_boots"},
                {"magistuarmory:gothic_chestplate", "magistuarmory:gothic_leggings", "magistuarmory:gothic_boots"},
                {"magistuarmory:maximilian_chestplate", "magistuarmory:maximilian_leggings", "magistuarmory:maximilian_boots"},
                {"magistuarmory:crusader_chestplate", "magistuarmory:crusader_leggings", "magistuarmory:crusader_boots"},
                {"magistuarmory:xivcenturyknight_chestplate", "magistuarmory:xivcenturyknight_leggings", "magistuarmory:xivcenturyknight_boots"},
                {"magistuarmory:kastenbrust_chestplate", "magistuarmory:kastenbrust_leggings", "magistuarmory:kastenbrust_boots"},
                {"magistuarmory:cuirassier_chestplate", "magistuarmory:cuirassier_leggings", "magistuarmory:cuirassier_boots"},
                {"magistuarmory:chainmail_chestplate", "magistuarmory:chainmail_leggings", "magistuarmory:chainmail_boots"},
                {"magistuarmory:platemail_chestplate", "magistuarmory:platemail_leggings", "magistuarmory:platemail_boots"}
        };
        String[] set = role == 2 ? armorSets[2] : armorSets[player.getRandom().nextInt(armorSets.length)];
        stand.setItemSlot(EquipmentSlot.HEAD, new ItemStack(Items.PLAYER_HEAD));
        stand.setItemSlot(EquipmentSlot.CHEST, kingdomStack(new ItemStack(Items.IRON_CHESTPLATE), set[0], "magistuarmory:knight_chestplate", "magistuarmory:chainmail_chestplate"));
        stand.setItemSlot(EquipmentSlot.LEGS, kingdomStack(new ItemStack(Items.IRON_LEGGINGS), set[1], "magistuarmory:knight_leggings", "magistuarmory:chainmail_leggings"));
        stand.setItemSlot(EquipmentSlot.FEET, kingdomStack(new ItemStack(Items.IRON_BOOTS), set[2], "magistuarmory:knight_boots", "magistuarmory:chainmail_boots"));
        stand.setItemSlot(EquipmentSlot.MAINHAND, role == 1
                ? new ItemStack(Items.BOW)
                : role == 2
                ? kingdomStack(new ItemStack(Items.NETHERITE_AXE), "magistuarmory:steel_heavywarhammer", "magistuarmory:steel_lucernhammer", "magistuarmory:steel_lochaberaxe", "magistuarmory:netherite_heavywarhammer")
                : randomKingdomWeapon(player));
    }

    private static ItemStack randomKingdomWeapon(ServerPlayer player) {
        String[][] pools = {
                {"magistuarmory:steel_bastardsword", "magistuarmory:iron_bastardsword"},
                {"magistuarmory:steel_claymore", "magistuarmory:iron_claymore"},
                {"magistuarmory:steel_zweihander", "magistuarmory:iron_zweihander"},
                {"magistuarmory:steel_lochaberaxe", "magistuarmory:iron_lochaberaxe"},
                {"magistuarmory:steel_concavehalberd", "magistuarmory:iron_concavehalberd"},
                {"magistuarmory:steel_heavymace", "magistuarmory:iron_heavymace"},
                {"magistuarmory:steel_heavywarhammer", "magistuarmory:iron_heavywarhammer"},
                {"magistuarmory:steel_lucernhammer", "magistuarmory:iron_lucernhammer"},
                {"magistuarmory:steel_morgenstern", "magistuarmory:iron_morgenstern"},
                {"magistuarmory:noble_sword", "magistuarmory:steel_shortsword"}
        };
        String[] selected = pools[player.getRandom().nextInt(pools.length)];
        return kingdomStack(new ItemStack(Items.IRON_SWORD), selected);
    }

    private static ItemStack kingdomStack(ItemStack fallback, String... ids) {
        for (String id : ids) {
            var item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
            if (item != null) {
                return new ItemStack(item);
            }
        }
        return fallback.copy();
    }

    private static void copyPlayerGear(ServerPlayer player, ArmorStand stand) {
        stand.setItemSlot(EquipmentSlot.HEAD, player.getItemBySlot(EquipmentSlot.HEAD).copy());
        stand.setItemSlot(EquipmentSlot.CHEST, player.getItemBySlot(EquipmentSlot.CHEST).copy());
        stand.setItemSlot(EquipmentSlot.LEGS, player.getItemBySlot(EquipmentSlot.LEGS).copy());
        stand.setItemSlot(EquipmentSlot.FEET, player.getItemBySlot(EquipmentSlot.FEET).copy());
        stand.setItemSlot(EquipmentSlot.MAINHAND, player.getMainHandItem().copy());
        stand.setItemSlot(EquipmentSlot.OFFHAND, player.getOffhandItem().copy());
    }

    private static void tickSummonedFighters(ServerPlayer player) {
        List<SummonedFighterData> fighters = ACTIVE_SUMMONED_FIGHTERS.get(player.getUUID());
        if (fighters == null || fighters.isEmpty()) {
            return;
        }
        ServerLevel level = player.serverLevel();
        Iterator<SummonedFighterData> iterator = fighters.iterator();
        while (iterator.hasNext()) {
            SummonedFighterData data = iterator.next();
            Entity raw = level.getEntity(data.id);
            boolean missingPassive = (data.role <= 2 && !has(player, "warrior_kingdom_emperor_passive")) || (data.role == 3 && !has(player, "rogue_ninjutsu_passive"));
            if (!(raw instanceof ArmorStand stand) || !stand.isAlive() || player.tickCount >= data.endTick || missingPassive) {
                if (raw != null) {
                    raw.discard();
                }
                iterator.remove();
                continue;
            }
            LivingEntity target = nearestSummonedTarget(player, data, stand.position(), data.role == 1 ? 28.0D : data.role == 2 ? 18.0D : data.role == 3 ? 20.0D : 14.0D);
            if (target == null) {
                level.sendParticles(data.role == 3 ? ParticleTypes.SMOKE : ParticleTypes.ENCHANT, stand.getX(), stand.getY() + 1.0D, stand.getZ(), 3, 0.12D, 0.2D, 0.12D, 0.01D);
                continue;
            }
            facePirateSoul(stand, target);
            if (data.role == 3 && stand.distanceTo(target) > 5.0F && player.tickCount >= data.nextBlinkTick) {
                data.nextBlinkTick = player.tickCount + 18;
                Vec3 behind = target.position().subtract(target.getLookAngle().normalize().scale(1.8D));
                teleportSummonedStand(player, stand, behind);
                level.sendParticles(ParticleTypes.LARGE_SMOKE, stand.getX(), stand.getY() + 0.8D, stand.getZ(), 42, 0.45D, 0.45D, 0.45D, 0.08D);
                level.playSound(null, stand.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8F, 1.35F);
            } else if (stand.distanceTo(target) > (data.role == 1 ? 9.0F : data.role == 2 ? 3.8F : 2.5F)) {
                moveArmorStandToward(player, stand, target.position(), data.role == 2 ? 0.18D : data.role == 3 ? 0.55D : 0.34D);
                if (data.role == 2 && player.tickCount >= data.nextStompTick) {
                    data.nextStompTick = player.tickCount + 16;
                    kingdomWardenStomp(player, stand, data);
                }
            }
            if (player.tickCount < data.nextAttackTick) {
                continue;
            }
            data.nextAttackTick = player.tickCount + (data.role == 1 ? 34 : data.role == 2 ? 28 : data.role == 3 ? 16 : 22);
            if (data.role == 1) {
                summonedShoot(player, stand, target, 4.5D, ParticleTypes.ENCHANT);
            } else if (stand.distanceTo(target) <= (data.role == 2 ? 4.3F : 3.0F)) {
                summonedSlash(player, stand, target, data);
            }
        }
        if (fighters.isEmpty()) {
            ACTIVE_SUMMONED_FIGHTERS.remove(player.getUUID());
        }
    }

    private static LivingEntity nearestSummonedTarget(ServerPlayer player, SummonedFighterData data, Vec3 from, double radius) {
        ServerLevel level = player.serverLevel();
        AABB area = new AABB(from.x - radius, from.y - 8.0D, from.z - radius, from.x + radius, from.y + 12.0D, from.z + radius);
        double fieldRadiusSq = data.role == 3 ? 40.0D * 40.0D : 80.0D * 80.0D;
        LivingEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity.isAlive() && entity != player && isPveEnemy(entity) && !entity.getPersistentData().getBoolean("CSTSummonedFighter") && !entity.getPersistentData().getBoolean("CSTPirateSoul"))) {
            if (entity.distanceToSqr(data.originX, data.originY, data.originZ) > fieldRadiusSq) {
                continue;
            }
            double dist = entity.distanceToSqr(from);
            if (dist < bestDist) {
                bestDist = dist;
                best = entity;
            }
        }
        return best;
    }

    private static void teleportSummonedStand(ServerPlayer player, ArmorStand stand, Vec3 pos) {
        BlockPos floor = findIceFieldFloor(player.serverLevel(), (int) Math.floor(pos.x), (int) Math.floor(pos.y), (int) Math.floor(pos.z));
        double y = floor == null ? pos.y : floor.getY() + 1.0D;
        stand.teleportTo(pos.x, y, pos.z);
    }

    private static void summonedShoot(ServerPlayer player, ArmorStand stand, LivingEntity target, double damage, ParticleOptions particle) {
        ServerLevel level = player.serverLevel();
        Arrow arrow = new Arrow(level, player);
        Vec3 from = stand.position().add(0.0D, 1.35D, 0.0D);
        Vec3 to = target.position().add(0.0D, target.getBbHeight() * 0.62D, 0.0D);
        Vec3 dir = to.subtract(from);
        arrow.setPos(from.x, from.y, from.z);
        arrow.shoot(dir.x, dir.y + 0.14D, dir.z, 1.6F, 4.0F);
        arrow.setBaseDamage(damage);
        arrow.addTag("CSTSummonedArrow");
        level.addFreshEntity(arrow);
        slashLine(level, from, to, particle);
        level.playSound(null, stand.blockPosition(), SoundEvents.SKELETON_SHOOT, SoundSource.PLAYERS, 0.75F, 1.05F);
    }

    private static void summonedSlash(ServerPlayer player, ArmorStand stand, LivingEntity target, SummonedFighterData data) {
        ServerLevel level = player.serverLevel();
        Vec3 from = stand.position().add(0.0D, data.role == 2 ? 1.8D : 1.0D, 0.0D);
        Vec3 to = target.position().add(0.0D, target.getBbHeight() * 0.55D, 0.0D);
        slashLine(level, from, to, data.role == 3 ? ParticleTypes.SMOKE : ParticleTypes.SWEEP_ATTACK);
        float damage = data.role == 2 ? 14.0F : data.role == 3 ? Math.max(6.0F, (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE)) : 5.5F;
        target.hurt(player.damageSources().playerAttack(player), damage);
        if (data.role == 3) {
            applyStackingBleed(player, target, "Ninjutsu Bleed", false);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, target.getX(), target.getY() + target.getBbHeight() * 0.55D, target.getZ(), 18, 0.35D, 0.35D, 0.35D, 0.08D);
            level.playSound(null, target.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.9F, 1.5F);
        } else {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 25, data.role == 2 ? 2 : 0, true, false));
            level.playSound(null, target.blockPosition(), data.role == 2 ? SoundEvents.ANVIL_LAND : SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, data.role == 2 ? 1.1F : 0.75F, data.role == 2 ? 0.58F : 0.8F);
        }
    }

    private static void kingdomWardenStomp(ServerPlayer player, ArmorStand warden, SummonedFighterData data) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = warden.position();
        fakeFloorCircle(player, pos, 2.6D, 100, List.of(Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), Blocks.COBBLED_DEEPSLATE.defaultBlockState(), Blocks.GRAVEL.defaultBlockState()), 0.66D);
        level.sendParticles(ParticleTypes.EXPLOSION, pos.x, pos.y + 0.2D, pos.z, 3, 0.35D, 0.1D, 0.35D, 0.0D);
        level.playSound(null, warden.blockPosition(), SoundEvents.IRON_GOLEM_ATTACK, SoundSource.PLAYERS, 1.15F, 0.65F);
        AABB area = warden.getBoundingBox().inflate(3.6D);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity.isAlive() && entity != player && isPveEnemy(entity))) {
            entity.hurt(player.damageSources().playerAttack(player), 8.0F);
            Vec3 away = entity.position().subtract(pos);
            if (away.lengthSqr() < 0.01D) {
                away = new Vec3(1.0D, 0.0D, 0.0D);
            }
            away = away.normalize();
            entity.push(away.x * 0.85D, 0.45D, away.z * 0.85D);
            entity.hurtMarked = true;
        }
    }

    private static void clearSummonedFighters(ServerPlayer player, String family) {
        List<SummonedFighterData> fighters = ACTIVE_SUMMONED_FIGHTERS.get(player.getUUID());
        if (fighters == null || fighters.isEmpty()) {
            return;
        }
        ServerLevel level = player.serverLevel();
        Iterator<SummonedFighterData> iterator = fighters.iterator();
        while (iterator.hasNext()) {
            SummonedFighterData data = iterator.next();
            boolean kingdom = data.role <= 2;
            if (("kingdom".equals(family) && kingdom) || ("ninja".equals(family) && data.role == 3)) {
                Entity raw = level.getEntity(data.id);
                if (raw != null) {
                    raw.discard();
                }
                iterator.remove();
            }
        }
    }

    private static void pirateSoulShoot(ServerPlayer player, ArmorStand soul, LivingEntity target) {
        ServerLevel level = player.serverLevel();
        Arrow arrow = new Arrow(level, player);
        Vec3 from = soul.position().add(0.0D, 1.35D, 0.0D);
        Vec3 to = target.position().add(0.0D, target.getBbHeight() * 0.62D, 0.0D);
        Vec3 dir = to.subtract(from);
        arrow.setPos(from.x, from.y, from.z);
        arrow.shoot(dir.x, dir.y + 0.16D, dir.z, 1.45F, 5.0F);
        arrow.setBaseDamage(2.25D);
        arrow.addTag("CSTPirateSoulArrow");
        level.addFreshEntity(arrow);
        slashLine(level, from, to, ParticleTypes.SOUL);
        level.playSound(null, soul.blockPosition(), SoundEvents.SKELETON_SHOOT, SoundSource.PLAYERS, 0.7F, 0.75F);
    }

    private static void pirateSoulSlash(ServerPlayer player, ArmorStand soul, LivingEntity target) {
        ServerLevel level = player.serverLevel();
        Vec3 from = soul.position().add(0.0D, 1.0D, 0.0D);
        Vec3 to = target.position().add(0.0D, target.getBbHeight() * 0.55D, 0.0D);
        slashLine(level, from, to, ParticleTypes.SWEEP_ATTACK);
        int role = soul.getPersistentData().getInt("CSTPirateSoulRole");
        target.hurt(player.damageSources().playerAttack(player), role == 3 ? 10.0F : role == 2 ? 6.0F : 3.5F);
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 25, 0, true, false));
        level.sendParticles(role == 3 ? ParticleTypes.EXPLOSION : ParticleTypes.SOUL, target.getX(), target.getY() + target.getBbHeight() * 0.5D, target.getZ(), role == 3 ? 2 : 14, 0.25D, 0.3D, 0.25D, 0.04D);
        level.playSound(null, target.blockPosition(), role == 3 ? SoundEvents.ANVIL_LAND : SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, role == 3 ? 1.0F : 0.75F, role == 3 ? 0.55F : 0.65F);
    }

    private static void pirateShipCannon(ServerPlayer player, ActivePirateGraveyard field, LivingEntity target) {
        ServerLevel level = player.serverLevel();
        Vec3 from = new Vec3(field.x, field.y + 18.0D, field.z).add(new Vec3(field.dx, 0.0D, field.dz).scale(player.getRandom().nextDouble() * 16.0D - 8.0D));
        Vec3 to = target.position().add(0.0D, target.getBbHeight() * 0.45D, 0.0D);
        slashLine(level, from, to, ParticleTypes.CAMPFIRE_COSY_SMOKE);
        slashLine(level, from, to, ParticleTypes.SOUL_FIRE_FLAME);
        level.sendParticles(ParticleTypes.EXPLOSION, to.x, to.y, to.z, 3, 0.25D, 0.18D, 0.25D, 0.0D);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, to.x, to.y + 0.2D, to.z, 38, 1.1D, 0.55D, 1.1D, 0.08D);
        level.playSound(null, target.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.15F, 0.58F);
        level.playSound(null, player.blockPosition(), SoundEvents.BELL_BLOCK, SoundSource.PLAYERS, 0.7F, 0.65F);
        fakeFloorCircle(player, target.position(), 2.8D, 140, List.of(Blocks.BLACKSTONE.defaultBlockState(), Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), Blocks.COARSE_DIRT.defaultBlockState(), Blocks.SOUL_SOIL.defaultBlockState()), 0.68D);
        AABB area = target.getBoundingBox().inflate(4.25D);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity != player && entity.isAlive() && isPveEnemy(entity))) {
            entity.hurt(player.damageSources().magic(), 19.0F);
            entity.setSecondsOnFire(3);
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2, true, false));
            entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 1, true, false));
            Vec3 away = entity.position().subtract(target.position());
            if (away.lengthSqr() < 0.01D) {
                away = new Vec3(field.dx, 0.0D, field.dz);
            }
            away = away.normalize();
            entity.push(away.x * 0.75D, 0.55D, away.z * 0.75D);
            entity.hurtMarked = true;
        }
    }

    private static LivingEntity randomPirateTarget(ServerPlayer player, ActivePirateGraveyard field) {
        List<LivingEntity> targets = pirateTargets(player, field, field.x, field.y, field.z, PIRATE_GRAVEYARD_RADIUS);
        if (targets.isEmpty()) {
            return null;
        }
        return targets.get(player.getRandom().nextInt(targets.size()));
    }

    private static LivingEntity nearestPirateTarget(ServerPlayer player, ActivePirateGraveyard field, Vec3 from, double radius) {
        LivingEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (LivingEntity target : pirateTargets(player, field, from.x, from.y, from.z, radius)) {
            double dist = target.distanceToSqr(from);
            if (dist < bestDist) {
                bestDist = dist;
                best = target;
            }
        }
        return best;
    }

    private static List<LivingEntity> pirateTargets(ServerPlayer player, ActivePirateGraveyard field, double x, double y, double z, double radius) {
        ServerLevel level = player.serverLevel();
        AABB area = new AABB(x - radius, y - 8.0D, z - radius, x + radius, y + 12.0D, z + radius);
        double fieldRadiusSq = PIRATE_GRAVEYARD_RADIUS * PIRATE_GRAVEYARD_RADIUS;
        return level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity.isAlive() && entity != player && isPveEnemy(entity) && entity.distanceToSqr(field.x, field.y, field.z) <= fieldRadiusSq);
    }

    private static void cursePirateGraveyardEnemies(ServerPlayer player, ActivePirateGraveyard field) {
        ServerLevel level = player.serverLevel();
        for (LivingEntity entity : pirateTargets(player, field, field.x, field.y, field.z, PIRATE_GRAVEYARD_RADIUS)) {
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 55, 2, true, false));
            entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 55, 1, true, false));
            entity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 55, 0, true, false));
            entity.addEffect(new MobEffectInstance(MobEffects.POISON, 55, 0, true, false));
            if (player.tickCount % 40 == 0) {
                level.sendParticles(ParticleTypes.SOUL, entity.getX(), entity.getY() + entity.getBbHeight() * 0.65D, entity.getZ(), 10, 0.28D, 0.35D, 0.28D, 0.035D);
            }
        }
    }

    private static void facePirateSoul(ArmorStand soul, LivingEntity target) {
        Vec3 delta = target.position().subtract(soul.position());
        float yaw = (float) (Math.toDegrees(Math.atan2(delta.z, delta.x)) - 90.0D);
        soul.setYRot(yaw);
        soul.setYHeadRot(yaw);
    }

    private static int livingPirateSouls(ServerLevel level, ActivePirateGraveyard field) {
        field.souls.removeIf(data -> !(level.getEntity(data.id) instanceof ArmorStand stand) || !stand.isAlive());
        return field.souls.size();
    }

    private static BlockPos randomPirateFloor(ServerPlayer player, ActivePirateGraveyard field, double minRadius, double maxRadius) {
        ServerLevel level = player.serverLevel();
        int baseY = (int) Math.floor(field.y);
        for (int i = 0; i < 16; i++) {
            double angle = player.getRandom().nextDouble() * Math.PI * 2.0D;
            double radius = minRadius + player.getRandom().nextDouble() * Math.max(1.0D, maxRadius - minRadius);
            int x = (int) Math.floor(field.x + Math.cos(angle) * radius);
            int z = (int) Math.floor(field.z + Math.sin(angle) * radius);
            BlockPos floor = findIceFieldFloor(level, x, baseY, z);
            if (floor != null) {
                return floor;
            }
        }
        return null;
    }

    private static BlockPos randomPirateFloorSquare(ServerPlayer player, ActivePirateGraveyard field, double minRadius, int halfSize, boolean avoidCenter) {
        ServerLevel level = player.serverLevel();
        int baseY = (int) Math.floor(field.y);
        int centerX = (int) Math.floor(field.x);
        int centerZ = (int) Math.floor(field.z);
        double minSq = minRadius * minRadius;
        for (int i = 0; i < 28; i++) {
            int dx = player.getRandom().nextInt(halfSize * 2 + 1) - halfSize;
            int dz = player.getRandom().nextInt(halfSize * 2 + 1) - halfSize;
            double distSq = dx * dx + dz * dz;
            if (distSq < minSq) {
                continue;
            }
            if (avoidCenter && Math.abs(dx) < 12 && Math.abs(dz) < 12 && player.getRandom().nextDouble() < 0.82D) {
                continue;
            }
            BlockPos floor = findIceFieldFloor(level, centerX + dx, baseY, centerZ + dz);
            if (floor != null) {
                return floor;
            }
        }
        return randomPirateFloor(player, field, minRadius, Math.max(minRadius + 1.0D, halfSize - 1.0D));
    }

    private static void addPirateBlocks(ServerPlayer player, ActivePirateGraveyard field, List<FakeFloorBlock> blocks) {
        if (blocks.isEmpty()) {
            return;
        }
        field.blocks.addAll(blocks);
        sendPirateBlocks(player.serverLevel(), field, blocks, false);
    }

    private static void addPirateBlock(List<FakeFloorBlock> blocks, Set<BlockPos> seen, BlockPos pos, BlockState state) {
        if (seen.add(pos)) {
            blocks.add(new FakeFloorBlock(pos, state));
        }
    }

    private static void sendPirateBlocks(ServerLevel level, ActivePirateGraveyard field, List<FakeFloorBlock> blocks, boolean restore) {
        double viewRadiusSq = 150.0D * 150.0D;
        for (ServerPlayer viewer : level.players()) {
            if (viewer.distanceToSqr(field.x, field.y, field.z) > viewRadiusSq) {
                continue;
            }
            for (FakeFloorBlock block : blocks) {
                viewer.connection.send(new ClientboundBlockUpdatePacket(block.pos, restore ? level.getBlockState(block.pos) : block.state));
            }
        }
    }

    private static void restorePirateBlocks(ServerLevel level, ActivePirateGraveyard field, int count) {
        int actual = Math.min(count, field.blocks.size());
        if (actual <= 0) {
            return;
        }
        ArrayList<FakeFloorBlock> restore = new ArrayList<>(field.blocks.subList(0, actual));
        sendPirateBlocks(level, field, restore, true);
        field.blocks.subList(0, actual).clear();
    }

    private static void endPirateGraveyard(ServerPlayer player, ActivePirateGraveyard field, boolean particles) {
        ServerLevel level = player.serverLevel();
        restorePirateBlocks(level, field, field.blocks.size());
        for (PirateSoulData data : field.souls) {
            Entity raw = level.getEntity(data.id);
            if (raw != null) {
                if (particles) {
                    level.sendParticles(ParticleTypes.SOUL, raw.getX(), raw.getY() + 1.0D, raw.getZ(), 26, 0.35D, 0.55D, 0.35D, 0.06D);
                }
                raw.discard();
            }
        }
        field.souls.clear();
        level.playSound(null, new BlockPos((int) field.x, (int) field.y, (int) field.z), SoundEvents.SOUL_ESCAPE, SoundSource.PLAYERS, 1.0F, 0.55F);
    }

    private static ItemStack pirateStack(String id, ItemStack fallback) {
        var item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(id));
        return item == null ? fallback.copy() : new ItemStack(item);
    }

    private static ItemStack pirateSoulHead(ServerPlayer player) {
        return switch (player.getRandom().nextInt(3)) {
            case 0 -> new ItemStack(Items.WITHER_SKELETON_SKULL);
            case 1 -> new ItemStack(Items.ZOMBIE_HEAD);
            default -> new ItemStack(Items.SKELETON_SKULL);
        };
    }

    private static void golemSlam(ServerPlayer player, LivingEntity target, double halfSize) {
        ServerLevel level = player.serverLevel();
        AABB area = new AABB(target.getX() - halfSize, target.getY() - 0.8D, target.getZ() - halfSize, target.getX() + halfSize, target.getY() + 2.4D, target.getZ() + halfSize);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity != player && entity.isAlive())) {
            entity.push(0.0D, 1.35D, 0.0D);
            entity.hurtMarked = true;
            entity.hurt(player.damageSources().playerAttack(player), TreeSkillDamage.GOLEM_SLAM);
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1, true, false));
            level.sendParticles(ParticleTypes.EXPLOSION, entity.getX(), entity.getY() + 0.15D, entity.getZ(), 4, 0.2D, 0.08D, 0.2D, 0.0D);
        }
        fakeFloorCircle(player, target.position(), halfSize + 0.9D, 160, List.of(Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState(), Blocks.COBBLED_DEEPSLATE.defaultBlockState()), 0.76D);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, target.getX(), target.getY() + 0.1D, target.getZ(), 42, halfSize * 0.45D, 0.12D, halfSize * 0.45D, 0.08D);
        level.playSound(null, target.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.25F, 0.65F);
    }

    private static void blazingLion(ServerPlayer player, LivingEntity target) {
        ServerLevel level = player.serverLevel();
        Vec3 look = player.getLookAngle().normalize();
        Vec3 start = player.position().add(0.0D, 1.0D, 0.0D);
        Set<UUID> hit = new HashSet<>();
        boolean fireGiant = has(player, "warrior_fire_giant_passive");
        int length = fireGiant ? 16 : 12;
        double spread = fireGiant ? 2.15D : 1.45D;
        fakeFloorPath(player, player.position(), look, length, fireGiant ? 3.0D : 2.0D, 160, fireGiant
                ? List.of(Blocks.MAGMA_BLOCK.defaultBlockState(), Blocks.NETHERRACK.defaultBlockState(), Blocks.SOUL_SAND.defaultBlockState(), Blocks.SOUL_SOIL.defaultBlockState(), Blocks.BLACKSTONE.defaultBlockState())
                : List.of(Blocks.MAGMA_BLOCK.defaultBlockState(), Blocks.NETHERRACK.defaultBlockState(), Blocks.BLACKSTONE.defaultBlockState()), fireGiant ? 0.76D : 0.66D);
        List<ActiveFireTrail> trail = fireGiant ? ACTIVE_BLAZING_LION_TRAILS.computeIfAbsent(player.getUUID(), id -> new ArrayList<>()) : null;
        for (int step = 1; step <= length; step++) {
            Vec3 center = start.add(look.scale(step));
            level.sendParticles(ParticleTypes.FLAME, center.x, center.y, center.z, 28, spread, 0.32D, spread, 0.10D);
            level.sendParticles(ParticleTypes.LAVA, center.x, center.y - 0.35D, center.z, fireGiant ? 10 : 5, 0.55D, 0.02D, 0.55D, 0.0D);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, center.x, center.y + 0.2D, center.z, fireGiant ? 18 : 10, 1.0D, 0.25D, 1.0D, 0.06D);
            if (fireGiant) {
                level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, center.x, center.y - 0.45D, center.z, 18, 1.7D, 0.05D, 1.7D, 0.03D);
                if (step % 2 == 0 && trail != null) {
                    trail.add(new ActiveFireTrail(center.x, center.y - 0.45D, center.z,
                            player.tickCount + CombatTreeRules.activeTicks("warrior_blazing_lion_passive"), player.tickCount));
                }
            }
            AABB area = new AABB(center.x - spread, center.y - 1.45D, center.z - spread, center.x + spread, center.y + 1.65D, center.z + spread);
            for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity != player && entity.isAlive() && !hit.contains(entity.getUUID()))) {
                hit.add(entity.getUUID());
                entity.setSecondsOnFire(fireGiant ? 16 : 12);
                entity.hurt(player.damageSources().playerAttack(player), fireGiant ? 22.0f : 14.0f);
                entity.push(look.x * (fireGiant ? 5.8D : 4.25D), fireGiant ? 1.05D : 0.8D, look.z * (fireGiant ? 5.8D : 4.25D));
                entity.hurtMarked = true;
                level.sendParticles(ParticleTypes.FLAME, entity.getX(), entity.getY() + entity.getBbHeight() * 0.5D, entity.getZ(), 52, 0.75D, 0.55D, 0.75D, 0.12D);
            }
        }
        level.playSound(null, player.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 1.25F, 1.25F);
        level.playSound(null, player.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 1.15F, 0.72F);
        level.playSound(null, target.blockPosition(), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.2F, 0.85F);
    }

    private static void tickBlazingLionTrails(ServerPlayer player) {
        List<ActiveFireTrail> trails = ACTIVE_BLAZING_LION_TRAILS.get(player.getUUID());
        if (trails == null || trails.isEmpty()) {
            return;
        }
        ServerLevel level = player.serverLevel();
        trails.removeIf(trail -> trail.endTick <= player.tickCount || !has(player, "warrior_blazing_lion_passive") || !has(player, "warrior_fire_giant_passive"));
        if (trails.isEmpty()) {
            ACTIVE_BLAZING_LION_TRAILS.remove(player.getUUID());
            return;
        }
        for (ActiveFireTrail trail : trails) {
            level.sendParticles(ParticleTypes.FLAME, trail.x, trail.y + 0.18D, trail.z, 16, 1.15D, 0.16D, 1.15D, 0.055D);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, trail.x, trail.y + 0.38D, trail.z, 6, 0.75D, 0.12D, 0.75D, 0.035D);
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, trail.x, trail.y + 0.08D, trail.z, 10, 1.0D, 0.06D, 1.0D, 0.02D);
            if (player.tickCount < trail.nextDamageTick) {
                continue;
            }
            trail.nextDamageTick = player.tickCount + 10;
            AABB burnArea = new AABB(trail.x - 2.0D, trail.y - 0.8D, trail.z - 2.0D, trail.x + 2.0D, trail.y + 2.0D, trail.z + 2.0D);
            for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, burnArea, entity -> entity != player && entity.isAlive() && !isDefenderRecruit(entity))) {
                entity.setSecondsOnFire(4);
                entity.hurt(player.damageSources().onFire(), 3.0F);
                entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 0, true, false));
                level.sendParticles(ParticleTypes.FLAME, entity.getX(), entity.getY() + entity.getBbHeight() * 0.45D, entity.getZ(), 10, 0.24D, 0.28D, 0.24D, 0.04D);
            }
        }
    }

    private static void startHeavenSplitter(ServerPlayer player, float damage) {
        Vec3 look = new Vec3(player.getLookAngle().x, 0.0D, player.getLookAngle().z);
        if (look.lengthSqr() < 0.001D) {
            look = Vec3.directionFromRotation(0.0F, player.getYRot());
        }
        look = look.normalize();
        Vec3 right = new Vec3(-look.z, 0.0D, look.x).normalize();
        Vec3 origin = player.position().add(0.0D, 0.45D, 0.0D);
        ACTIVE_HEAVEN_SPLITTERS.put(player.getUUID(), new double[] {
                origin.x, origin.y, origin.z,
                look.x, look.y, look.z,
                right.x, right.y, right.z,
                damage, player.tickCount
        });
        ACTIVE_HEAVEN_SPLITTER_HITS.put(player.getUUID(), new HashSet<>());
        player.push(0.0D, 0.85D, 0.0D);
        player.hurtMarked = true;
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 90, 0, true, false));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 30, 1, true, false));
        ServerLevel level = player.serverLevel();
        level.playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, 1.35F, 1.15F);
        level.playSound(null, player.blockPosition(), SoundEvents.TRIDENT_THUNDER, SoundSource.PLAYERS, 1.0F, 0.8F);
        sendRing(level, player.getX(), player.getY() + 0.2D, player.getZ(), 2.5D, ParticleTypes.CRIT, 48);
        fakeFloorPath(player, origin, look, 22.0D, 2.8D, 160, List.of(Blocks.COBBLED_DEEPSLATE.defaultBlockState(), Blocks.DEEPSLATE.defaultBlockState(), Blocks.BLACKSTONE.defaultBlockState(), Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState()), 0.72D);
        if (has(player, "warrior_blade_colossus_passive") && bladeColossusCount(player) > 0) {
            fakeFloorPath(player, origin, look, 22.0D, 0.9D, 160, List.of(Blocks.GOLD_BLOCK.defaultBlockState(), Blocks.IRON_BLOCK.defaultBlockState(), Blocks.RAW_GOLD_BLOCK.defaultBlockState()), 0.68D);
        }
    }

    private static void tickHeavenSplitter(ServerPlayer player) {
        double[] splitter = ACTIVE_HEAVEN_SPLITTERS.get(player.getUUID());
        if (splitter == null) {
            return;
        }
        int startTick = (int) splitter[10];
        if (!has(player, "warrior_heaven_splitter_passive") || player.tickCount > startTick + 44) {
            ACTIVE_HEAVEN_SPLITTERS.remove(player.getUUID());
            ACTIVE_HEAVEN_SPLITTER_HITS.remove(player.getUUID());
            return;
        }
        ServerLevel level = player.serverLevel();
        int age = player.tickCount - startTick;
        double forward = Math.min(22.0D, 0.7D + age * 0.55D);
        Vec3 origin = new Vec3(splitter[0], splitter[1], splitter[2]);
        Vec3 look = new Vec3(splitter[3], splitter[4], splitter[5]);
        Vec3 splitterRight = new Vec3(splitter[6], splitter[7], splitter[8]);
        float damage = (float) splitter[9];
        Set<UUID> hit = ACTIVE_HEAVEN_SPLITTER_HITS.computeIfAbsent(player.getUUID(), id -> new HashSet<>());
        Vec3 center = origin.add(look.scale(forward));
        Vec3 left = center.add(splitterRight.scale(-2.5D));
        Vec3 right = center.add(splitterRight.scale(2.5D));
        slashLine(level, left.add(0.0D, 0.15D, 0.0D), right.add(0.0D, 0.15D, 0.0D), ParticleTypes.SONIC_BOOM);
        slashLine(level, origin.add(look.scale(Math.max(0.0D, forward - 0.7D))).add(0.0D, 0.2D, 0.0D), center.add(0.0D, 0.2D, 0.0D), ParticleTypes.CRIT);
        boolean bladeLink = has(player, "warrior_blade_colossus_passive") && bladeColossusCount(player) > 0;
        if (bladeLink) {
            drawBladeColossusSplitterSword(level, look, splitterRight, center, age);
        }
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, center.x, center.y - 0.45D, center.z, 18, 2.25D, 0.04D, 2.25D, 0.04D);
        level.sendParticles(ParticleTypes.FLASH, center.x, center.y + 0.35D, center.z, age % 4 == 0 ? 1 : 0, 0.1D, 0.1D, 0.1D, 0.0D);
        if (age % 5 == 0) {
            level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0F, 0.65F + age * 0.015F);
        }
        AABB area = new AABB(center.x - 3.1D, center.y - 1.6D, center.z - 3.1D, center.x + 3.1D, center.y + 2.6D, center.z + 3.1D);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity != player && entity.isAlive() && !hit.contains(entity.getUUID()) && !isDefenderRecruit(entity))) {
            Vec3 rel = entity.position().subtract(origin);
            double f = rel.dot(look);
            double side = Math.abs(rel.dot(splitterRight));
            if (f < 0.0D || f > 22.5D || side > 2.8D) {
                continue;
            }
            hit.add(entity.getUUID());
            entity.hurt(player.damageSources().playerAttack(player), bladeLink ? damage * 1.35F : damage);
            entity.push(look.x * 1.7D, 1.55D, look.z * 1.7D);
            entity.hurtMarked = true;
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 2, true, false));
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, entity.getX(), entity.getY() + entity.getBbHeight() * 0.55D, entity.getZ(), 4, 0.25D, 0.22D, 0.25D, 0.02D);
            level.sendParticles(ParticleTypes.CRIT, entity.getX(), entity.getY() + entity.getBbHeight() * 0.55D, entity.getZ(), 34, 0.45D, 0.45D, 0.45D, 0.12D);
        }
    }

    private static void drawBladeColossusSplitterSword(ServerLevel level, Vec3 look, Vec3 splitterRight, Vec3 center, int age) {
        Vec3 bladeBase = center.subtract(look.scale(2.4D)).add(0.0D, 1.25D, 0.0D);
        Vec3 bladeTip = center.add(look.scale(4.8D)).add(0.0D, 1.25D, 0.0D);
        Vec3 guardLeft = bladeBase.add(splitterRight.scale(-2.4D));
        Vec3 guardRight = bladeBase.add(splitterRight.scale(2.4D));
        Vec3 coreLeft = bladeBase.add(splitterRight.scale(-0.45D));
        Vec3 coreRight = bladeBase.add(splitterRight.scale(0.45D));
        slashLine(level, bladeBase, bladeTip, ParticleTypes.END_ROD);
        slashLine(level, bladeBase.add(0.0D, 0.28D, 0.0D), bladeTip.add(0.0D, 0.28D, 0.0D), ParticleTypes.CRIT);
        slashLine(level, coreLeft, bladeTip, ParticleTypes.ENCHANT);
        slashLine(level, coreRight, bladeTip, ParticleTypes.ENCHANT);
        slashLine(level, guardLeft, guardRight, ParticleTypes.CRIT);
        level.sendParticles(ParticleTypes.FLASH, bladeTip.x, bladeTip.y, bladeTip.z, age % 3 == 0 ? 1 : 0, 0.08D, 0.08D, 0.08D, 0.0D);
        level.sendParticles(ParticleTypes.SONIC_BOOM, center.x, center.y + 1.15D, center.z, 1, 0.05D, 0.05D, 0.05D, 0.0D);
        level.sendParticles(ParticleTypes.END_ROD, center.x, center.y + 1.2D, center.z, 28, 2.4D, 0.16D, 2.4D, 0.035D);
        if (age % 8 == 0) {
            level.playSound(null, new net.minecraft.core.BlockPos((int) center.x, (int) center.y, (int) center.z), SoundEvents.TRIDENT_THROW, SoundSource.PLAYERS, 1.2F, 0.58F);
        }
    }

    private static void startGolemsVow(ServerPlayer player, LivingEntity target, float slamDamage, boolean golemHeart) {
        int duration = golemHeart ? 160 : 100;
        ACTIVE_GOLEM_VOWS.put(player.getUUID(), new ActiveGolemVow(target.getUUID(), target.getX(), target.getY(), target.getZ(), slamDamage, golemHeart, player.tickCount, player.tickCount + duration, player.tickCount));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration + 30, 255, true, false));
        player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, duration + 30, 255, true, false));
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, duration + 80, 0, true, false));
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration + 30, 255, true, false));
        ServerLevel level = player.serverLevel();
        Vec3 center = target.position();
        fakeFloorCircle(player, center, golemHeart ? 10.0D : 5.0D, 160, golemHeart
                ? List.of(Blocks.CRACKED_DEEPSLATE_BRICKS.defaultBlockState(), Blocks.DEEPSLATE_BRICKS.defaultBlockState(), Blocks.BLACKSTONE.defaultBlockState(), Blocks.GLOWSTONE.defaultBlockState())
                : List.of(Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), Blocks.COBBLED_DEEPSLATE.defaultBlockState(), Blocks.STONE.defaultBlockState()), golemHeart ? 0.34D : 0.62D);
        if (golemHeart) {
            fakeFloorStar(player, center, 10.0D, 1.2D, 160, List.of(Blocks.GLOWSTONE.defaultBlockState(), Blocks.BLACKSTONE.defaultBlockState(), Blocks.DEEPSLATE_TILES.defaultBlockState()));
        }
        level.playSound(null, target.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.35F, golemHeart ? 0.55F : 0.75F);
        level.playSound(null, target.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.PLAYERS, 1.4F, 0.55F);
    }

    private static void tickGolemsVow(ServerPlayer player) {
        ActiveGolemVow vow = ACTIVE_GOLEM_VOWS.get(player.getUUID());
        if (vow == null) {
            return;
        }
        if (!has(player, "warrior_golems_vow_passive")) {
            ACTIVE_GOLEM_VOWS.remove(player.getUUID());
            return;
        }
        ServerLevel level = player.serverLevel();
        Entity raw = level.getEntity(vow.target);
        if (raw instanceof LivingEntity target && target.isAlive()) {
            vow.x = target.getX();
            vow.y = target.getY();
            vow.z = target.getZ();
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 12, 255, true, false));
        }
        double radius = vow.golemHeart ? 10.0D : 5.0D;
        Vec3 center = new Vec3(vow.x, vow.y + 0.2D, vow.z);
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 12, 255, true, false));
        player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 12, 255, true, false));
        pullEnemiesTo(level, player, center, radius, vow.golemHeart ? 0.68D : 0.52D);
        if (vow.golemHeart) {
            drawStar(level, center.add(0.0D, 1.45D, 0.0D), 10.0D, ParticleTypes.END_ROD);
            drawStar(level, center.add(0.0D, 0.45D, 0.0D), 7.2D, ParticleTypes.ELECTRIC_SPARK);
            sendRing(level, center.x, center.y + 0.18D, center.z, 10.0D, ParticleTypes.REVERSE_PORTAL, 112);
            level.sendParticles(ParticleTypes.END_ROD, center.x, center.y + 1.6D, center.z, 46, 7.5D, 0.28D, 7.5D, 0.05D);
            if (player.tickCount <= vow.startTick + 64 && player.tickCount >= vow.nextBlinkTick) {
                vow.nextBlinkTick = player.tickCount + 8;
                int point = ((player.tickCount - vow.startTick) / 8) % 5;
                Vec3 star = starPoint(center, 9.2D, point);
                slashLine(level, star.add(0.0D, 0.35D, 0.0D), center.add(0.0D, 2.15D, 0.0D), ParticleTypes.REVERSE_PORTAL);
                level.sendParticles(ParticleTypes.FLASH, star.x, center.y + 1.2D, star.z, 1, 0.04D, 0.04D, 0.04D, 0.0D);
                level.playSound(null, player.blockPosition(), SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.PLAYERS, 0.75F, 0.75F + point * 0.05F);
            }
            movePlayerToward(player, center.add(0.0D, 6.0D, 0.0D), 0.22D);
            if ((player.tickCount - vow.startTick) % 20 == 0) {
                level.playSound(null, player.blockPosition(), SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.PLAYERS, 1.25F, 0.65F);
            }
        } else {
            sendRing(level, center.x, center.y + 0.05D, center.z, radius, ParticleTypes.CAMPFIRE_COSY_SMOKE, 36);
            level.sendParticles(ParticleTypes.SOUL, center.x, center.y + 0.85D, center.z, 34, radius * 0.35D, 0.65D, radius * 0.35D, 0.08D);
            movePlayerToward(player, center.add(0.0D, 4.2D, 0.0D), 0.18D);
            if ((player.tickCount - vow.startTick) % 20 == 0) {
                level.playSound(null, player.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS, 1.0F, 0.6F);
            }
        }
        if (player.tickCount < vow.endTick) {
            return;
        }
        finishGolemsVow(player, vow);
    }

    private static void finishGolemsVow(ServerPlayer player, ActiveGolemVow vow) {
        ACTIVE_GOLEM_VOWS.remove(player.getUUID());
        ServerLevel level = player.serverLevel();
        Vec3 center = new Vec3(vow.x, vow.y, vow.z);
        double radius = vow.golemHeart ? 10.0D : 5.0D;
        player.teleportTo(center.x, center.y + 0.05D, center.z);
        level.sendParticles(ParticleTypes.FLASH, center.x, center.y + 1.0D, center.z, vow.golemHeart ? 14 : 6, 0.18D, 0.18D, 0.18D, 0.0D);
        level.sendParticles(ParticleTypes.EXPLOSION, center.x, center.y + 0.35D, center.z, vow.golemHeart ? 42 : 18, radius * 0.34D, 0.65D, radius * 0.34D, 0.0D);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, center.x, center.y + 0.2D, center.z, vow.golemHeart ? 240 : 120, radius * 0.72D, 0.55D, radius * 0.72D, 0.16D);
        level.sendParticles(ParticleTypes.SONIC_BOOM, center.x, center.y + 0.8D, center.z, vow.golemHeart ? 8 : 3, radius * 0.16D, 0.12D, radius * 0.16D, 0.0D);
        sendRing(level, center.x, center.y + 0.15D, center.z, radius, vow.golemHeart ? ParticleTypes.END_ROD : ParticleTypes.CAMPFIRE_COSY_SMOKE, vow.golemHeart ? 180 : 80);
        level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, vow.golemHeart ? 2.0F : 1.45F, 0.45F);
        level.playSound(null, player.blockPosition(), SoundEvents.WARDEN_SONIC_BOOM, SoundSource.PLAYERS, vow.golemHeart ? 1.55F : 1.0F, 0.55F);
        AABB area = new AABB(center.x - radius, center.y - 1.5D, center.z - radius, center.x + radius, center.y + 3.0D, center.z + radius);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity != player && entity.isAlive() && !isDefenderRecruit(entity))) {
            entity.hurt(player.damageSources().magic(), vow.damage);
            Vec3 away = entity.position().subtract(center);
            if (away.horizontalDistanceSqr() < 0.01D) {
                away = new Vec3(player.getRandom().nextDouble() - 0.5D, 0.0D, player.getRandom().nextDouble() - 0.5D);
            }
            away = new Vec3(away.x, 0.0D, away.z).normalize();
            double force = vow.golemHeart ? 8.0D : 3.4D;
            entity.push(away.x * force, vow.golemHeart ? 1.75D : 0.95D, away.z * force);
            entity.hurtMarked = true;
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, vow.golemHeart ? 3 : 1, true, false));
        }
        selfTrigger(player, vow.golemHeart ? "Golem's Vow: Star Collapse" : "Golem's Vow Slam", ParticleTypes.EXPLOSION, vow.golemHeart ? 70 : 38, vow.golemHeart ? SoundEvents.WARDEN_SONIC_BOOM : SoundEvents.ANVIL_LAND, 0);
    }

    private static void pullEnemiesTo(ServerLevel level, ServerPlayer player, Vec3 center, double radius, double strength) {
        AABB area = new AABB(center.x - radius, center.y - 1.4D, center.z - radius, center.x + radius, center.y + 3.4D, center.z + radius);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity != player && entity.isAlive() && !isDefenderRecruit(entity))) {
            Vec3 toCenter = center.subtract(entity.position());
            double horizontal = Math.max(0.15D, Math.sqrt(toCenter.x * toCenter.x + toCenter.z * toCenter.z));
            Vec3 pull = new Vec3(toCenter.x / horizontal * strength, 0.0D, toCenter.z / horizontal * strength);
            entity.setDeltaMovement(entity.getDeltaMovement().scale(0.35D).add(pull));
            entity.push(pull.x, 0.0D, pull.z);
            entity.hurtMarked = true;
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 16, 4, true, false));
            if (player.tickCount % 5 == 0) {
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, entity.getX(), entity.getY() + entity.getBbHeight() * 0.5D, entity.getZ(), 14, 0.28D, 0.4D, 0.28D, 0.10D);
            }
        }
    }

    private static void movePlayerToward(ServerPlayer player, Vec3 target, double maxStep) {
        Vec3 current = player.position();
        Vec3 delta = target.subtract(current);
        double distance = delta.length();
        if (distance <= 0.04D) {
            player.setDeltaMovement(Vec3.ZERO);
            return;
        }
        Vec3 step = delta.normalize().scale(Math.min(maxStep, distance));
        player.teleportTo(current.x + step.x, current.y + step.y, current.z + step.z);
        player.setDeltaMovement(Vec3.ZERO);
        player.hurtMarked = true;
    }

    private static Vec3 starPoint(Vec3 center, double radius, int point) {
        double angle = -Math.PI / 2.0D + point * Math.PI * 2.0D / 5.0D;
        return new Vec3(center.x + Math.cos(angle) * radius, center.y, center.z + Math.sin(angle) * radius);
    }

    private static void drawStar(ServerLevel level, Vec3 center, double radius, ParticleOptions particle) {
        int[] order = new int[] {0, 2, 4, 1, 3, 0};
        for (int i = 0; i < order.length - 1; i++) {
            slashLine(level, starPoint(center, radius, order[i]), starPoint(center, radius, order[i + 1]), particle);
        }
    }

    private static void startGeneralQuake(ServerPlayer player, LivingEntity target, float tickDamage) {
        ACTIVE_GENERAL_QUAKES.put(player.getUUID(), new ActiveQuake(target.getX(), target.getY(), target.getZ(),
                tickDamage, player.tickCount + CombatTreeRules.activeTicks("warrior_general_quake_passive"), player.tickCount));
        fakeFloorCircle(player, target.position(), 6.0D, 160, List.of(Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), Blocks.COARSE_DIRT.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState(), Blocks.GRAVEL.defaultBlockState()), 0.68D);
        player.serverLevel().playSound(null, target.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 1.5F, 0.55F);
        player.serverLevel().playSound(null, target.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 1.2F, 0.7F);
    }

    private static void tickGeneralQuake(ServerPlayer player) {
        ActiveQuake quake = ACTIVE_GENERAL_QUAKES.get(player.getUUID());
        if (quake == null) {
            return;
        }
        if (player.tickCount > quake.endTick || !has(player, "warrior_general_quake_passive")) {
            ACTIVE_GENERAL_QUAKES.remove(player.getUUID());
            return;
        }
        ServerLevel level = player.serverLevel();
        if (player.tickCount % 2 == 0) {
            sendRing(level, quake.x, quake.y + 0.08D, quake.z, 6.0D, ParticleTypes.CAMPFIRE_COSY_SMOKE, 42);
            level.sendParticles(ParticleTypes.ASH, quake.x, quake.y + 0.45D, quake.z, 32, 5.8D, 0.12D, 5.8D, 0.05D);
        }
        if (player.tickCount < quake.nextDamageTick) {
            return;
        }
        quake.nextDamageTick = player.tickCount + 10;
        AABB area = new AABB(quake.x - 6.0D, quake.y - 1.5D, quake.z - 6.0D, quake.x + 6.0D, quake.y + 3.0D, quake.z + 6.0D);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity != player && entity.isAlive() && !isDefenderRecruit(entity))) {
            entity.hurt(player.damageSources().magic(), quake.damage);
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 255, true, false));
            entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 50, 1, true, false));
            level.sendParticles(ParticleTypes.EXPLOSION, entity.getX(), entity.getY() + 0.15D, entity.getZ(), 2, 0.1D, 0.08D, 0.1D, 0.0D);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.75F, 0.55F);
    }

    private static void startMusouNoHitotachi(ServerPlayer player, LivingEntity target) {
        UUID pike = spawnMusouPike(player);
        ACTIVE_MUSOU.put(player.getUUID(), new ActiveMusou(target.getUUID(), pike, player.tickCount, player.tickCount + 240, player.tickCount));
        player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 245, 1, true, false));
        player.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 300, 0, true, false));
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 250, 255, true, false));
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 250, 255, true, false));
        target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 250, 0, true, false));
        ServerLevel level = player.serverLevel();
        fakeFloorCircle(player, target.position(), 4.2D, 160, List.of(Blocks.OBSIDIAN.defaultBlockState(), Blocks.BLACKSTONE.defaultBlockState(), Blocks.BLUE_CONCRETE.defaultBlockState(), Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState()), 0.72D);
        sendRing(level, target.getX(), target.getY() + 0.1D, target.getZ(), 4.0D, ParticleTypes.ELECTRIC_SPARK, 112);
        sendRing(level, target.getX(), target.getY() + 1.35D, target.getZ(), 3.8D, ParticleTypes.END_ROD, 84);
        level.playSound(null, player.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 1.4F, 0.75F);
        level.playSound(null, target.blockPosition(), SoundEvents.TRIDENT_THUNDER, SoundSource.PLAYERS, 1.6F, 1.0F);
    }

    private static void tickMusouNoHitotachi(ServerPlayer player) {
        ActiveMusou musou = ACTIVE_MUSOU.get(player.getUUID());
        if (musou == null) {
            return;
        }
        Entity raw = player.serverLevel().getEntity(musou.target);
        if (!(raw instanceof LivingEntity target) || !target.isAlive()) {
            discardMusouPike(player.serverLevel(), musou);
            ACTIVE_MUSOU.remove(player.getUUID());
            return;
        }
        ServerLevel level = player.serverLevel();
        player.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 8, 1, true, false));
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 12, 255, true, false));
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 12, 255, true, false));
        target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 16, 0, true, false));
        int age = player.tickCount - musou.startTick;
        if (age < 100) {
            player.setDeltaMovement(player.getDeltaMovement().add(0.0D, 0.017D, 0.0D));
            player.hurtMarked = true;
        } else {
            if (!musou.locked) {
                musou.locked = true;
                musou.holdX = player.getX();
                musou.holdY = player.getY();
                musou.holdZ = player.getZ();
                selfTrigger(player, "Musou Sky Lock", ParticleTypes.ELECTRIC_SPARK, 38, SoundEvents.BEACON_ACTIVATE, 0);
            }
            player.teleportTo(musou.holdX, musou.holdY, musou.holdZ);
            player.setDeltaMovement(0.0D, 0.0D, 0.0D);
            player.hurtMarked = true;
        }
        pushMusouDuelField(player, target);
        Vec3 targetPoint = target.position().add(0.0D, target.getBbHeight() * 0.62D, 0.0D);
        Vec3 flatLook = new Vec3(player.getLookAngle().x, 0.0D, player.getLookAngle().z);
        if (flatLook.lengthSqr() < 0.001D) {
            flatLook = target.position().subtract(player.position());
        }
        if (flatLook.lengthSqr() < 0.001D) {
            flatLook = new Vec3(0.0D, 0.0D, 1.0D);
        }
        flatLook = flatLook.normalize();
        Vec3 portal = player.position().subtract(flatLook.scale(2.8D)).add(0.0D, 3.25D + Math.min(age, 150) * 0.01D, 0.0D);
        double portalRadius = Math.min(3.4D, 0.7D + age * 0.018D);
        sendVerticalRing(level, portal, flatLook, portalRadius, ParticleTypes.PORTAL, 80);
        sendVerticalRing(level, portal.add(0.0D, Math.sin(age * 0.18D) * 0.08D, 0.0D), flatLook, portalRadius * 0.68D, ParticleTypes.ELECTRIC_SPARK, 44);
        Vec3 aim = targetPoint.subtract(portal);
        if (aim.lengthSqr() < 0.001D) {
            aim = flatLook;
        }
        aim = aim.normalize();
        Vec3 tip;
        Vec3 tail;
        if (age < 90) {
            double t = age / 90.0D;
            double length = 1.0D + t * 9.5D;
            tail = portal.subtract(aim.scale(0.8D));
            tip = portal.add(aim.scale(length));
        } else if (age < 170) {
            double t = (age - 90) / 80.0D;
            double back = 2.0D + t * 5.2D;
            tip = targetPoint.subtract(aim.scale(8.5D + back));
            tail = tip.subtract(aim.scale(10.8D));
            if (age % 20 == 0) {
                level.playSound(null, player.blockPosition(), SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.PLAYERS, 0.9F, 0.58F + (float) t * 0.45F);
            }
        } else {
            double t = Math.min(1.0D, (age - 170) / 70.0D);
            Vec3 startTip = targetPoint.subtract(aim.scale(14.0D));
            Vec3 endTip = targetPoint.add(aim.scale(0.9D));
            tip = startTip.lerp(endTip, t * t);
            tail = tip.subtract(aim.scale(11.5D));
        }
        drawMusouPike(level, tail, tip, age);
        updateMusouPikeVisual(level, musou, tail, tip, age);
        slashLine(level, player.position().add(0.0D, player.getBbHeight() * 0.65D, 0.0D), targetPoint, ParticleTypes.END_ROD);
        level.sendParticles(ParticleTypes.DRAGON_BREATH, target.getX(), target.getY() + target.getBbHeight() * 0.7D, target.getZ(), 28, 1.25D, 0.8D, 1.25D, 0.07D);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, player.getX(), player.getY() + 1.1D, player.getZ(), 18, 0.55D, 0.7D, 0.55D, 0.12D);
        if (player.tickCount >= musou.nextTimeFlip) {
            musou.nextTimeFlip = player.tickCount + 16;
            long day = level.getDayTime() % 24000L;
            level.setDayTime(day >= 13000L ? 1000L : 13000L);
            if (age >= 35) {
                callLightning(player, target);
            }
            level.playSound(null, target.blockPosition(), SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 1.25F, 0.85F + player.getRandom().nextFloat() * 0.35F);
        }
        if (player.tickCount < musou.endTick) {
            return;
        }
        for (int i = 0; i < 7; i++) {
            double angle = Math.PI * 2.0D * i / 7.0D;
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
            if (bolt != null) {
                double radius = i < 3 ? 0.0D : 3.0D;
                bolt.moveTo(target.getX() + Math.cos(angle) * radius, target.getY(), target.getZ() + Math.sin(angle) * radius);
                bolt.setCause(player);
                level.addFreshEntity(bolt);
            }
        }
        level.sendParticles(ParticleTypes.FLASH, target.getX(), target.getY() + 1.0D, target.getZ(), 4, 0.08D, 0.08D, 0.08D, 0.0D);
        level.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY() + target.getBbHeight() * 0.65D, target.getZ(), 90, 5.5D, 2.2D, 5.5D, 0.12D);
        slashLine(level, player.position().add(0.0D, 4.5D, 0.0D), target.position().add(0.0D, target.getBbHeight() * 0.62D, 0.0D), ParticleTypes.FLASH);
        target.hurt(player.damageSources().playerAttack(player), TreeSkillDamage.MUSOU);
        selfTrigger(player, "Secret Technique: Final Cut", ParticleTypes.FLASH, 64, SoundEvents.PLAYER_ATTACK_SWEEP, 0);
        discardMusouPike(level, musou);
        ACTIVE_MUSOU.remove(player.getUUID());
    }

    private static void startFireWorkShow(ServerPlayer player, LivingEntity target, float shellDamage) {
        ACTIVE_FIREWORK_SHOWS.put(player.getUUID(), new ActiveFireworkShow(target.getUUID(), shellDamage, 44, player.tickCount + 2, player.tickCount + 170));
        target.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 160, 0, true, false));
        target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 180, 0, true, false));
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 170, 3, true, false));
        ServerLevel level = player.serverLevel();
        level.playSound(null, target.blockPosition(), SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, 1.35F, 0.75F);
        level.playSound(null, target.blockPosition(), SoundEvents.NOTE_BLOCK_CHIME.get(), SoundSource.PLAYERS, 1.1F, 1.6F);
    }

    private static void tickFireWorkShow(ServerPlayer player) {
        ActiveFireworkShow show = ACTIVE_FIREWORK_SHOWS.get(player.getUUID());
        if (show == null) {
            return;
        }
        Entity raw = player.serverLevel().getEntity(show.target);
        if (!(raw instanceof LivingEntity target) || !target.isAlive() || !has(player, "archer_fire_work_show_passive")) {
            ACTIVE_FIREWORK_SHOWS.remove(player.getUUID());
            return;
        }
        ServerLevel level = player.serverLevel();
        target.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 12, 0, true, false));
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 12, 3, true, false));
        level.sendParticles(ParticleTypes.FIREWORK, target.getX(), target.getY() + target.getBbHeight() * 0.8D, target.getZ(), 8, 0.9D, 0.75D, 0.9D, 0.04D);
        if (player.tickCount >= show.nextShellTick && show.shellsLeft > 0) {
            show.nextShellTick = player.tickCount + 4;
            show.shellsLeft--;
            double angle = player.getRandom().nextDouble() * Math.PI * 2.0D;
            double height = -0.8D + player.getRandom().nextDouble() * 3.4D;
            double radius = 2.2D + player.getRandom().nextDouble() * 2.2D;
            Vec3 from = new Vec3(target.getX() + Math.cos(angle) * radius, target.getY() + target.getBbHeight() * 0.55D + height, target.getZ() + Math.sin(angle) * radius);
            Vec3 to = target.position().add(0.0D, target.getBbHeight() * 0.65D, 0.0D);
            slashLine(level, from, to, ParticleTypes.FIREWORK);
            level.sendParticles(ParticleTypes.EXPLOSION, to.x, to.y, to.z, 3, 0.22D, 0.22D, 0.22D, 0.0D);
            level.sendParticles(ParticleTypes.FLAME, to.x, to.y, to.z, 22, 0.45D, 0.45D, 0.45D, 0.08D);
            level.playSound(null, target.blockPosition(), SoundEvents.FIREWORK_ROCKET_BLAST, SoundSource.PLAYERS, 1.15F, 0.85F + player.getRandom().nextFloat() * 0.55F);
            target.hurt(player.damageSources().magic(), show.damage);
        }
        if (show.shellsLeft <= 0 || player.tickCount >= show.endTick) {
            ACTIVE_FIREWORK_SHOWS.remove(player.getUUID());
            target.removeEffect(MobEffects.LEVITATION);
            target.setDeltaMovement(target.getDeltaMovement().x, -2.0D, target.getDeltaMovement().z);
            target.hurtMarked = true;
            level.sendParticles(ParticleTypes.FLASH, target.getX(), target.getY() + target.getBbHeight() * 0.6D, target.getZ(), 2, 0.05D, 0.05D, 0.05D, 0.0D);
            level.playSound(null, target.blockPosition(), SoundEvents.FIREWORK_ROCKET_LARGE_BLAST, SoundSource.PLAYERS, 1.35F, 0.65F);
            selfTrigger(player, "Fire Work Drop", ParticleTypes.FIREWORK, 34, SoundEvents.ARROW_HIT_PLAYER, 0);
        }
    }

    private static void startPirateArmada(ServerPlayer player, LivingEntity target, float shellDamage) {
        ACTIVE_PIRATE_BARRAGES.put(player.getUUID(), new ActiveBarrage(target.getUUID(), shellDamage, 12, player.tickCount + 8));
        target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 140, 0, true, false));
        player.serverLevel().playSound(null, target.blockPosition(), SoundEvents.RAVAGER_ROAR, SoundSource.PLAYERS, 1.35F, 0.75F);
        player.serverLevel().playSound(null, target.blockPosition(), SoundEvents.TNT_PRIMED, SoundSource.PLAYERS, 1.2F, 0.85F);
    }

    private static void tickPirateArmada(ServerPlayer player) {
        ActiveBarrage barrage = ACTIVE_PIRATE_BARRAGES.get(player.getUUID());
        if (barrage == null) {
            return;
        }
        Entity raw = player.serverLevel().getEntity(barrage.target);
        if (!(raw instanceof LivingEntity target) || !target.isAlive() || !has(player, "rogue_pirate_armada_passive")) {
            ACTIVE_PIRATE_BARRAGES.remove(player.getUUID());
            return;
        }
        ServerLevel level = player.serverLevel();
        level.sendParticles(ParticleTypes.SMOKE, target.getX(), target.getY() + target.getBbHeight() + 0.6D, target.getZ(), 12, 0.35D, 0.2D, 0.35D, 0.03D);
        if (player.tickCount < barrage.nextShellTick) {
            return;
        }
        barrage.nextShellTick = player.tickCount + 6;
        barrage.shellsLeft--;
        Vec3 impact = target.position().add((player.getRandom().nextDouble() - 0.5D) * 2.8D, 0.15D, (player.getRandom().nextDouble() - 0.5D) * 2.8D);
        level.sendParticles(ParticleTypes.FLAME, impact.x, impact.y + 0.2D, impact.z, 46, 1.4D, 0.55D, 1.4D, 0.12D);
        level.sendParticles(ParticleTypes.EXPLOSION, impact.x, impact.y + 0.2D, impact.z, 5, 0.35D, 0.18D, 0.35D, 0.0D);
        level.playSound(null, target.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.35F, 0.7F + player.getRandom().nextFloat() * 0.35F);
        AABB area = target.getBoundingBox().inflate(4.0D);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity != player && entity.isAlive() && !isDefenderRecruit(entity))) {
            entity.hurt(player.damageSources().magic(), barrage.damage);
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 35, 2, true, false));
            knockbackTarget(player, entity, 1.6D);
        }
        if (barrage.shellsLeft <= 0) {
            ACTIVE_PIRATE_BARRAGES.remove(player.getUUID());
        }
    }

    private static void callLightning(ServerPlayer player, LivingEntity target) {
        if (!(target.getCommandSenderWorld() instanceof ServerLevel level)) {
            return;
        }
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt == null) {
            return;
        }
        reactionElement(player, target, "lightning", Math.max(1.0F, (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE)), 140, 1.0F, "Lightning Strike");
        bolt.moveTo(target.getX(), target.getY(), target.getZ());
        bolt.setCause(player);
        level.addFreshEntity(bolt);
    }

    private static void blinkSideways(ServerPlayer defender) {
        double side = defender.getRandom().nextBoolean() ? 90.0D : -90.0D;
        double angle = Math.toRadians(defender.getYRot() + side);
        double dx = -Math.sin(angle) * 3.0D;
        double dz = Math.cos(angle) * 3.0D;
        defender.teleportTo(defender.getX() + dx, defender.getY(), defender.getZ() + dz);
    }

    private static void duplicateThrownWeapon(ServerPlayer player, LivingEntity target, String sig) {
        ItemStack copy = ItemStack.EMPTY;
        if (sig.contains("trident")) {
            copy = new ItemStack(Items.TRIDENT);
        } else if (sig.contains("snowball")) {
            copy = new ItemStack(Items.SNOWBALL);
        } else if (sig.contains("egg")) {
            copy = new ItemStack(Items.EGG);
        }
        if (!copy.isEmpty()) {
            target.spawnAtLocation(copy);
            selfTrigger(player, "Thrown Weapon Duplicated", ParticleTypes.CRIT, 10, SoundEvents.ITEM_PICKUP, 10);
        }
    }

    private static void refundArrow(ServerPlayer player) {
        ItemStack stack = new ItemStack(Items.ARROW);
        if (!player.getInventory().add(stack)) {
            player.drop(stack, false);
        }
    }

    private static void grantRandomArcherBuff(ServerPlayer player) {
        switch (player.getRandom().nextInt(6)) {
            case 0 -> player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 60, 0, true, false));
            case 1 -> player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 1, true, false));
            case 2 -> player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 0, true, false));
            case 3 -> player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 0, true, false));
            case 4 -> player.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 60, 0, true, false));
            default -> player.addEffect(new MobEffectInstance(MobEffects.LUCK, 60, 1, true, false));
        }
    }

    private static void rememberRogueFinisherDamage(ServerPlayer player, LivingEntity target, float damage) {
        if (!hasAny(player, "rogue_tiger_claw_passive", "rogue_execution_chain_passive")) {
            return;
        }
        CompoundTag tag = player.getPersistentData();
        tag.putUUID("CSTRogueLastTarget", target.getUUID());
        tag.putFloat("CSTRogueLastDamage", damage);
    }

    private static void tigerClawFinisher(ServerPlayer player, LivingEntity killed) {
        CompoundTag tag = player.getPersistentData();
        float finisherDamage = tag.hasUUID("CSTRogueLastTarget") && tag.getUUID("CSTRogueLastTarget").equals(killed.getUUID())
                ? tag.getFloat("CSTRogueLastDamage")
                : Math.max(4.0f, killed.getMaxHealth() * 0.25f);
        float clawDamage = Math.max(1.0f, finisherDamage * 0.75f);
        boolean thunderLink = has(player, "rogue_thunder_bite_passive");
        AABB area = killed.getBoundingBox().inflate(2.0D);
        var echoTargets = new ArrayList<LivingEntity>(12);
        player.serverLevel().getEntities(net.minecraft.world.level.entity.EntityTypeTest.forClass(LivingEntity.class), area,
                entity -> entity != killed && entity.isAlive() && isPveEnemy(entity), echoTargets, 12);
        for (LivingEntity entity : echoTargets) {
            entity.hurt(player.damageSources().playerAttack(player), clawDamage);
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1, true, false));
            if (thunderLink) {
                callLightning(player, entity);
                entity.hurt(player.damageSources().magic(), Math.max(2.0F, clawDamage * 0.35F));
            }
        }
        trigger(player, killed, thunderLink ? "Thunder Tiger Claw" : "Tiger Claw " + Math.round(clawDamage) + " Area", thunderLink ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.SWEEP_ATTACK, thunderLink ? 48 : 34, thunderLink ? SoundEvents.TRIDENT_THUNDER : SoundEvents.PLAYER_ATTACK_SWEEP, 0);
    }

    private static void startKillAllAtOnce(ServerPlayer player, LivingEntity first, float damage, int maxTargets, boolean timeStopStyle) {
        KillAllChain chain = new KillAllChain(first.getUUID(), damage, player.tickCount + (timeStopStyle ? 16 : 4), maxTargets, timeStopStyle);
        chain.hit.add(first.getUUID());
        ACTIVE_KILL_ALL.put(player.getUUID(), chain);
        player.getPersistentData().putBoolean("CSTKillAllChain", true);
        player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 20, 0, true, false));
        player.serverLevel().playSound(null, player.blockPosition(), timeStopStyle ? SoundEvents.ILLUSIONER_CAST_SPELL : SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.1F, timeStopStyle ? 0.65F : 1.55F);
    }

    private static void tickKillAllAtOnce(ServerPlayer player) {
        KillAllChain chain = ACTIVE_KILL_ALL.get(player.getUUID());
        if (chain == null) {
            return;
        }
        Entity raw = player.serverLevel().getEntity(chain.target);
        if (!(raw instanceof LivingEntity target) || !target.isAlive()) {
            LivingEntity next = randomKillAllTarget(player, player, 8.0D, chain.target);
            if (next == null) {
                finishKillAllAtOnce(player, null, chain);
                return;
            }
            chain.hit.add(next.getUUID());
            chain.target = next.getUUID();
            chain.phase = 0;
            chain.phaseEnd = player.tickCount + (chain.timeStopStyle ? 16 : 4);
            return;
        }
        player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 16, 0, true, false));
        Vec3 from = player.position().add(0.0D, player.getBbHeight() * 0.5D, 0.0D);
        Vec3 to = target.position().add(0.0D, target.getBbHeight() * 0.55D, 0.0D);
        slashLine(player.serverLevel(), from, to, chain.phase == 0 ? ParticleTypes.REVERSE_PORTAL : ParticleTypes.SWEEP_ATTACK);
        if (chain.phase == 0) {
            int blinkTicks = chain.timeStopStyle ? 16 : 4;
            double progress = Math.max(0.08D, Math.min(1.0D, (blinkTicks - (chain.phaseEnd - player.tickCount)) / (double) blinkTicks));
            Vec3 next = from.add(to.subtract(from).scale(progress));
            player.teleportTo(next.x, Math.max(target.getY(), next.y - player.getBbHeight() * 0.5D), next.z);
            if (player.tickCount >= chain.phaseEnd) {
                player.teleportTo(target.getX() - player.getLookAngle().x * 0.75D, target.getY(), target.getZ() - player.getLookAngle().z * 0.75D);
                chain.phase = 1;
                chain.phaseEnd = player.tickCount + (chain.timeStopStyle ? 12 : 2);
                player.serverLevel().playSound(null, target.blockPosition(), chain.timeStopStyle ? SoundEvents.AMETHYST_BLOCK_CHIME : SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.25F, chain.timeStopStyle ? 0.65F : 1.65F);
            }
            return;
        }
        slashParticles(player, target, chain.timeStopStyle ? ParticleTypes.REVERSE_PORTAL : ParticleTypes.CRIT, 12);
        if (player.tickCount < chain.phaseEnd) {
            return;
        }
        slashParticles(player, target, ParticleTypes.SWEEP_ATTACK, 52);
        target.hurt(player.damageSources().playerAttack(player), chain.damage);
        if (chain.timeStopStyle) {
            applyStackingBleed(player, target, "Time Freeze Bleed", false);
        }
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 35, 3, true, false));
        player.serverLevel().playSound(null, target.blockPosition(), chain.timeStopStyle ? SoundEvents.WARDEN_SONIC_BOOM : SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.25F, chain.timeStopStyle ? 1.75F : 1.35F + chain.count * 0.04F);
        chain.count++;
        if (chain.count >= chain.maxTargets) {
            finishKillAllAtOnce(player, target, chain);
            return;
        }
        LivingEntity next = randomKillAllTarget(target, player, 8.0D, target.getUUID());
        if (next == null) {
            finishKillAllAtOnce(player, target, chain);
            return;
        }
        chain.hit.add(next.getUUID());
        chain.target = next.getUUID();
        chain.phase = 0;
        chain.phaseEnd = player.tickCount + (chain.timeStopStyle ? 16 : 4);
        player.serverLevel().playSound(null, player.blockPosition(), chain.timeStopStyle ? SoundEvents.AMETHYST_BLOCK_RESONATE : SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.1F, chain.timeStopStyle ? 0.75F : 1.55F);
    }

    private static LivingEntity randomKillAllTarget(LivingEntity from, ServerPlayer player, double radius, UUID avoid) {
        ArrayList<LivingEntity> candidates = new ArrayList<>();
        AABB area = from.getBoundingBox().inflate(radius);
        for (LivingEntity entity : player.serverLevel().getEntitiesOfClass(LivingEntity.class, area, entity -> entity.isAlive() && entity != player && isPveEnemy(entity))) {
            if (avoid != null && entity.getUUID().equals(avoid)) {
                continue;
            }
            candidates.add(entity);
        }
        if (candidates.isEmpty() && avoid != null) {
            Entity raw = player.serverLevel().getEntity(avoid);
            if (raw instanceof LivingEntity target && target.isAlive() && target != player && isPveEnemy(target) && target.distanceToSqr(from) <= radius * radius) {
                candidates.add(target);
            }
        }
        if (candidates.isEmpty()) {
            return null;
        }
        return candidates.get(player.getRandom().nextInt(candidates.size()));
    }

    private static void finishKillAllAtOnce(ServerPlayer player, LivingEntity lastTarget, KillAllChain chain) {
        ACTIVE_KILL_ALL.remove(player.getUUID());
        player.getPersistentData().remove("CSTKillAllChain");
        if (lastTarget != null && has(player, "rogue_afterimage_massacre_passive") && cooldown(player, "CST_cd_afterimage_massacre", 900)) {
            selfTrigger(player, "Kill All: Afterimage Cleanup", ParticleTypes.REVERSE_PORTAL, 44, SoundEvents.ILLUSIONER_CAST_SPELL, 0);
            afterimageMassacre(player, lastTarget, Math.max(2.0F, chain.damage * 0.60F));
        }
    }

    private static void markExecutorPending(ServerPlayer player, LivingEntity target) {
        CompoundTag tag = target.getPersistentData();
        tag.putUUID("CSTExecutorPlayer", player.getUUID());
        tag.putInt("CSTExecutorCheck", target.tickCount + 3);
    }

    private static void punishExecutor(ServerPlayer player) {
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 255, true, false));
        player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 255, true, false));
        player.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 200, 0, true, false));
        player.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 200, 0, true, false));
        selfTrigger(player, "Execution Failed: Punished", ParticleTypes.SMOKE, 34, SoundEvents.WITHER_HURT, 0);
    }

    private static void slashParticles(ServerPlayer player, LivingEntity target, ParticleOptions particle, int count) {
        ServerLevel level = player.serverLevel();
        level.sendParticles(particle, target.getX(), target.getY() + target.getBbHeight() * 0.55D, target.getZ(), count, 0.45D, 0.45D, 0.45D, 0.12D);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, target.getX(), target.getY() + target.getBbHeight() * 0.55D, target.getZ(), Math.max(8, count / 3), 0.28D, 0.25D, 0.28D, 0.04D);
    }

    private static void addCutpurseLuck(ServerPlayer player) {
        CompoundTag tag = player.getPersistentData();
        int stacks = Math.min(300, tag.getInt("CSTCutpurseLuck") + 1);
        tag.putInt("CSTCutpurseLuck", stacks);
        int tier = cutpurseLootingTier(stacks);
        selfTrigger(player, "Cutpurse Special Luck +" + stacks + "% (Looting " + tier + ")", ParticleTypes.HAPPY_VILLAGER, 18, SoundEvents.EXPERIENCE_ORB_PICKUP, 0);
        SkillTreeServer.requestSync(player);
    }

    private static int cutpurseLootingTier(ServerPlayer player) {
        return cutpurseLootingTier(player.getPersistentData().getInt("CSTCutpurseLuck"));
    }

    private static int cutpurseLootingTier(int stacks) {
        if (stacks <= 0) {
            return 0;
        }
        if (stacks < 35) {
            return 1;
        }
        if (stacks <= 50) {
            return 2;
        }
        if (stacks <= 75) {
            return 3;
        }
        return 4 + Math.min(9, (stacks - 76) / 25);
    }

    private static int addNightbladeDeathStack(ServerPlayer player, LivingEntity target) {
        String key = "CSTNightbladeDeath_" + player.getUUID();
        CompoundTag tag = target.getPersistentData();
        int oldStacks = tag.getInt(key + "_expire") > target.tickCount ? tag.getInt(key) : 0;
        int stacks = Math.min(10, oldStacks + 1);
        tag.putInt(key, stacks);
        tag.putInt(key + "_expire", target.tickCount + 300);
        if (target.getCommandSenderWorld() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.SOUL, target.getX(), target.getY() + target.getBbHeight() + 0.35D, target.getZ(), 18, 0.35D, 0.18D, 0.35D, 0.04D);
        }
        return stacks;
    }

    private static void smokeVeil(ServerPlayer player) {
        setFlag(player, "CSTSmokeVeil", 160);
        CompoundTag tag = player.getPersistentData();
        tag.putDouble("CSTSmokeX", player.getX());
        tag.putDouble("CSTSmokeY", player.getY());
        tag.putDouble("CSTSmokeZ", player.getZ());
        player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 500, 0, true, false));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 500, 3, true, false));
        player.addEffect(new MobEffectInstance(MobEffects.JUMP, 500, 3, true, false));
        applySmokeVeilArea(player);
        selfTrigger(player, "Smoke Veil", ParticleTypes.CAMPFIRE_COSY_SMOKE, 48, SoundEvents.FIRE_EXTINGUISH, 0);
    }

    private static void tickSmokeVeil(ServerPlayer player) {
        if (flag(player, "CSTSmokeVeil")) {
            applySmokeVeilArea(player);
        } else {
            CompoundTag tag = player.getPersistentData();
            tag.remove("CSTSmokeX");
            tag.remove("CSTSmokeY");
            tag.remove("CSTSmokeZ");
        }
    }

    private static void applySmokeVeilArea(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        CompoundTag tag = player.getPersistentData();
        double x = tag.contains("CSTSmokeX") ? tag.getDouble("CSTSmokeX") : player.getX();
        double y = tag.contains("CSTSmokeY") ? tag.getDouble("CSTSmokeY") : player.getY();
        double z = tag.contains("CSTSmokeZ") ? tag.getDouble("CSTSmokeZ") : player.getZ();
        AABB area = new AABB(x - 3.0D, y - 1.0D, z - 3.0D, x + 3.0D, y + 2.4D, z + 3.0D);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y + 0.8D, z, 70, 1.6D, 0.75D, 1.6D, 0.02D);
        level.sendParticles(ParticleTypes.LARGE_SMOKE, x, y + 0.55D, z, 45, 1.45D, 0.45D, 1.45D, 0.01D);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity != player && entity.isAlive())) {
            entity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 80, 0, true, false));
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2, true, false));
        }
    }

    private static void spawnShadowClones(ServerPlayer player, Vec3 origin) {
        ServerLevel level = player.serverLevel();
        double[][] offsets = {{1.25D, 0.0D}, {-1.25D, 0.0D}, {0.0D, 1.25D}, {0.0D, -1.25D}};
        List<LivingEntity> clones = new ArrayList<>();
        for (double[] offset : offsets) {
            ArmorStand clone = EntityType.ARMOR_STAND.create(level);
            if (clone == null) {
                continue;
            }
            clone.moveTo(origin.x + offset[0], origin.y, origin.z + offset[1], player.getYRot(), player.getXRot());
            clone.setCustomName(Component.literal(player.getName().getString() + "'s Shadow").withStyle(ChatFormatting.DARK_PURPLE));
            clone.setCustomNameVisible(true);
            clone.setNoGravity(true);
            clone.setSilent(true);
            clone.setShowArms(true);
            clone.setNoBasePlate(true);
            clone.setHealth(1.0F);
            clone.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0, true, false));
            clone.getPersistentData().putBoolean("CSTShadowClone", true);
            clone.getPersistentData().putInt("CSTShadowCloneExpire", clone.tickCount + 60);
            clone.setItemSlot(EquipmentSlot.HEAD, player.getItemBySlot(EquipmentSlot.HEAD).copy());
            clone.setItemSlot(EquipmentSlot.CHEST, player.getItemBySlot(EquipmentSlot.CHEST).copy());
            clone.setItemSlot(EquipmentSlot.LEGS, player.getItemBySlot(EquipmentSlot.LEGS).copy());
            clone.setItemSlot(EquipmentSlot.FEET, player.getItemBySlot(EquipmentSlot.FEET).copy());
            clone.setItemSlot(EquipmentSlot.MAINHAND, player.getMainHandItem().copy());
            clone.setItemSlot(EquipmentSlot.OFFHAND, player.getOffhandItem().copy());
            level.addFreshEntity(clone);
            clones.add(clone);
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, clone.getX(), clone.getY() + 1.0D, clone.getZ(), 34, 0.35D, 0.6D, 0.35D, 0.08D);
        }
        if (clones.isEmpty()) {
            return;
        }
        AABB aggroArea = new AABB(origin.x - 10.0D, origin.y - 4.0D, origin.z - 10.0D, origin.x + 10.0D, origin.y + 4.0D, origin.z + 10.0D);
        for (Mob mob : level.getEntitiesOfClass(Mob.class, aggroArea, mob -> mob.isAlive() && !isDefenderRecruit(mob))) {
            LivingEntity clone = clones.get(player.getRandom().nextInt(clones.size()));
            mob.setTarget(clone);
            level.sendParticles(ParticleTypes.SMOKE, mob.getX(), mob.getY() + mob.getBbHeight() * 0.6D, mob.getZ(), 8, 0.2D, 0.25D, 0.2D, 0.04D);
        }
        selfTrigger(player, "Shadow Clone x4", ParticleTypes.REVERSE_PORTAL, 34, SoundEvents.ILLUSIONER_MIRROR_MOVE, 0);
    }

    private static void afterSuccessfulRogueDodge(ServerPlayer player, LivingHurtEvent event, float incomingDamage) {
        if (!has(player, "rogue_afterimage_massacre_passive") || !cooldown(player, "CST_cd_afterimage_massacre", 900)) {
            return;
        }
        LivingEntity target = null;
        Entity owner = event.getSource().getEntity();
        Entity direct = event.getSource().getDirectEntity();
        if (owner instanceof LivingEntity living && living != player && living.isAlive()) {
            target = living;
        } else if (direct instanceof LivingEntity living && living != player && living.isAlive()) {
            target = living;
        }
        if (target == null) {
            target = nearestEnemy(player, player, 8.0D, Set.of());
        }
        if (target == null) {
            return;
        }
        afterimageMassacre(player, target, Math.max(2.0f, incomingDamage * 1.5f));
    }

    private static void afterimageMassacre(ServerPlayer player, LivingEntity target, float shadowDamage) {
        ServerLevel level = player.serverLevel();
        Vec3 center = player.position();
        selfTrigger(player, "Afterimage Massacre", ParticleTypes.SWEEP_ATTACK, 42, SoundEvents.ILLUSIONER_CAST_SPELL, 0);
        level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.35F, 1.55F);
        level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.1F, 0.72F);
        for (int i = 0; i < 6; i++) {
            double angle = Math.PI * 2.0D * i / 6.0D;
            Vec3 pos = center.add(Math.cos(angle) * 2.35D, 0.0D, Math.sin(angle) * 2.35D);
            ArmorStand image = EntityType.ARMOR_STAND.create(level);
            if (image != null) {
                image.moveTo(pos.x, target.getY(), pos.z, player.getYRot(), player.getXRot());
                image.setCustomName(Component.literal(player.getName().getString() + "'s Afterimage").withStyle(ChatFormatting.DARK_PURPLE));
                image.setCustomNameVisible(false);
                image.setNoGravity(true);
                image.setSilent(true);
                image.setShowArms(true);
                image.setNoBasePlate(true);
                image.setHealth(1.0F);
                image.getPersistentData().putBoolean("CSTAfterimage", true);
                image.getPersistentData().putUUID("CSTAfterimageOwner", player.getUUID());
                image.getPersistentData().putFloat("CSTAfterimageDamage", shadowDamage);
                image.getPersistentData().putInt("CSTAfterimageExpire",
                        image.tickCount + CombatTreeRules.activeTicks("rogue_afterimage_massacre_passive"));
                image.getPersistentData().putInt("CSTAfterimageNextSlash", image.tickCount + 4 + i);
                image.getPersistentData().putInt("CSTAfterimageSlashes", 0);
                image.setItemSlot(EquipmentSlot.HEAD, playerHead(player));
                image.setItemSlot(EquipmentSlot.CHEST, player.getItemBySlot(EquipmentSlot.CHEST).copy());
                image.setItemSlot(EquipmentSlot.LEGS, player.getItemBySlot(EquipmentSlot.LEGS).copy());
                image.setItemSlot(EquipmentSlot.FEET, player.getItemBySlot(EquipmentSlot.FEET).copy());
                image.setItemSlot(EquipmentSlot.MAINHAND, player.getMainHandItem().copy());
                image.setItemSlot(EquipmentSlot.OFFHAND, player.getOffhandItem().copy());
                level.addFreshEntity(image);
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, image.getX(), image.getY() + 1.0D, image.getZ(), 30, 0.32D, 0.5D, 0.32D, 0.07D);
            }
        }
        level.sendParticles(ParticleTypes.FLASH, target.getX(), target.getY() + target.getBbHeight() * 0.55D, target.getZ(), 2, 0.1D, 0.1D, 0.1D, 0.0D);
    }

    private static void tickAfterimage(ArmorStand image) {
        if (!(image.getCommandSenderWorld() instanceof ServerLevel level)) {
            return;
        }
        CompoundTag tag = image.getPersistentData();
        if (!tag.hasUUID("CSTAfterimageOwner")) {
            image.discard();
            return;
        }
        if (!(level.getPlayerByUUID(tag.getUUID("CSTAfterimageOwner")) instanceof ServerPlayer owner) || !owner.isAlive() || !has(owner, "rogue_afterimage_massacre_passive")) {
            image.discard();
            return;
        }
        LivingEntity target = nearestPveEnemy(image, owner, 18.0D);
        if (target == null) {
            target = nearestEnemy(image, owner, 12.0D, Set.of());
        }
        if (target == null) {
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, image.getX(), image.getY() + 1.0D, image.getZ(), 6, 0.18D, 0.25D, 0.18D, 0.03D);
            return;
        }
        Vec3 from = image.position();
        Vec3 to = target.position();
        Vec3 move = to.subtract(from);
        double distance = move.horizontalDistance();
        if (distance > 0.75D) {
            Vec3 step = new Vec3(move.x, 0.0D, move.z).normalize().scale(Math.min(0.72D, distance - 0.45D));
            image.teleportTo(image.getX() + step.x, target.getY(), image.getZ() + step.z);
            image.setYRot((float) (Math.atan2(-step.x, step.z) * 180.0D / Math.PI));
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, image.getX(), image.getY() + 1.0D, image.getZ(), 7, 0.18D, 0.28D, 0.18D, 0.05D);
            if (image.tickCount % 6 == 0) {
                level.playSound(null, image.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.45F, 1.75F);
            }
        }
        if (distance <= 2.15D && image.tickCount >= tag.getInt("CSTAfterimageNextSlash")) {
            int slashes = tag.getInt("CSTAfterimageSlashes") + 1;
            tag.putInt("CSTAfterimageSlashes", slashes);
            tag.putInt("CSTAfterimageNextSlash", image.tickCount + 20);
            float damage = Math.max(1.0F, tag.getFloat("CSTAfterimageDamage"));
            Vec3 slashFrom = image.position().add(0.0D, image.getBbHeight() * 0.65D, 0.0D);
            Vec3 slashTo = target.position().add(0.0D, target.getBbHeight() * 0.55D, 0.0D);
            slashLine(level, slashFrom, slashTo, ParticleTypes.SWEEP_ATTACK);
            slashLine(level, slashFrom, slashTo, ParticleTypes.REVERSE_PORTAL);
            target.hurt(owner.damageSources().playerAttack(owner), damage);
            AABB slashArea = target.getBoundingBox().inflate(1.8D);
            LivingEntity slashTarget = target;
            for (LivingEntity nearby : level.getEntitiesOfClass(LivingEntity.class, slashArea, entity -> entity != owner && entity != slashTarget && entity.isAlive() && !isDefenderRecruit(entity))) {
                nearby.hurt(owner.damageSources().playerAttack(owner), Math.max(1.0F, damage * 0.45F));
                nearby.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 25, 1, true, false));
                slashLine(level, slashFrom, nearby.position().add(0.0D, nearby.getBbHeight() * 0.55D, 0.0D), ParticleTypes.SWEEP_ATTACK);
            }
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 2, true, false));
            level.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY() + target.getBbHeight() * 0.55D, target.getZ(), 28, 0.38D, 0.38D, 0.38D, 0.13D);
            level.playSound(null, target.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.0F, 1.45F + slashes * 0.08F);
        }
    }

    private static LivingEntity nearestPveEnemy(LivingEntity from, ServerPlayer owner, double radius) {
        LivingEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (LivingEntity entity : owner.serverLevel().getEntitiesOfClass(LivingEntity.class, from.getBoundingBox().inflate(radius), entity -> entity.isAlive() && isPveEnemy(entity))) {
            double dist = entity.distanceToSqr(from);
            if (dist < bestDist) {
                best = entity;
                bestDist = dist;
            }
        }
        return best;
    }

    private static LivingEntity randomPveEnemy(ServerPlayer player, double radius) {
        List<LivingEntity> candidates = player.serverLevel().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius), entity -> entity.isAlive() && entity != player && isPveEnemy(entity));
        if (candidates.isEmpty()) {
            return null;
        }
        return candidates.get(player.getRandom().nextInt(candidates.size()));
    }

    private static void tickKillContract(ServerPlayer player) {
        CompoundTag tag = player.getPersistentData();
        if (!has(player, "rogue_kill_contract_passive")) {
            if (tag.hasUUID("CSTKillContractTarget")) clearKillContract(player, true);
            return;
        }
        if (tag.hasUUID("CSTKillContractTarget")) {
            Entity raw = player.serverLevel().getEntity(tag.getUUID("CSTKillContractTarget"));
            if (raw instanceof LivingEntity target && target.isAlive()) {
                target.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 45, 0, true, false));
                target.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 45, 0, true, false));
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 45, 0, true, false));
                target.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 45, 0, true, false));
                target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 45, 0, true, false));
                if (player.tickCount % 5 == 0) {
                    drawKillContractMark(player.serverLevel(), target);
                }
            } else {
                clearKillContract(player, false);
                tag.putInt("CST_cd_kill_contract", cooldownNow(player) + 1200);
                selfTrigger(player, "Contract Failed", ParticleTypes.SMOKE, 22, SoundEvents.WITHER_HURT, 0);
                SkillTreeServer.requestSync(player);
            }
            return;
        }
        if (!cooldownReady(player, "CST_cd_kill_contract") || player.tickCount % 20 != 0) {
            return;
        }
        findKillContract(player);
    }

    private static void findKillContract(ServerPlayer player) {
        if (player.getPersistentData().hasUUID("CSTKillContractTarget") || !cooldownReady(player, "CST_cd_kill_contract")) return;
        var candidates = new ArrayList<LivingEntity>(24);
        player.serverLevel().getEntities(net.minecraft.world.level.entity.EntityTypeTest.forClass(LivingEntity.class),
                player.getBoundingBox().inflate(64.0D),
                entity -> entity.isAlive() && isPveEnemy(entity) && !entity.getPersistentData().hasUUID("CSTKillContractOwner"),
                candidates, 24);
        if (candidates.isEmpty()) {
            return;
        }
        LivingEntity target = candidates.get(player.getRandom().nextInt(candidates.size()));
        player.getPersistentData().putUUID("CSTKillContractTarget", target.getUUID());
        target.getPersistentData().putUUID("CSTKillContractOwner", player.getUUID());
        target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 120, 0, true, false));
        trigger(player, target, "Kill Contract Signed", ParticleTypes.DAMAGE_INDICATOR, 38, SoundEvents.WITHER_SPAWN, 0);
    }

    static void requestKillContract(ServerPlayer player) {
        findKillContract(player);
    }

    static void cancelCombatContract(ServerPlayer player) {
        if (player.getPersistentData().hasUUID("CSTKillContractTarget")) {
            clearKillContract(player, true);
            player.getPersistentData().putInt("CST_cd_kill_contract", cooldownNow(player) + 1200);
        }
    }

    private static void handleKillContractDeath(LivingDeathEvent event) {
        LivingEntity dead = event.getEntity();
        CompoundTag deadTag = dead.getPersistentData();
        if (!deadTag.hasUUID("CSTKillContractOwner") || !(dead.getCommandSenderWorld() instanceof ServerLevel level)) {
            return;
        }
        UUID ownerId = deadTag.getUUID("CSTKillContractOwner");
        deadTag.remove("CSTKillContractOwner");
        if (!(level.getPlayerByUUID(ownerId) instanceof ServerPlayer owner)) {
            return;
        }
        boolean ownsTarget = owner.getPersistentData().hasUUID("CSTKillContractTarget") && owner.getPersistentData().getUUID("CSTKillContractTarget").equals(dead.getUUID());
        if (!ownsTarget) {
            return;
        }
        ServerPlayer killer = attacker(event.getSource().getEntity());
        if (killer == null && event.getSource().getDirectEntity() instanceof AbstractArrow arrow) {
            killer = attacker(arrow.getOwner());
        }
        if (killer == null && event.getSource().getDirectEntity() instanceof ThrowableProjectile projectile) {
            killer = attacker(projectile.getOwner());
        }
        boolean granted = killer != null && killer.getUUID().equals(owner.getUUID());
        clearKillContract(owner, false);
        if (granted) {
            resetPassiveCooldowns(owner);
            owner.getPersistentData().putInt("CST_cd_kill_contract", cooldownNow(owner) + 1200);
            selfTrigger(owner, "Contract Granted", ParticleTypes.TOTEM_OF_UNDYING, 46, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 0);
            level.sendParticles(ParticleTypes.CRIT, dead.getX(), dead.getY() + dead.getBbHeight() * 0.65D, dead.getZ(), 55, 0.65D, 0.65D, 0.65D, 0.16D);
            if (has(owner, "rogue_executor_passive") && deadTag.hasUUID("CSTExecutorPlayer") && deadTag.getUUID("CSTExecutorPlayer").equals(owner.getUUID())) {
                owner.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 360, 0, true, false));
                owner.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 220, 1, true, false));
                owner.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 3, true, false));
                selfTrigger(owner, "Executor Contract Granted", ParticleTypes.TOTEM_OF_UNDYING, 60, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 0);
            }
        } else {
            owner.getPersistentData().putInt("CST_cd_kill_contract", cooldownNow(owner) + 1200);
            selfTrigger(owner, "Contract Failed", ParticleTypes.SMOKE, 28, SoundEvents.WITHER_HURT, 0);
        }
        SkillTreeServer.requestSync(owner);
    }

    private static void handleSaboteurMarkDeath(LivingDeathEvent event) {
        LivingEntity dead = event.getEntity();
        if (!isSaboteurMarkTarget(dead)) {
            return;
        }
        CompoundTag tag = dead.getPersistentData();
        if (!tag.hasUUID("CSTSaboteurMarkOwner") || tag.getInt("CSTSaboteurMarkExpire") <= dead.tickCount) {
            return;
        }
        if (!(dead.getCommandSenderWorld() instanceof ServerLevel level)) {
            return;
        }
        UUID ownerId = tag.getUUID("CSTSaboteurMarkOwner");
        tag.remove("CSTSaboteurMarkOwner");
        tag.remove("CSTSaboteurMarkExpire");
        if (level.getPlayerByUUID(ownerId) instanceof ServerPlayer owner && has(owner, "rogue_saboteurs_mark_passive")) {
            owner.getPersistentData().putInt("CST_cd_saboteurs_mark", cooldownNow(owner) + 400);
            selfTrigger(owner, "Saboteur's Mark Cooldown", ParticleTypes.SMOKE, 16, SoundEvents.ANVIL_LAND, 0);
            SkillTreeServer.requestSync(owner);
        }
    }

    private static void clearKillContract(ServerPlayer player, boolean removeTargetTag) {
        CompoundTag tag = player.getPersistentData();
        if (removeTargetTag && tag.hasUUID("CSTKillContractTarget")) {
            Entity raw = player.serverLevel().getEntity(tag.getUUID("CSTKillContractTarget"));
            if (raw instanceof LivingEntity target) {
                target.getPersistentData().remove("CSTKillContractOwner");
            }
        }
        tag.remove("CSTKillContractTarget");
    }

    static void resetPassiveCooldowns(ServerPlayer player) {
        CompoundTag tag = player.getPersistentData();
        for (String key : new ArrayList<>(tag.getAllKeys())) {
            if (key.startsWith("CST_cd_")) {
                tag.remove(key);
            }
        }
        SkillTreeServer.requestSync(player);
    }

    private static void drawKillContractMark(ServerLevel level, LivingEntity target) {
        double y = target.getY() + target.getBbHeight() + 0.7D;
        Vec3 center = new Vec3(target.getX(), y, target.getZ());
        double spin = target.tickCount * 0.16D;
        for (int i = 0; i < 12; i++) {
            double angle = spin + Math.PI * 2.0D * i / 12.0D;
            double radius = i % 2 == 0 ? 0.72D : 0.54D;
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, center.x + Math.cos(angle) * radius, center.y + Math.sin(angle * 2.0D) * 0.08D, center.z + Math.sin(angle) * radius, 1, 0.01D, 0.01D, 0.01D, 0.0D);
        }
        if (target.tickCount % 15 == 0) {
            Vec3 a = center.add(-0.46D, 0.34D, 0.0D);
            Vec3 b = center.add(0.46D, -0.34D, 0.0D);
            Vec3 c = center.add(0.46D, 0.34D, 0.0D);
            Vec3 d = center.add(-0.46D, -0.34D, 0.0D);
            slashLine(level, a, b, ParticleTypes.DAMAGE_INDICATOR);
            slashLine(level, c, d, ParticleTypes.DAMAGE_INDICATOR);
            level.sendParticles(ParticleTypes.CRIT, center.x, center.y, center.z, 10, 0.18D, 0.18D, 0.18D, 0.03D);
        }
    }

    private static void tickKingsFavourite(ServerPlayer player) {
        if (!has(player, "warrior_kings_favourite_passive")) {
            return;
        }
        LivingEntity king = findDefenderKing(player);
        if (king == null || king.distanceTo(player) > 12.0D) {
            player.getPersistentData().remove("CSTKingsFavouriteActive");
            return;
        }
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 45, 2, true, false));
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 45, 1, true, false));
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 45, 0, true, false));
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 45, 0, true, false));
        ServerLevel level = player.serverLevel();
        if (!player.getPersistentData().getBoolean("CSTKingsFavouriteActive")) {
            player.getPersistentData().putBoolean("CSTKingsFavouriteActive", true);
            selfTrigger(player, "King's Favourite", ParticleTypes.FLAME, 34, SoundEvents.BEACON_POWER_SELECT, 0);
        }
        if (player.tickCount % 4 == 0) {
            sendRing(level, player.getX(), player.getY() + 0.18D, player.getZ(), 2.0D, ParticleTypes.FLAME, 44);
            sendRing(level, player.getX(), player.getY() + 1.15D, player.getZ(), 1.35D, ParticleTypes.CRIT, 28);
        }
        AABB aura = player.getBoundingBox().inflate(2.0D, 0.7D, 2.0D);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, aura, entity -> entity.isAlive() && entity != player && isPveEnemy(entity))) {
            entity.setSecondsOnFire(4);
            entity.hurt(player.damageSources().onFire(), 1.0F);
            level.sendParticles(ParticleTypes.FLAME, entity.getX(), entity.getY() + entity.getBbHeight() * 0.5D, entity.getZ(), 10, 0.25D, 0.25D, 0.25D, 0.05D);
        }
    }

    private static void startTimeFreeze(ServerPlayer player) {
        ActiveTimeFreeze freeze = new ActiveTimeFreeze(player.tickCount + 300);
        ACTIVE_TIME_FREEZES.put(player.getUUID(), freeze);
        ServerLevel level = player.serverLevel();
        selfTrigger(player, "Time Freeze", ParticleTypes.REVERSE_PORTAL, 72, SoundEvents.ILLUSIONER_CAST_SPELL, 0);
        level.playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.4F, 0.45F);
        sendRing(level, player.getX(), player.getY() + 0.12D, player.getZ(), 8.0D, ParticleTypes.REVERSE_PORTAL, 120);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(18.0D), entity -> entity.isAlive() && isPveEnemy(entity))) {
            freeze.affected.add(entity.getUUID());
        }
    }

    private static void tickTimeFreeze(ServerPlayer player) {
        ActiveTimeFreeze freeze = ACTIVE_TIME_FREEZES.get(player.getUUID());
        if (freeze == null) {
            return;
        }
        ServerLevel level = player.serverLevel();
        if (!has(player, "rogue_time_freeze_passive") || player.tickCount >= freeze.endTick || !player.isAlive()) {
            finishTimeFreeze(player, freeze);
            return;
        }
        if (player.tickCount % 10 == 0) {
            level.playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_HAT.value(), SoundSource.PLAYERS, 0.8F, 0.45F + player.getRandom().nextFloat() * 0.2F);
        }
        if (player.tickCount % 4 == 0) {
            sendRing(level, player.getX(), player.getY() + 0.1D, player.getZ(), 8.0D, ParticleTypes.REVERSE_PORTAL, 72);
            sendRing(level, player.getX(), player.getY() + 1.25D, player.getZ(), 5.2D, ParticleTypes.END_ROD, 48);
        }
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(18.0D), entity -> entity.isAlive() && isPveEnemy(entity))) {
            freeze.affected.add(entity.getUUID());
            entity.setDeltaMovement(0.0D, 0.0D, 0.0D);
            entity.hurtMarked = true;
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 12, 255, true, false));
            entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 12, 255, true, false));
            entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, 12, 0, true, false));
            if (entity instanceof Mob mob) {
                mob.setNoAi(true);
            }
            if (player.tickCount % 6 == 0) {
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, entity.getX(), entity.getY() + entity.getBbHeight() * 0.55D, entity.getZ(), 14, 0.35D, 0.45D, 0.35D, 0.02D);
            }
        }
    }

    private static void addTimeFreezeDamage(ServerPlayer player, LivingEntity target, float damage) {
        ActiveTimeFreeze freeze = ACTIVE_TIME_FREEZES.get(player.getUUID());
        if (freeze == null) {
            return;
        }
        freeze.affected.add(target.getUUID());
        freeze.damage.merge(target.getUUID(), Math.max(0.0F, damage), Float::sum);
        trigger(player, target, "Time Stored +" + Math.round(damage), ParticleTypes.END_ROD, 14, SoundEvents.NOTE_BLOCK_HAT.value(), 12);
    }

    private static void finishTimeFreeze(ServerPlayer player, ActiveTimeFreeze freeze) {
        ACTIVE_TIME_FREEZES.remove(player.getUUID());
        ServerLevel level = player.serverLevel();
        selfTrigger(player, "Time Resume", ParticleTypes.FLASH, 64, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, 0);
        for (UUID id : freeze.affected) {
            Entity raw = level.getEntity(id);
            if (raw instanceof Mob mob) {
                mob.setNoAi(false);
            }
        }
        for (Map.Entry<UUID, Float> entry : freeze.damage.entrySet()) {
            Entity raw = level.getEntity(entry.getKey());
            if (raw instanceof LivingEntity target && target.isAlive()) {
                float damage = Math.max(1.0F, entry.getValue());
                target.hurt(player.damageSources().playerAttack(player), damage);
                slashParticles(player, target, ParticleTypes.SWEEP_ATTACK, 42);
                level.sendParticles(ParticleTypes.FLASH, target.getX(), target.getY() + target.getBbHeight() * 0.55D, target.getZ(), 1, 0.05D, 0.05D, 0.05D, 0.0D);
                level.playSound(null, target.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 1.15F, 0.7F);
            }
        }
    }

    private static void startCastleRook(ServerPlayer player, boolean golemHeart, boolean emperor) {
        ServerLevel level = player.serverLevel();
        ActiveCastleRook old = ACTIVE_CASTLE_ROOKS.remove(player.getUUID());
        if (old != null) {
            sendCastleRookBlocks(level, old, true);
            sendCastleRookTrailBlocks(level, old, true);
        }
        Vec3 look = player.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0.0D, look.z);
        if (flat.lengthSqr() < 0.001D) {
            flat = Vec3.directionFromRotation(0.0F, player.getYRot());
            flat = new Vec3(flat.x, 0.0D, flat.z);
        }
        flat = flat.normalize();
        ActiveCastleRook rook = new ActiveCastleRook(player.getX(), player.getY(), player.getZ(), flat.x, flat.z, golemHeart, emperor && !golemHeart, golemHeart ? 60 : emperor ? 40 : 20, golemHeart ? 18.0F : emperor ? 16.0F : 10.0F, player.tickCount);
        ACTIVE_CASTLE_ROOKS.put(player.getUUID(), rook);
        level.playSound(null, player.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, golemHeart ? 1.35F : 1.0F, 0.62F);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, player.getX() + flat.x * 2.0D, player.getY() + 1.0D, player.getZ() + flat.z * 2.0D, golemHeart ? 70 : 42, 1.8D, 1.0D, 1.8D, 0.04D);
    }

    private static void tickCastleRook(ServerPlayer player) {
        ActiveCastleRook rook = ACTIVE_CASTLE_ROOKS.get(player.getUUID());
        if (rook == null) {
            return;
        }
        ServerLevel level = player.serverLevel();
        if (!has(player, "warrior_castle_rook_passive") || !player.isAlive() || rook.step > rook.maxSteps) {
            ACTIVE_CASTLE_ROOKS.remove(player.getUUID());
            sendCastleRookBlocks(level, rook, true);
            sendCastleRookTrailBlocks(level, rook, true);
            return;
        }
        if (player.tickCount < rook.nextMoveTick) {
            return;
        }
        sendCastleRookBlocks(level, rook, true);
        rook.current.clear();
        double distance = 2.0D + rook.step;
        Vec3 center = new Vec3(rook.x + rook.dx * distance, rook.y, rook.z + rook.dz * distance);
        rook.current.addAll(buildCastleRookWall(player, rook, center));
        sendCastleRookBlocks(level, rook, false);
        List<FakeFloorBlock> newTrail = buildCastleRookTrail(player, rook, center);
        rook.trail.addAll(newTrail);
        sendCastleRookTrailBlocks(level, rook, newTrail, false);
        castleRookImpact(player, rook, center);
        level.playSound(null, new BlockPos((int) center.x, (int) center.y, (int) center.z), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, rook.golemHeart ? 1.15F : 1.0F, (rook.golemHeart ? 0.55F : 0.78F) + player.getRandom().nextFloat() * 0.16F);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, center.x, center.y + 1.1D, center.z, rook.golemHeart ? 42 : 24, rook.golemHeart ? 3.8D : 2.4D, 0.6D, rook.golemHeart ? 1.8D : 1.2D, 0.035D);
        rook.step++;
        rook.nextMoveTick = player.tickCount + (rook.emperor ? 4 : 6);
    }

    private static List<FakeFloorBlock> buildCastleRookWall(ServerPlayer player, ActiveCastleRook rook, Vec3 center) {
        ServerLevel level = player.serverLevel();
        ArrayList<FakeFloorBlock> blocks = new ArrayList<>();
        HashSet<BlockPos> seen = new HashSet<>();
        Vec3 right = new Vec3(-rook.dz, 0.0D, rook.dx).normalize();
        int[] sides = rook.golemHeart ? new int[] {-5, -4, -3, -2, -1, 1, 2, 3, 4, 5} : new int[] {-4, -3, -2, -1, 0, 1, 2, 3};
        int height = rook.golemHeart ? 7 : 6;
        List<BlockState> palette = List.of(
                Blocks.STONE_BRICKS.defaultBlockState(),
                Blocks.CRACKED_STONE_BRICKS.defaultBlockState(),
                Blocks.MOSSY_STONE_BRICKS.defaultBlockState(),
                Blocks.COBBLESTONE.defaultBlockState(),
                Blocks.MOSSY_COBBLESTONE.defaultBlockState(),
                Blocks.COBBLED_DEEPSLATE.defaultBlockState(),
                Blocks.IRON_BARS.defaultBlockState(),
                rook.emperor ? Blocks.GOLD_BLOCK.defaultBlockState() : Blocks.STONE_BRICKS.defaultBlockState(),
                rook.emperor ? Blocks.CHISELED_STONE_BRICKS.defaultBlockState() : Blocks.CRACKED_STONE_BRICKS.defaultBlockState()
        );
        int baseY = (int) Math.floor(rook.y);
        for (int side : sides) {
            double x = center.x + right.x * side;
            double z = center.z + right.z * side;
            BlockPos floor = findIceFieldFloor(level, (int) Math.floor(x), baseY, (int) Math.floor(z));
            if (floor == null) {
                floor = new BlockPos((int) Math.floor(x), baseY - 1, (int) Math.floor(z));
            }
            for (int y = 1; y <= height; y++) {
                if (y >= 3 && y <= height - 2 && Math.abs(side) <= 1 && player.getRandom().nextDouble() < 0.18D) {
                    continue;
                }
                BlockState state = palette.get(player.getRandom().nextInt(palette.size()));
                if (y >= 3 && y <= height - 1 && player.getRandom().nextDouble() < 0.16D) {
                    state = Blocks.IRON_BARS.defaultBlockState();
                }
                addPirateBlock(blocks, seen, floor.above(y), state);
            }
            boolean crenel = rook.golemHeart ? Math.abs(side) % 2 == 1 : Math.floorMod(side, 2) == 0;
            if (crenel) {
                addPirateBlock(blocks, seen, floor.above(height + 1), player.getRandom().nextDouble() < 0.35D ? Blocks.CRACKED_STONE_BRICKS.defaultBlockState() : Blocks.STONE_BRICKS.defaultBlockState());
            }
            if (player.getRandom().nextDouble() < 0.22D) {
                addPirateBlock(blocks, seen, floor.above(1).relative(Direction.Plane.HORIZONTAL.getRandomDirection(player.getRandom())), Blocks.COBBLESTONE_WALL.defaultBlockState());
            }
        }
        return blocks;
    }

    private static List<FakeFloorBlock> buildCastleRookTrail(ServerPlayer player, ActiveCastleRook rook, Vec3 center) {
        ServerLevel level = player.serverLevel();
        ArrayList<FakeFloorBlock> blocks = new ArrayList<>();
        Vec3 right = new Vec3(-rook.dz, 0.0D, rook.dx).normalize();
        int width = rook.golemHeart ? 7 : 5;
        int baseY = (int) Math.floor(rook.y);
        List<BlockState> palette = rook.golemHeart ? List.of(
                Blocks.COBBLED_DEEPSLATE.defaultBlockState(),
                Blocks.CRACKED_STONE_BRICKS.defaultBlockState(),
                Blocks.BLACKSTONE.defaultBlockState(),
                Blocks.GRAVEL.defaultBlockState(),
                Blocks.COARSE_DIRT.defaultBlockState()
        ) : List.of(
                Blocks.COARSE_DIRT.defaultBlockState(),
                Blocks.GRAVEL.defaultBlockState(),
                Blocks.COBBLESTONE.defaultBlockState(),
                Blocks.CRACKED_STONE_BRICKS.defaultBlockState(),
                Blocks.ROOTED_DIRT.defaultBlockState()
        );
        for (int side = -width; side <= width; side++) {
            if (rook.golemHeart && Math.abs(side) <= 1 && player.getRandom().nextDouble() < 0.55D) {
                continue;
            }
            double x = center.x + right.x * side;
            double z = center.z + right.z * side;
            BlockPos floor = findIceFieldFloor(level, (int) Math.floor(x), baseY, (int) Math.floor(z));
            if (floor == null || !rook.trailSeen.add(floor)) {
                continue;
            }
            BlockState state = palette.get(player.getRandom().nextInt(palette.size()));
            blocks.add(new FakeFloorBlock(floor, state));
            if (player.getRandom().nextDouble() < 0.18D) {
                BlockPos scar = floor.relative(Direction.Plane.HORIZONTAL.getRandomDirection(player.getRandom()));
                if (rook.trailSeen.add(scar)) {
                    blocks.add(new FakeFloorBlock(scar, player.getRandom().nextBoolean() ? Blocks.GRAVEL.defaultBlockState() : Blocks.COARSE_DIRT.defaultBlockState()));
                }
            }
        }
        return blocks;
    }

    private static void castleRookImpact(ServerPlayer player, ActiveCastleRook rook, Vec3 center) {
        ServerLevel level = player.serverLevel();
        double side = rook.golemHeart ? 7.5D : 5.5D;
        AABB area = new AABB(center.x - side, center.y - 1.0D, center.z - side, center.x + side, center.y + 8.0D, center.z + side);
        int impactSounds = 0;
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity != player && entity.isAlive() && isPveEnemy(entity))) {
            entity.hurt(player.damageSources().playerAttack(player), rook.damage);
            entity.push(rook.dx * (rook.golemHeart ? 2.15D : 1.35D), rook.golemHeart ? 0.78D : 0.48D, rook.dz * (rook.golemHeart ? 2.15D : 1.35D));
            entity.hurtMarked = true;
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 35, rook.golemHeart ? 2 : 1, true, false));
            level.sendParticles(ParticleTypes.EXPLOSION, entity.getX(), entity.getY() + 0.45D, entity.getZ(), rook.golemHeart ? 3 : 1, 0.18D, 0.1D, 0.18D, 0.0D);
            level.sendParticles(ParticleTypes.CRIT, entity.getX(), entity.getY() + entity.getBbHeight() * 0.55D, entity.getZ(), rook.golemHeart ? 24 : 14, 0.35D, 0.35D, 0.35D, 0.08D);
            if (impactSounds < 4) {
                level.playSound(null, entity.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, rook.golemHeart ? 1.05F : 0.82F, rook.golemHeart ? 0.62F : 0.82F);
                impactSounds++;
            }
        }
    }

    private static void sendCastleRookBlocks(ServerLevel level, ActiveCastleRook rook, boolean restore) {
        if (rook.current.isEmpty()) {
            return;
        }
        double viewRadiusSq = 160.0D * 160.0D;
        for (ServerPlayer viewer : level.players()) {
            if (viewer.distanceToSqr(rook.x, rook.y, rook.z) > viewRadiusSq) {
                continue;
            }
            for (FakeFloorBlock block : rook.current) {
                viewer.connection.send(new ClientboundBlockUpdatePacket(block.pos, restore ? level.getBlockState(block.pos) : block.state));
            }
        }
    }

    private static void sendCastleRookTrailBlocks(ServerLevel level, ActiveCastleRook rook, boolean restore) {
        sendCastleRookTrailBlocks(level, rook, rook.trail, restore);
    }

    private static void sendCastleRookTrailBlocks(ServerLevel level, ActiveCastleRook rook, List<FakeFloorBlock> blocks, boolean restore) {
        if (blocks.isEmpty()) {
            return;
        }
        double viewRadiusSq = 160.0D * 160.0D;
        for (ServerPlayer viewer : level.players()) {
            if (viewer.distanceToSqr(rook.x, rook.y, rook.z) > viewRadiusSq) {
                continue;
            }
            for (FakeFloorBlock block : blocks) {
                viewer.connection.send(new ClientboundBlockUpdatePacket(block.pos, restore ? level.getBlockState(block.pos) : block.state));
            }
        }
    }

    private static void startIceField(ServerPlayer player, LivingEntity target) {
        ServerLevel level = player.serverLevel();
        ActiveIceField old = ACTIVE_ICE_FIELDS.remove(player.getUUID());
        if (old != null) {
            restoreIceFieldFloor(level, old);
        }
        ActiveIceField field = new ActiveIceField(target.getX(), target.getY(), target.getZ(), player.tickCount + 300);
        ACTIVE_ICE_FIELDS.put(player.getUUID(), field);
        level.playSound(null, target.blockPosition(), SoundRegistry.ICE_CAST.get(), SoundSource.PLAYERS, 1.4F, 0.75F);
        level.playSound(null, target.blockPosition(), SoundRegistry.FROSTBITE_FREEZE.get(), SoundSource.PLAYERS, 1.2F, 0.55F);
        buildIceFieldFloor(level, field);
        sendIceFieldFloor(level, field, false);
        buildIceFieldDecorations(player, field);
        sendRing(level, field.x, field.y + 0.12D, field.z, ICE_FIELD_RADIUS, ParticleRegistry.SNOWFLAKE_PARTICLE.get(), 260);
        sendRing(level, field.x, field.y + 1.2D, field.z, ICE_FIELD_RADIUS * 0.68D, ParticleRegistry.SNOW_DUST.get(), 190);
        sendRing(level, field.x, field.y + 2.1D, field.z, ICE_FIELD_RADIUS * 0.34D, ParticleTypes.ITEM_SNOWBALL, 130);
        iceFieldSpikeStorm(player, field, 23, true);
        freezeIceFieldTargets(player, field, true);
    }

    private static void tickIceField(ServerPlayer player) {
        ActiveIceField field = ACTIVE_ICE_FIELDS.get(player.getUUID());
        if (field == null) {
            return;
        }
        ServerLevel level = player.serverLevel();
        if (!has(player, "warrior_ice_field_passive") || player.tickCount >= field.endTick || !player.isAlive()) {
            ACTIVE_ICE_FIELDS.remove(player.getUUID());
            restoreIceFieldFloor(level, field);
            level.playSound(null, player.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.PLAYERS, 0.8F, 0.55F);
            return;
        }
        if (player.tickCount % 5 == 0) {
            sendRing(level, field.x, field.y + 0.08D, field.z, ICE_FIELD_RADIUS, ParticleRegistry.SNOWFLAKE_PARTICLE.get(), 170);
            sendRing(level, field.x, field.y + 1.4D, field.z, ICE_FIELD_RADIUS * 0.62D, ParticleRegistry.SNOW_DUST.get(), 108);
            level.sendParticles(ParticleRegistry.SNOWFLAKE_PARTICLE.get(), field.x, field.y + 6.0D, field.z, 110, ICE_FIELD_RADIUS * 0.62D, 4.2D, ICE_FIELD_RADIUS * 0.62D, 0.055D);
            iceFieldSpikeStorm(player, field, 7, false);
        }
        if (player.tickCount % 10 == 0) {
            level.playSound(null, player.blockPosition(), SoundEvents.POWDER_SNOW_STEP, SoundSource.PLAYERS, 0.7F, 0.62F);
        }
        if (player.tickCount >= field.nextFloorRefreshTick) {
            field.nextFloorRefreshTick = player.tickCount + 60;
            sendIceFieldFloor(level, field, false);
        }
        if (player.tickCount >= field.nextPulseTick) {
            field.nextPulseTick = player.tickCount + 20;
            freezeIceFieldTargets(player, field, false);
        }
    }

    private static void buildIceFieldFloor(ServerLevel level, ActiveIceField field) {
        if (!field.fakeFloor.isEmpty()) {
            return;
        }
        int radius = (int) Math.ceil(ICE_FIELD_RADIUS);
        int baseY = (int) Math.floor(field.y);
        double radiusSq = ICE_FIELD_RADIUS * ICE_FIELD_RADIUS;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                if (dx * dx + dz * dz > radiusSq) {
                    continue;
                }
                int x = (int) Math.floor(field.x) + dx;
                int z = (int) Math.floor(field.z) + dz;
                BlockPos floor = findIceFieldFloor(level, x, baseY, z);
                if (floor != null) {
                    field.fakeFloor.add(floor);
                }
            }
        }
    }

    private static void buildIceFieldDecorations(ServerPlayer player, ActiveIceField field) {
        ArrayList<BlockPos> spikes = new ArrayList<>();
        HashSet<BlockPos> seen = new HashSet<>();
        int clusters = 30 + player.getRandom().nextInt(16);
        for (int i = 0; i < clusters; i++) {
            BlockPos floor = randomFieldFloor(player, field.x, field.y, field.z, 4.0D, ICE_FIELD_RADIUS - 1.5D);
            if (floor == null) {
                continue;
            }
            int height = 2 + player.getRandom().nextInt(5);
            for (int y = 1; y <= height; y++) {
                addBlockPos(spikes, seen, floor.above(y));
            }
            if (player.getRandom().nextDouble() < 0.55D) {
                addBlockPos(spikes, seen, floor.above(1).east());
                addBlockPos(spikes, seen, floor.above(1).west());
            }
            if (player.getRandom().nextDouble() < 0.35D) {
                addBlockPos(spikes, seen, floor.above(1).north());
                addBlockPos(spikes, seen, floor.above(1).south());
            }
        }
        startFakeFloor(player, new Vec3(field.x, field.y, field.z), spikes, List.of(
                Blocks.BLUE_ICE.defaultBlockState(),
                Blocks.PACKED_ICE.defaultBlockState(),
                Blocks.ICE.defaultBlockState(),
                Blocks.SNOW_BLOCK.defaultBlockState()
        ), 300);

        ArrayList<BlockPos> ruins = new ArrayList<>();
        seen.clear();
        int runes = 190 + player.getRandom().nextInt(95);
        for (int i = 0; i < runes; i++) {
            BlockPos floor = randomFieldFloor(player, field.x, field.y, field.z, 2.0D, ICE_FIELD_RADIUS - 1.0D);
            if (floor == null) {
                continue;
            }
            addBlockPos(ruins, seen, floor);
            if (player.getRandom().nextDouble() < 0.12D) {
                addBlockPos(ruins, seen, floor.above());
            }
            if (player.getRandom().nextDouble() < 0.16D) {
                addBlockPos(ruins, seen, floor.relative(Direction.Plane.HORIZONTAL.getRandomDirection(player.getRandom())));
            }
        }
        startFakeFloor(player, new Vec3(field.x, field.y, field.z), ruins, List.of(
                Blocks.SNOW_BLOCK.defaultBlockState(),
                Blocks.CALCITE.defaultBlockState(),
                Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState(),
                Blocks.POWDER_SNOW.defaultBlockState(),
                Blocks.SEA_LANTERN.defaultBlockState(),
                Blocks.AMETHYST_BLOCK.defaultBlockState()
        ), 300);
    }

    private static BlockPos findIceFieldFloor(ServerLevel level, int x, int baseY, int z) {
        BlockPos.MutableBlockPos pos = new BlockPos.MutableBlockPos();
        for (int y = baseY + 3; y >= baseY - 8; y--) {
            pos.set(x, y, z);
            BlockState state = level.getBlockState(pos);
            if (!state.isAir() && state.isSolidRender(level, pos)) {
                return pos.immutable();
            }
        }
        return null;
    }

    private static void sendIceFieldFloor(ServerLevel level, ActiveIceField field, boolean restore) {
        if (field.fakeFloor.isEmpty()) {
            return;
        }
        double viewRadius = ICE_FIELD_RADIUS + 80.0D;
        double viewRadiusSq = viewRadius * viewRadius;
        for (ServerPlayer viewer : level.players()) {
            if (viewer.distanceToSqr(field.x, field.y, field.z) > viewRadiusSq) {
                continue;
            }
            for (BlockPos pos : field.fakeFloor) {
                BlockState state = restore ? level.getBlockState(pos) : Blocks.PACKED_ICE.defaultBlockState();
                viewer.connection.send(new ClientboundBlockUpdatePacket(pos, state));
            }
        }
    }

    private static void restoreIceFieldFloor(ServerLevel level, ActiveIceField field) {
        sendIceFieldFloor(level, field, true);
        field.fakeFloor.clear();
    }

    private static void startHellField(ServerPlayer player, LivingEntity target) {
        ServerLevel level = player.serverLevel();
        ActiveHellField old = ACTIVE_HELL_FIELDS.remove(player.getUUID());
        if (old != null) {
            restoreHellFieldFloor(level, old);
        }
        ActiveHellField field = new ActiveHellField(target.getX(), target.getY(), target.getZ(), player.tickCount + 300);
        ACTIVE_HELL_FIELDS.put(player.getUUID(), field);
        buildHellFieldFloor(player, level, field);
        sendHellFieldFloor(level, field, false);
        buildHellFieldDecorations(player, field);
        sendRing(level, field.x, field.y + 0.16D, field.z, HELL_FIELD_RADIUS, ParticleTypes.LAVA, 220);
        sendRing(level, field.x, field.y + 1.2D, field.z, HELL_FIELD_RADIUS * 0.68D, ParticleTypes.FLAME, 180);
        level.playSound(null, target.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 1.2F, 0.55F);
        level.playSound(null, target.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.6F, 0.55F);
        hellEruptionStorm(player, field, 16, true);
    }

    private static void tickHellField(ServerPlayer player) {
        ActiveHellField field = ACTIVE_HELL_FIELDS.get(player.getUUID());
        if (field == null) {
            return;
        }
        ServerLevel level = player.serverLevel();
        if (!has(player, "warrior_hell_passive") || player.tickCount >= field.endTick || !player.isAlive()) {
            ACTIVE_HELL_FIELDS.remove(player.getUUID());
            restoreHellFieldFloor(level, field);
            level.playSound(null, player.blockPosition(), SoundEvents.FIRE_EXTINGUISH, SoundSource.PLAYERS, 1.1F, 0.55F);
            return;
        }
        if (player.tickCount % 4 == 0) {
            sendRing(level, field.x, field.y + 0.12D, field.z, HELL_FIELD_RADIUS, ParticleTypes.FLAME, 150);
            level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, field.x, field.y + 2.2D, field.z, 90, HELL_FIELD_RADIUS * 0.52D, 1.6D, HELL_FIELD_RADIUS * 0.52D, 0.045D);
            level.sendParticles(ParticleTypes.ASH, field.x, field.y + 1.4D, field.z, 70, HELL_FIELD_RADIUS * 0.55D, 0.65D, HELL_FIELD_RADIUS * 0.55D, 0.05D);
        }
        if (player.tickCount >= field.nextEruptionTick) {
            field.nextEruptionTick = player.tickCount + 10;
            hellEruptionStorm(player, field, 7, false);
            damageHellField(player, field);
        }
        if (player.tickCount >= field.nextFloorRefreshTick) {
            field.nextFloorRefreshTick = player.tickCount + 60;
            sendHellFieldFloor(level, field, false);
        }
        if (has(player, "warrior_fire_giant_passive") && player.distanceToSqr(field.x, player.getY(), field.z) <= HELL_FIELD_RADIUS * HELL_FIELD_RADIUS) {
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 45, 2, true, false));
            if (player.tickCount % 5 == 0) {
                hellFootBurst(player, player.position());
            }
        }
    }

    private static void buildHellFieldFloor(ServerPlayer player, ServerLevel level, ActiveHellField field) {
        int radius = (int) Math.ceil(HELL_FIELD_RADIUS);
        int baseY = (int) Math.floor(field.y);
        double radiusSq = HELL_FIELD_RADIUS * HELL_FIELD_RADIUS;
        List<BlockState> palette = List.of(
                Blocks.MAGMA_BLOCK.defaultBlockState(),
                Blocks.NETHERRACK.defaultBlockState(),
                Blocks.BLACKSTONE.defaultBlockState(),
                Blocks.BASALT.defaultBlockState(),
                Blocks.SOUL_SAND.defaultBlockState(),
                Blocks.SOUL_SOIL.defaultBlockState()
        );
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                double distSq = dx * dx + dz * dz;
                if (distSq > radiusSq || player.getRandom().nextDouble() > 0.72D) {
                    continue;
                }
                BlockPos floor = findIceFieldFloor(level, (int) Math.floor(field.x) + dx, baseY, (int) Math.floor(field.z) + dz);
                if (floor != null) {
                    field.fakeFloor.add(new FakeFloorBlock(floor, palette.get(player.getRandom().nextInt(palette.size()))));
                    if (field.fakeFloor.size() >= 1400) {
                        return;
                    }
                }
            }
        }
    }

    private static void buildHellFieldDecorations(ServerPlayer player, ActiveHellField field) {
        ArrayList<BlockPos> spikes = new ArrayList<>();
        HashSet<BlockPos> seen = new HashSet<>();
        int pillars = 32 + player.getRandom().nextInt(18);
        for (int i = 0; i < pillars; i++) {
            BlockPos floor = randomFieldFloor(player, field.x, field.y, field.z, 4.0D, HELL_FIELD_RADIUS - 1.5D);
            if (floor == null) {
                continue;
            }
            int height = 2 + player.getRandom().nextInt(5);
            for (int y = 1; y <= height; y++) {
                addBlockPos(spikes, seen, floor.above(y));
            }
            if (player.getRandom().nextDouble() < 0.45D) {
                addBlockPos(spikes, seen, floor.above(1).east());
                addBlockPos(spikes, seen, floor.above(1).north());
            }
            if (player.getRandom().nextDouble() < 0.28D) {
                addBlockPos(spikes, seen, floor.above(height + 1));
            }
        }
        startFakeFloor(player, new Vec3(field.x, field.y, field.z), spikes, List.of(
                Blocks.BASALT.defaultBlockState(),
                Blocks.BLACKSTONE.defaultBlockState(),
                Blocks.OBSIDIAN.defaultBlockState(),
                Blocks.NETHERRACK.defaultBlockState(),
                Blocks.MAGMA_BLOCK.defaultBlockState()
        ), 300);

        ArrayList<BlockPos> hellDecor = new ArrayList<>();
        seen.clear();
        int accents = 250 + player.getRandom().nextInt(125);
        for (int i = 0; i < accents; i++) {
            BlockPos floor = randomFieldFloor(player, field.x, field.y, field.z, 2.0D, HELL_FIELD_RADIUS - 1.0D);
            if (floor == null) {
                continue;
            }
            addBlockPos(hellDecor, seen, floor);
            if (player.getRandom().nextDouble() < 0.14D) {
                addBlockPos(hellDecor, seen, floor.above());
            }
            if (player.getRandom().nextDouble() < 0.18D) {
                addBlockPos(hellDecor, seen, floor.relative(Direction.Plane.HORIZONTAL.getRandomDirection(player.getRandom())));
            }
        }
        startFakeFloor(player, new Vec3(field.x, field.y, field.z), hellDecor, List.of(
                Blocks.MAGMA_BLOCK.defaultBlockState(),
                Blocks.CRIMSON_NYLIUM.defaultBlockState(),
                Blocks.NETHERRACK.defaultBlockState(),
                Blocks.SOUL_SAND.defaultBlockState(),
                Blocks.SOUL_LANTERN.defaultBlockState(),
                Blocks.FIRE.defaultBlockState(),
                Blocks.GILDED_BLACKSTONE.defaultBlockState(),
                Blocks.NETHER_GOLD_ORE.defaultBlockState(),
                Blocks.BONE_BLOCK.defaultBlockState(),
                Blocks.CHAIN.defaultBlockState()
        ), 300);
    }

    private static BlockPos randomFieldFloor(ServerPlayer player, double x, double y, double z, double minRadius, double maxRadius) {
        ServerLevel level = player.serverLevel();
        int baseY = (int) Math.floor(y);
        for (int i = 0; i < 16; i++) {
            double angle = player.getRandom().nextDouble() * Math.PI * 2.0D;
            double radius = minRadius + player.getRandom().nextDouble() * Math.max(1.0D, maxRadius - minRadius);
            BlockPos floor = findIceFieldFloor(level, (int) Math.floor(x + Math.cos(angle) * radius), baseY, (int) Math.floor(z + Math.sin(angle) * radius));
            if (floor != null) {
                return floor;
            }
        }
        return null;
    }

    private static void addBlockPos(List<BlockPos> blocks, Set<BlockPos> seen, BlockPos pos) {
        if (seen.add(pos)) {
            blocks.add(pos);
        }
    }

    private static void sendHellFieldFloor(ServerLevel level, ActiveHellField field, boolean restore) {
        double viewRadiusSq = (HELL_FIELD_RADIUS + 80.0D) * (HELL_FIELD_RADIUS + 80.0D);
        for (ServerPlayer viewer : level.players()) {
            if (viewer.distanceToSqr(field.x, field.y, field.z) > viewRadiusSq) {
                continue;
            }
            for (FakeFloorBlock block : field.fakeFloor) {
                viewer.connection.send(new ClientboundBlockUpdatePacket(block.pos, restore ? level.getBlockState(block.pos) : block.state));
            }
        }
    }

    private static void restoreHellFieldFloor(ServerLevel level, ActiveHellField field) {
        sendHellFieldFloor(level, field, true);
        field.fakeFloor.clear();
    }

    private static void hellEruptionStorm(ServerPlayer player, ActiveHellField field, int eruptions, boolean opening) {
        ServerLevel level = player.serverLevel();
        for (int i = 0; i < eruptions; i++) {
            double angle = player.getRandom().nextDouble() * Math.PI * 2.0D;
            double distance = Math.sqrt(player.getRandom().nextDouble()) * HELL_FIELD_RADIUS;
            Vec3 pos = new Vec3(field.x + Math.cos(angle) * distance, field.y + 0.15D, field.z + Math.sin(angle) * distance);
            hellVolcanoBurst(player, pos, opening ? 2.2D : 1.5D, opening);
        }
    }

    private static void hellVolcanoBurst(ServerPlayer player, Vec3 pos, double radius, boolean big) {
        ServerLevel level = player.serverLevel();
        level.sendParticles(ParticleTypes.LAVA, pos.x, pos.y + 0.25D, pos.z, big ? 16 : 8, radius * 0.35D, 0.08D, radius * 0.35D, 0.0D);
        level.sendParticles(ParticleTypes.FLAME, pos.x, pos.y + 0.65D, pos.z, big ? 44 : 26, radius * 0.55D, 0.55D, radius * 0.55D, 0.12D);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.x, pos.y + 0.35D, pos.z, big ? 34 : 20, radius * 0.65D, 0.45D, radius * 0.65D, 0.045D);
        level.sendParticles(ParticleTypes.EXPLOSION, pos.x, pos.y + 0.25D, pos.z, big ? 4 : 2, 0.25D, 0.1D, 0.25D, 0.0D);
        if (big || player.tickCount % 20 == 0) {
            level.playSound(null, new BlockPos((int) pos.x, (int) pos.y, (int) pos.z), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, big ? 1.2F : 0.8F, 0.55F + player.getRandom().nextFloat() * 0.25F);
        }
        AABB area = new AABB(pos.x - radius, pos.y - 1.0D, pos.z - radius, pos.x + radius, pos.y + 3.0D, pos.z + radius);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity != player && entity.isAlive() && !isDefenderRecruit(entity))) {
            reactionElement(player, entity, "fire", big ? 6.0F : 3.0F, 140, big ? 1.1F : 0.8F, "Hell Volcano");
            entity.setSecondsOnFire(big ? 8 : 5);
            entity.hurt(player.damageSources().onFire(), big ? 6.0F : 3.0F);
            entity.push((entity.getX() - pos.x) * 0.18D, big ? 1.45D : 0.95D, (entity.getZ() - pos.z) * 0.18D);
            entity.hurtMarked = true;
        }
    }

    private static void damageHellField(ServerPlayer player, ActiveHellField field) {
        ServerLevel level = player.serverLevel();
        AABB area = new AABB(field.x - HELL_FIELD_RADIUS, field.y - 4.0D, field.z - HELL_FIELD_RADIUS, field.x + HELL_FIELD_RADIUS, field.y + 8.0D, field.z + HELL_FIELD_RADIUS);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity != player && entity.isAlive() && !isDefenderRecruit(entity))) {
            if (player.getRandom().nextDouble() < 0.22D) {
                hellVolcanoBurst(player, entity.position(), 1.9D, false);
            }
            reactionElement(player, entity, "fire", 1.0F, 100, 0.7F, "Hell Field");
            entity.setSecondsOnFire(3);
            entity.hurt(player.damageSources().onFire(), 1.0F);
        }
    }

    private static void hellHitBurst(ServerPlayer player, LivingEntity target) {
        ActiveHellField field = ACTIVE_HELL_FIELDS.get(player.getUUID());
        if (field == null || target.distanceToSqr(field.x, target.getY(), field.z) > HELL_FIELD_RADIUS * HELL_FIELD_RADIUS) {
            return;
        }
        hellVolcanoBurst(player, target.position(), 2.4D, true);
        reactionElement(player, target, "fire", Math.max(2.0F, (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.45F), 140, 1.1F, "Hell Hit");
        target.hurt(player.damageSources().onFire(), Math.max(2.0F, (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.45F));
    }

    private static void hellFootBurst(ServerPlayer player, Vec3 pos) {
        ServerLevel level = player.serverLevel();
        level.sendParticles(ParticleTypes.FLAME, pos.x, pos.y + 0.12D, pos.z, 22, 0.85D, 0.12D, 0.85D, 0.07D);
        level.sendParticles(ParticleTypes.LAVA, pos.x, pos.y + 0.08D, pos.z, 4, 0.45D, 0.04D, 0.45D, 0.0D);
        AABB area = new AABB(pos.x - 1.6D, pos.y - 0.8D, pos.z - 1.6D, pos.x + 1.6D, pos.y + 2.2D, pos.z + 1.6D);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity != player && entity.isAlive() && !isDefenderRecruit(entity))) {
            entity.setSecondsOnFire(4);
            entity.hurt(player.damageSources().onFire(), 2.0F);
            entity.push((entity.getX() - pos.x) * 0.2D, 0.65D, (entity.getZ() - pos.z) * 0.2D);
            entity.hurtMarked = true;
        }
    }

    private static void handleElementalAvatarCast(ServerPlayer player, String school, String passiveId, String primarySchool, String streakKey, String cooldownKey, String title, String style, ParticleOptions particle, SoundEvent sound, String... aliases) {
        if (!has(player, passiveId) || !isSchool(school, aliases)) {
            if (school != null && school.equals(primarySchool)) {
                player.getPersistentData().putInt(streakKey, 0);
            }
            return;
        }
        CompoundTag tag = player.getPersistentData();
        if (!cooldownReady(player, cooldownKey)) {
            tag.putInt(streakKey, 0);
            return;
        }
        int casts = tag.getInt(streakKey) + 1;
        tag.putInt(streakKey, casts);
        if (casts < 10) {
            selfTrigger(player, title + " Streak " + casts + "/10", particle, 8, sound, 10);
            return;
        }
        LivingEntity target = randomPveEnemy(player, 96.0D);
        if (target == null) {
            tag.putInt(streakKey, 9);
            selfTrigger(player, title + " Ready: Need Target", particle, 16, sound, 40);
            return;
        }
        if (!cooldown(player, cooldownKey, 1500)) {
            tag.putInt(streakKey, 0);
            return;
        }
        tag.putInt(streakKey, 0);
        float finalDamage = Math.max(10.0F, avatarBaseDamage(player, style) * avatarDamageMultiplier(player, style));
        if ("phoenix_master".equals(style)) {
            startPhoenixMaster(player, target, finalDamage);
        } else if ("dire_wolf".equals(style)) {
            startDireWolf(player, target, finalDamage);
        } else {
            startElementalAvatar(player, target, title, style, finalDamage);
        }
    }

    private static void clearPendingElementalAvatar(ServerPlayer player) {
        CompoundTag tag = player.getPersistentData();
        tag.remove("CSTPendingElementalAvatar");
        tag.remove("CSTPendingElementalTitle");
        tag.remove("CSTPendingElementalSchool");
        clearFlag(player, "CSTPendingElementalAvatarTicks");
    }

    private static void resolvePendingElementalAvatar(ServerPlayer player, LivingEntity spellTarget, String school, float spellDamage) {
        CompoundTag tag = player.getPersistentData();
        String style = tag.getString("CSTPendingElementalAvatar");
        if (style.isBlank()) {
            return;
        }
        if (!flag(player, "CSTPendingElementalAvatarTicks") || !isSchool(school, tag.getString("CSTPendingElementalSchool"))) {
            tag.remove("CSTPendingElementalAvatar");
            tag.remove("CSTPendingElementalTitle");
            tag.remove("CSTPendingElementalSchool");
            clearFlag(player, "CSTPendingElementalAvatarTicks");
            return;
        }
        LivingEntity target = spellTarget != null && spellTarget.isAlive() ? spellTarget : randomPveEnemy(player, 96.0D);
        if (target == null) {
            selfTrigger(player, tag.getString("CSTPendingElementalTitle") + " Ready: Need Target", avatarParticle(style), 16, avatarSound(style), 40);
            return;
        }
        String title = tag.getString("CSTPendingElementalTitle");
        if (title.isBlank()) {
            title = avatarTitle(style);
        }
        float baseDamage = Math.max(1.0F, Math.max(spellDamage, tag.getFloat(avatarLastDamageKey(style))));
        float finalDamage = Math.max(10.0F, baseDamage * avatarDamageMultiplier(player, style));
        tag.remove("CSTPendingElementalAvatar");
        tag.remove("CSTPendingElementalTitle");
        tag.remove("CSTPendingElementalSchool");
        clearFlag(player, "CSTPendingElementalAvatarTicks");
        if ("phoenix_master".equals(style)) {
            startPhoenixMaster(player, target, finalDamage);
        } else if ("dire_wolf".equals(style)) {
            startDireWolf(player, target, finalDamage);
        } else {
            startElementalAvatar(player, target, title, style, finalDamage);
        }
    }

    private static float avatarBaseDamage(ServerPlayer player, String style) {
        CompoundTag tag = player.getPersistentData();
        float schoolDamage = tag.getFloat(avatarLastDamageKey(style));
        float genericDamage = tag.getFloat("CSTMageLastDamage");
        float floor = avatarFallbackBaseDamage(player, style);
        return Math.max(floor, Math.max(schoolDamage, genericDamage));
    }

    private static float avatarFallbackBaseDamage(ServerPlayer player, String style) {
        SkillTreeDefinitions.StatBlock stats = SkillTreeServer.totalStats(player);
        double elemental = switch (style) {
            case "phoenix_master" -> stats.fireDamage();
            case "dire_wolf" -> stats.lightningDamage();
            case "frost_leviathan" -> stats.iceDamage();
            case "crimson_seraph" -> stats.bloodDamage();
            case "solar_archangel" -> stats.holyDamage();
            case "void_reaper" -> stats.enderDamage();
            case "worldroot_titan" -> stats.poisonDamage();
            case "royal_evoker_court" -> stats.evocationDamage();
            case "ocean_emperor" -> stats.aquaDamage();
            case "sculk_moon_horror" -> stats.eldritchDamage();
            case "abyss_kraken" -> stats.abyssalDamage();
            case "orbital_cannon" -> stats.technomancyDamage();
            default -> 0.0D;
        };
        return (float) Math.max(8.0D, 8.0D * (1.0D + Math.max(0.0D, elemental + stats.magicDamage())));
    }

    private static String avatarLastDamageKey(String style) {
        return switch (style) {
            case "phoenix_master" -> "CSTMageLastFireDamage";
            case "dire_wolf" -> "CSTMageLastLightningDamage";
            case "frost_leviathan" -> "CSTMageLastIceDamage";
            case "crimson_seraph" -> "CSTMageLastBloodDamage";
            case "solar_archangel" -> "CSTMageLastHolyDamage";
            case "void_reaper" -> "CSTMageLastEnderDamage";
            case "worldroot_titan" -> "CSTMageLastNatureDamage";
            case "royal_evoker_court" -> "CSTMageLastEvocationDamage";
            case "ocean_emperor" -> "CSTMageLastAquaDamage";
            case "sculk_moon_horror" -> "CSTMageLastEldritchDamage";
            case "abyss_kraken" -> "CSTMageLastAbyssalDamage";
            case "orbital_cannon" -> "CSTMageLastTechnomancyDamage";
            default -> "CSTMageLastDamage";
        };
    }

    private static String avatarTitle(String style) {
        return switch (style) {
            case "phoenix_master" -> "Phoenix Master";
            case "dire_wolf" -> "Dire Wolf";
            case "frost_leviathan" -> "Frost Leviathan";
            case "crimson_seraph" -> "Crimson Seraph";
            case "solar_archangel" -> "Solar Archangel";
            case "void_reaper" -> "Void Reaper";
            case "worldroot_titan" -> "Worldroot Titan";
            case "royal_evoker_court" -> "Royal Evoker Court";
            case "ocean_emperor" -> "Ocean Emperor";
            case "sculk_moon_horror" -> "Sculk Moon Horror";
            case "abyss_kraken" -> "Abyss Kraken";
            case "orbital_cannon" -> "Orbital Cannon";
            default -> "Elemental Avatar";
        };
    }

    private static float avatarDamageMultiplier(ServerPlayer player, String style) {
        return switch (style) {
            case "frost_leviathan", "crimson_seraph", "void_reaper" -> 12.0F;
            case "solar_archangel" -> (float) (18.0D + SkillTreeServer.totalStats(player).healingBonus());
            case "worldroot_titan" -> 18.0F;
            case "royal_evoker_court" -> 18.0F;
            case "ocean_emperor" -> 20.0F;
            case "sculk_moon_horror" -> 10.0F;
            case "abyss_kraken" -> 25.0F;
            case "orbital_cannon" -> 35.0F;
            default -> 15.0F;
        };
    }

    private static void startElementalAvatar(ServerPlayer player, LivingEntity target, String title, String style, float damage) {
        ServerLevel level = player.serverLevel();
        ActiveElementalAvatar old = ACTIVE_ELEMENTAL_AVATARS.remove(player.getUUID());
        if (old != null) {
            restoreManagedFakeBlocks(level, old.currentBlocks);
        }
        Vec3 perch = avatarStartCenter(player, target, style);
        int impactTick = avatarImpactTick(style);
        ActiveElementalAvatar avatar = new ActiveElementalAvatar(target.getUUID(), title, style, target.position(), perch, Math.max(10.0F, damage), player.tickCount, player.tickCount + impactTick + 30, buildElementalAvatarOffsets(player, style));
        ACTIVE_ELEMENTAL_AVATARS.put(player.getUUID(), avatar);
        ParticleOptions particle = avatarParticle(style);
        selfTrigger(player, title, particle, 116, avatarSound(style), 0);
        playGlobalSkillSound(level, avatarChargeSound(style), 1.55F, avatarPitch(style, 0.82F));
        playGlobalSkillSound(level, avatarSound(style), 1.25F, avatarPitch(style, 1.04F));
    }

    private static Vec3 avatarStartCenter(ServerPlayer player, LivingEntity target, String style) {
        Vec3 base = target.position();
        if ("frost_leviathan".equals(style) || "abyss_kraken".equals(style) || "worldroot_titan".equals(style)) {
            return base.add(0.0D, -4.0D, 0.0D);
        }
        if ("orbital_cannon".equals(style) || "solar_archangel".equals(style) || "sculk_moon_horror".equals(style)) {
            return base.add(0.0D, 18.0D, 0.0D);
        }
        return player.position().add(0.0D, 15.0D, 0.0D);
    }

    private static void tickElementalAvatar(ServerPlayer player) {
        ActiveElementalAvatar avatar = ACTIVE_ELEMENTAL_AVATARS.get(player.getUUID());
        if (avatar == null) {
            return;
        }
        ServerLevel level = player.serverLevel();
        Entity rawTarget = level.getEntity(avatar.target);
        LivingEntity target = rawTarget instanceof LivingEntity living && living.isAlive() ? living : randomPveEnemy(player, 72.0D);
        if (target != null) {
            avatar.target = target.getUUID();
        }
        if (target == null || player.tickCount >= avatar.endTick) {
            restoreManagedFakeBlocks(level, avatar.currentBlocks);
            ACTIVE_ELEMENTAL_AVATARS.remove(player.getUUID());
            return;
        }

        Vec3 center = avatarCenter(avatar, target, player.tickCount);
        avatar.lastCenter = center;
        ParticleOptions particle = avatarParticle(avatar.style);
        int age = player.tickCount - avatar.startTick;
        if (player.tickCount >= avatar.nextSoundTick) {
            avatar.nextSoundTick = player.tickCount + 18;
            playGlobalSkillSound(level, avatarChargeSound(avatar.style), 1.12F, avatarPitch(avatar.style, 0.9F));
        }
        if (player.tickCount % 3 == 0) {
            avatarDiveParticles(level, center, target.position(), avatar.style);
            sendRing(level, center.x, center.y + 0.1D, center.z, 2.2D + Math.min(6.0D, age * 0.06D), particle, 54);
        }
        tickElementalAvatarSpecial(player, avatar, center, target, age);
        if (player.tickCount >= avatar.nextRenderTick) {
            boolean stableAvatar = "orbital_cannon".equals(avatar.style) || ("abyss_kraken".equals(avatar.style) && age >= 94);
            avatar.nextRenderTick = player.tickCount + (stableAvatar ? 999999 : ("abyss_kraken".equals(avatar.style) ? 10 : 2));
            if (!stableAvatar || avatar.currentBlocks.isEmpty()) {
                restoreManagedFakeBlocks(level, avatar.currentBlocks);
                avatar.currentBlocks.clear();
                double yaw = Math.atan2(target.getZ() - center.z, target.getX() - center.x);
                double cos = Math.cos(yaw);
                double sin = Math.sin(yaw);
                int limit = "worldroot_titan".equals(avatar.style) || "abyss_kraken".equals(avatar.style) ? 980 : ("frost_leviathan".equals(avatar.style) || "ocean_emperor".equals(avatar.style) || "orbital_cannon".equals(avatar.style) ? 860 : 720);
                for (CloudBlockOffset offset : avatar.offsets) {
                    if (avatar.currentBlocks.size() >= limit) {
                        break;
                    }
                    int rx = (int) Math.round(offset.dx * cos - offset.dz * sin);
                    int rz = (int) Math.round(offset.dx * sin + offset.dz * cos);
                    BlockPos pos = new BlockPos((int) Math.round(center.x) + rx, (int) Math.round(center.y) + offset.dy, (int) Math.round(center.z) + rz);
                    avatar.currentBlocks.add(new FakeFloorBlock(pos, offset.state()));
                }
                sendManagedFakeBlocks(level, center, avatar.currentBlocks, false);
            }
        }

        int impactTick = avatarImpactTick(avatar.style);
        if (age >= impactTick || (age >= Math.max(104, impactTick - 28) && center.distanceToSqr(target.position().add(0.0D, target.getBbHeight() * 0.5D, 0.0D)) < 5.0D)) {
            elementalAvatarImpact(player, target, avatar);
            restoreManagedFakeBlocks(level, avatar.currentBlocks);
            ACTIVE_ELEMENTAL_AVATARS.remove(player.getUUID());
        }
    }

    private static int avatarImpactTick(String style) {
        return switch (style) {
            case "sculk_moon_horror" -> 300;
            case "worldroot_titan", "royal_evoker_court" -> 200;
            case "abyss_kraken" -> 180;
            case "void_reaper", "ocean_emperor", "orbital_cannon" -> 160;
            default -> 136;
        };
    }

    private static void tickElementalAvatarSpecial(ServerPlayer player, ActiveElementalAvatar avatar, Vec3 center, LivingEntity target, int age) {
        ServerLevel level = player.serverLevel();
        if ("void_reaper".equals(avatar.style) && age >= 72 && age % 4 == 0) {
            Vec3 pullCenter = target.position();
            AABB area = new AABB(pullCenter.x - 20.0D, pullCenter.y - 6.0D, pullCenter.z - 20.0D, pullCenter.x + 20.0D, pullCenter.y + 10.0D, pullCenter.z + 20.0D);
            for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, e -> e.isAlive() && isPveEnemy(e))) {
                pullToward(entity, pullCenter.add(0.0D, 2.5D, 0.0D), 0.52D);
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, entity.getX(), entity.getY() + 0.9D, entity.getZ(), 8, 0.32D, 0.38D, 0.32D, 0.06D);
            }
        } else if ("worldroot_titan".equals(avatar.style) && age >= 65 && age % 10 == 0) {
            AABB area = new AABB(target.getX() - 12.0D, target.getY() - 4.0D, target.getZ() - 12.0D, target.getX() + 12.0D, target.getY() + 6.0D, target.getZ() + 12.0D);
            for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, e -> e.isAlive() && isPveEnemy(e))) {
                slashLine(level, center.add(0.0D, 1.0D, 0.0D), entity.position().add(0.0D, 0.35D, 0.0D), ParticleTypes.HAPPY_VILLAGER);
                entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 130, 7, true, false));
                entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 1, true, false));
                level.sendParticles(ParticleTypes.COMPOSTER, entity.getX(), entity.getY() + 0.2D, entity.getZ(), 28, 0.8D, 0.25D, 0.8D, 0.08D);
            }
        } else if ("royal_evoker_court".equals(avatar.style) && age >= 68 && age % 10 == 0) {
            Vec3 throne = target.position();
            sendRing(level, throne.x, throne.y + 0.12D, throne.z, 5.0D + Math.min(5.0D, (age - 68) * 0.05D), ParticleTypes.WITCH, 96);
            level.sendParticles(ParticleTypes.CRIT, throne.x, throne.y + 0.45D, throne.z, 80, 6.5D, 0.25D, 6.5D, 0.08D);
            level.sendParticles(ParticleTypes.WITCH, throne.x, throne.y + 1.0D, throne.z, 42, 5.8D, 0.9D, 5.8D, 0.06D);
            if (age % 20 == 0) {
                playGlobalSkillSound(level, SoundEvents.EVOKER_PREPARE_ATTACK, 1.05F, 0.68F);
            }
        } else if ("sculk_moon_horror".equals(avatar.style) && age >= 42 && age % 20 == 0) {
            LivingEntity beamTarget = randomPveEnemy(player, 20.0D);
            if (beamTarget == null) {
                beamTarget = target;
            }
            Vec3 from = center.add(0.0D, 0.5D, 0.0D);
            Vec3 to = beamTarget.position().add(0.0D, beamTarget.getBbHeight() * 0.65D, 0.0D);
            slashLine(level, from, to, ParticleTypes.SONIC_BOOM);
            slashLine(level, from.add(0.0D, 0.3D, 0.0D), to, ParticleTypes.SCULK_SOUL);
            playGlobalSkillSound(level, SoundEvents.WARDEN_SONIC_BOOM, 1.45F, 0.8F);
            playGlobalSkillSound(level, SoundEvents.WARDEN_ANGRY, 0.8F, 0.55F);
            beamTarget.hurt(player.damageSources().sonicBoom(player), Math.max(6.0F, avatar.damage));
            beamTarget.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 0, true, false));
            beamTarget.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 5, true, false));
            fakeFloorCircle(player, beamTarget.position(), 4.0D, 130, avatarFloorPalette("sculk_moon_horror"), 0.84D);
            impactFlashAndShake(player, beamTarget.position(), 18.0D, false);
        } else if ("abyss_kraken".equals(avatar.style) && age >= 56 && age % 10 == 0) {
            AABB area = new AABB(target.getX() - 13.0D, target.getY() - 4.0D, target.getZ() - 13.0D, target.getX() + 13.0D, target.getY() + 7.0D, target.getZ() + 13.0D);
            List<LivingEntity> enemies = level.getEntitiesOfClass(LivingEntity.class, area, e -> e.isAlive() && isPveEnemy(e));
            if (age % 20 == 0) {
                fakeWaterCircle(player, target.position(), 9.0D, 70, 0.26D);
            }
            for (int i = 0; i < Math.min(3, enemies.size()); i++) {
                LivingEntity entity = enemies.get(player.getRandom().nextInt(enemies.size()));
                slashLine(level, center.add(player.getRandom().nextDouble() * 8.0D - 4.0D, 4.0D, player.getRandom().nextDouble() * 8.0D - 4.0D), entity.position().add(0.0D, 0.6D, 0.0D), ParticleTypes.SQUID_INK);
                entity.hurt(player.damageSources().magic(), Math.max(5.0F, avatar.damage * 0.20F));
                pullToward(entity, target.position(), 0.7D);
                level.sendParticles(ParticleTypes.SQUID_INK, entity.getX(), entity.getY() + 1.0D, entity.getZ(), 30, 0.65D, 0.55D, 0.65D, 0.08D);
            }
        } else if ("orbital_cannon".equals(avatar.style) && age >= 45 && age % 8 == 0) {
            LivingEntity beamTarget = randomPveEnemy(player, 20.0D);
            if (beamTarget == null) {
                beamTarget = target;
            }
            Vec3 top = center.add(0.0D, -1.2D, 0.0D);
            Vec3 bottom = beamTarget.position().add(0.0D, 0.6D, 0.0D);
            slashLine(level, top, bottom, ParticleTypes.ELECTRIC_SPARK);
            slashLine(level, top.add(0.25D, 0.0D, 0.25D), bottom, ParticleTypes.END_ROD);
            beamTarget.hurt(player.damageSources().magic(), Math.max(8.0F, avatar.damage * 0.16F));
            beamTarget.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0, true, false));
            playGlobalSkillSound(level, SoundEvents.BEACON_POWER_SELECT, 1.1F, 1.5F);
            playGlobalSkillSound(level, SoundEvents.LIGHTNING_BOLT_IMPACT, 0.85F, 1.35F);
        } else if ("ocean_emperor".equals(avatar.style) && age >= 52 && age % 8 == 0) {
            fakeFloorCircle(player, target.position(), 12.0D, 90, avatarFloorPalette("ocean_emperor"), 0.42D);
            if (age % 16 == 0) {
                fakeWaterCircle(player, target.position(), 10.5D, 70, 0.32D);
            }
            level.sendParticles(ParticleTypes.SPLASH, target.getX(), target.getY() + 0.65D, target.getZ(), 60, 8.0D, 0.6D, 8.0D, 0.18D);
        }
    }

    private static Vec3 avatarCenter(ActiveElementalAvatar avatar, LivingEntity target, int tick) {
        int age = Math.max(0, tick - avatar.startTick);
        Vec3 targetCenter = target.position().add(0.0D, Math.max(1.0D, target.getBbHeight() * 0.5D), 0.0D);
        if ("sculk_moon_horror".equals(avatar.style)) {
            double sway = Math.sin(age * 0.06D) * 1.25D;
            return targetCenter.add(sway, 16.0D + Math.sin(age * 0.04D) * 0.8D, Math.cos(age * 0.05D) * 1.25D);
        }
        if ("royal_evoker_court".equals(avatar.style)) {
            double rise = Math.min(1.0D, age / 90.0D);
            return targetCenter.add(0.0D, 2.0D + rise * 6.0D + Math.sin(age * 0.08D) * 0.35D, 0.0D);
        }
        if ("abyss_kraken".equals(avatar.style)) {
            Vec3 fixedCenter = avatar.anchor.add(0.0D, Math.max(1.0D, target.getBbHeight() * 0.5D), 0.0D);
            double rise = Math.min(1.0D, age / 82.0D);
            double y = avatar.perch.y + rise * 10.5D;
            return new Vec3(fixedCenter.x, y, fixedCenter.z);
        }
        if ("orbital_cannon".equals(avatar.style)) {
            Vec3 fixedCenter = avatar.anchor.add(0.0D, Math.max(1.0D, target.getBbHeight() * 0.5D), 0.0D);
            return fixedCenter.add(0.0D, 18.0D, 0.0D);
        }
        if ("frost_leviathan".equals(avatar.style) || "worldroot_titan".equals(avatar.style)) {
            double rise = Math.min(1.0D, age / 78.0D);
            double y = avatar.perch.y + rise * 10.5D;
            if (age > 104) {
                double dive = Math.min(1.0D, (age - 104) / 32.0D);
                y = y + (targetCenter.y - y) * dive;
            }
            return new Vec3(targetCenter.x, y, targetCenter.z);
        }
        double hold = Math.min(1.0D, age / 70.0D);
        Vec3 high = avatar.perch.lerp(targetCenter.add(0.0D, 11.0D, 0.0D), hold * 0.35D);
        if (age <= 104) {
            return high;
        }
        double dive = Math.min(1.0D, (age - 104) / 32.0D);
        return high.lerp(targetCenter, dive);
    }

    private static List<CloudBlockOffset> buildElementalAvatarOffsets(ServerPlayer player, String style) {
        ArrayList<CloudBlockOffset> offsets = new ArrayList<>();
        List<BlockState> palette = avatarBlockPalette(style);
        if ("crimson_seraph".equals(style) || "solar_archangel".equals(style)) {
            addBodyColumn(offsets, palette, player, 0, 0, 0, 7, 3);
            addWideWings(offsets, palette, player, 13, 7, true);
            addFangs(offsets, palette, player, 5, 7);
        } else if ("void_reaper".equals(style) || "sculk_moon_horror".equals(style)) {
            for (int r = 0; r <= 7; r++) {
                for (int x = -r; x <= r; x++) {
                    for (int z = -r; z <= r; z++) {
                        double d = Math.sqrt(x * x + z * z);
                        if (Math.abs(d - r) < 0.85D && player.getRandom().nextDouble() < 0.68D) {
                            offsets.add(new CloudBlockOffset(x, r / 3, z, randomState(player, palette)));
                        }
                    }
                }
            }
            addBodyColumn(offsets, palette, player, 0, -2, 0, 9, 2);
            addFangs(offsets, palette, player, 10, 11);
        } else if ("worldroot_titan".equals(style)) {
            addBodyColumn(offsets, palette, player, 0, 0, 0, 16, 4);
            addRootArms(offsets, palette, player, 13, 9);
            for (int y = 12; y <= 18; y++) {
                int radius = 8 - Math.abs(15 - y);
                for (int x = -radius; x <= radius; x++) {
                    for (int z = -radius; z <= radius; z++) {
                        if (x * x + z * z <= radius * radius && player.getRandom().nextDouble() < 0.45D) {
                            offsets.add(new CloudBlockOffset(x, y, z, randomState(player, palette)));
                        }
                    }
                }
            }
        } else if ("royal_evoker_court".equals(style)) {
            for (int x = -6; x <= 6; x++) {
                for (int z = -6; z <= 6; z++) {
                    if ((Math.abs(x) == 6 || Math.abs(z) == 6 || player.getRandom().nextDouble() < 0.16D) && player.getRandom().nextDouble() < 0.82D) {
                        offsets.add(new CloudBlockOffset(x, 0, z, randomState(player, palette)));
                    }
                }
            }
            addBodyColumn(offsets, palette, player, 0, 1, 0, 7, 3);
            addFangs(offsets, palette, player, 12, 6);
        } else if ("ocean_emperor".equals(style) || "frost_leviathan".equals(style)) {
            for (int z = -16; z <= 16; z++) {
                int width = Math.max(2, 8 - Math.abs(z) / 2);
                for (int x = -width; x <= width; x++) {
                    if (player.getRandom().nextDouble() < 0.76D) {
                        int y = (int) Math.round(Math.sin(z * 0.6D) * 1.8D);
                        offsets.add(new CloudBlockOffset(x, y, z, randomState(player, palette)));
                        if (Math.abs(x) <= 2 && player.getRandom().nextDouble() < 0.42D) {
                            offsets.add(new CloudBlockOffset(x, y + 1, z, randomState(player, palette)));
                        }
                    }
                }
            }
            addFangs(offsets, palette, player, 11, 18);
        } else if ("abyss_kraken".equals(style)) {
            addBodyColumn(offsets, palette, player, 0, 0, 0, 10, 6);
            for (int arm = 0; arm < 8; arm++) {
                double angle = arm * Math.PI * 2.0D / 8.0D;
                for (int i = 1; i <= 18; i++) {
                    int x = (int) Math.round(Math.cos(angle) * i);
                    int z = (int) Math.round(Math.sin(angle) * i);
                    int y = (int) Math.round(Math.sin(i * 0.8D) * 2.5D) + 2;
                    offsets.add(new CloudBlockOffset(x, y, z, randomState(player, palette)));
                    if (i % 2 == 0) {
                        offsets.add(new CloudBlockOffset(x, y + 1, z, randomState(player, palette)));
                    }
                    if (i % 3 == 0) {
                        offsets.add(new CloudBlockOffset(x, y + 1, z, randomState(player, palette)));
                    }
                }
            }
        } else if ("orbital_cannon".equals(style)) {
            for (int y = -2; y <= 2; y++) {
                int radius = 7 - Math.abs(y);
                for (int x = -radius; x <= radius; x++) {
                    for (int z = -radius; z <= radius; z++) {
                        if (x * x + z * z <= radius * radius && player.getRandom().nextDouble() < 0.58D) {
                            offsets.add(new CloudBlockOffset(x, y, z, randomState(player, palette)));
                        }
                    }
                }
            }
            for (int arm = 0; arm < 4; arm++) {
                double angle = arm * Math.PI * 0.5D;
                for (int i = 6; i <= 18; i++) {
                    offsets.add(new CloudBlockOffset((int) Math.round(Math.cos(angle) * i), 0, (int) Math.round(Math.sin(angle) * i), randomState(player, palette)));
                }
            }
        }
        if (offsets.isEmpty()) {
            addBodyColumn(offsets, palette, player, 0, 0, 0, 8, 3);
        }
        return offsets;
    }

    private static void addBodyColumn(List<CloudBlockOffset> offsets, List<BlockState> palette, ServerPlayer player, int cx, int cy, int cz, int height, int radius) {
        for (int y = 0; y < height; y++) {
            int r = Math.max(1, radius - Math.abs(y - height / 2) / 3);
            for (int x = -r; x <= r; x++) {
                for (int z = -r; z <= r; z++) {
                    if (x * x + z * z <= r * r && player.getRandom().nextDouble() < 0.7D) {
                        offsets.add(new CloudBlockOffset(cx + x, cy + y, cz + z, randomState(player, palette)));
                    }
                }
            }
        }
    }

    private static void addWideWings(List<CloudBlockOffset> offsets, List<BlockState> palette, ServerPlayer player, int width, int height, boolean upward) {
        for (int side = -1; side <= 1; side += 2) {
            for (int x = 2; x <= width; x++) {
                int maxY = Math.max(1, height - x / 3);
                for (int y = 0; y <= maxY; y++) {
                    int z = upward ? y - x / 5 : x / 5 - y;
                    if (player.getRandom().nextDouble() < 0.74D) {
                        offsets.add(new CloudBlockOffset(side * x, y + 2, z, randomState(player, palette)));
                    }
                }
            }
        }
    }

    private static void addFangs(List<CloudBlockOffset> offsets, List<BlockState> palette, ServerPlayer player, int width, int length) {
        for (int side = -1; side <= 1; side += 2) {
            for (int i = 0; i < length; i++) {
                int x = side * Math.max(1, width - i / 2);
                offsets.add(new CloudBlockOffset(x, -i / 4, -i, randomState(player, palette)));
            }
        }
    }

    private static void addRootArms(List<CloudBlockOffset> offsets, List<BlockState> palette, ServerPlayer player, int length, int yBase) {
        for (int arm = 0; arm < 6; arm++) {
            double angle = arm * Math.PI * 2.0D / 6.0D;
            for (int i = 2; i <= length; i++) {
                int x = (int) Math.round(Math.cos(angle) * i);
                int z = (int) Math.round(Math.sin(angle) * i);
                offsets.add(new CloudBlockOffset(x, yBase + (i % 3), z, randomState(player, palette)));
            }
        }
    }

    private static BlockState randomState(ServerPlayer player, List<BlockState> palette) {
        return palette.get(player.getRandom().nextInt(palette.size()));
    }

    private static List<BlockState> avatarBlockPalette(String style) {
        return switch (style) {
            case "frost_leviathan" -> List.of(Blocks.BLUE_ICE.defaultBlockState(), Blocks.PACKED_ICE.defaultBlockState(), Blocks.ICE.defaultBlockState(), Blocks.SNOW_BLOCK.defaultBlockState(), Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState(), Blocks.WHITE_CONCRETE.defaultBlockState());
            case "crimson_seraph" -> List.of(Blocks.REDSTONE_BLOCK.defaultBlockState(), Blocks.RED_CONCRETE.defaultBlockState(), Blocks.RED_WOOL.defaultBlockState(), Blocks.NETHER_WART_BLOCK.defaultBlockState(), Blocks.CRIMSON_HYPHAE.defaultBlockState());
            case "solar_archangel" -> List.of(Blocks.GOLD_BLOCK.defaultBlockState(), Blocks.GLOWSTONE.defaultBlockState(), Blocks.WHITE_CONCRETE.defaultBlockState(), Blocks.YELLOW_CONCRETE.defaultBlockState(), Blocks.SMOOTH_QUARTZ.defaultBlockState());
            case "void_reaper" -> List.of(Blocks.OBSIDIAN.defaultBlockState(), Blocks.CRYING_OBSIDIAN.defaultBlockState(), Blocks.BLACK_CONCRETE.defaultBlockState(), Blocks.PURPLE_CONCRETE.defaultBlockState(), Blocks.END_STONE.defaultBlockState());
            case "worldroot_titan" -> List.of(Blocks.OAK_LOG.defaultBlockState(), Blocks.MANGROVE_ROOTS.defaultBlockState(), Blocks.ROOTED_DIRT.defaultBlockState(), Blocks.OAK_LEAVES.defaultBlockState(), Blocks.AZALEA_LEAVES.defaultBlockState(), Blocks.MOSS_BLOCK.defaultBlockState());
            case "royal_evoker_court" -> List.of(Blocks.STONE_BRICKS.defaultBlockState(), Blocks.CHISELED_STONE_BRICKS.defaultBlockState(), Blocks.PURPLE_CONCRETE.defaultBlockState(), Blocks.AMETHYST_BLOCK.defaultBlockState(), Blocks.OBSIDIAN.defaultBlockState());
            case "ocean_emperor" -> List.of(Blocks.PRISMARINE.defaultBlockState(), Blocks.DARK_PRISMARINE.defaultBlockState(), Blocks.SEA_LANTERN.defaultBlockState(), Blocks.BLUE_CONCRETE.defaultBlockState(), Blocks.CYAN_CONCRETE.defaultBlockState(), Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState());
            case "sculk_moon_horror" -> List.of(Blocks.SCULK.defaultBlockState(), Blocks.SCULK_CATALYST.defaultBlockState(), Blocks.SCULK_SHRIEKER.defaultBlockState(), Blocks.BLACK_CONCRETE.defaultBlockState(), Blocks.CYAN_CONCRETE.defaultBlockState(), Blocks.LIME_CONCRETE.defaultBlockState());
            case "abyss_kraken" -> List.of(Blocks.DARK_PRISMARINE.defaultBlockState(), Blocks.BLACKSTONE.defaultBlockState(), Blocks.SOUL_SAND.defaultBlockState(), Blocks.BLUE_CONCRETE.defaultBlockState(), Blocks.CYAN_TERRACOTTA.defaultBlockState(), Blocks.SCULK.defaultBlockState());
            case "orbital_cannon" -> List.of(Blocks.IRON_BLOCK.defaultBlockState(), Blocks.LIGHTNING_ROD.defaultBlockState(), Blocks.REDSTONE_BLOCK.defaultBlockState(), Blocks.GLASS.defaultBlockState(), Blocks.SEA_LANTERN.defaultBlockState(), Blocks.QUARTZ_BLOCK.defaultBlockState());
            default -> List.of(Blocks.AMETHYST_BLOCK.defaultBlockState(), Blocks.GLOWSTONE.defaultBlockState(), Blocks.QUARTZ_BLOCK.defaultBlockState());
        };
    }

    private static List<BlockState> avatarFloorPalette(String style) {
        return switch (style) {
            case "frost_leviathan" -> List.of(Blocks.BLUE_ICE.defaultBlockState(), Blocks.PACKED_ICE.defaultBlockState(), Blocks.SNOW_BLOCK.defaultBlockState(), Blocks.ICE.defaultBlockState());
            case "crimson_seraph" -> List.of(Blocks.RED_CONCRETE.defaultBlockState(), Blocks.REDSTONE_BLOCK.defaultBlockState(), Blocks.NETHER_WART_BLOCK.defaultBlockState(), Blocks.CRIMSON_NYLIUM.defaultBlockState());
            case "solar_archangel" -> List.of(Blocks.GOLD_BLOCK.defaultBlockState(), Blocks.GLOWSTONE.defaultBlockState(), Blocks.WHITE_CONCRETE.defaultBlockState(), Blocks.SMOOTH_QUARTZ.defaultBlockState());
            case "void_reaper" -> List.of(Blocks.OBSIDIAN.defaultBlockState(), Blocks.CRYING_OBSIDIAN.defaultBlockState(), Blocks.BLACKSTONE.defaultBlockState(), Blocks.PURPLE_CONCRETE.defaultBlockState());
            case "worldroot_titan" -> List.of(Blocks.ROOTED_DIRT.defaultBlockState(), Blocks.MOSS_BLOCK.defaultBlockState(), Blocks.MUD.defaultBlockState(), Blocks.OAK_LEAVES.defaultBlockState());
            case "royal_evoker_court" -> List.of(Blocks.CHISELED_STONE_BRICKS.defaultBlockState(), Blocks.STONE_BRICKS.defaultBlockState(), Blocks.AMETHYST_BLOCK.defaultBlockState(), Blocks.CRYING_OBSIDIAN.defaultBlockState());
            case "ocean_emperor" -> List.of(Blocks.PRISMARINE.defaultBlockState(), Blocks.DARK_PRISMARINE.defaultBlockState(), Blocks.SEA_LANTERN.defaultBlockState(), Blocks.BLUE_CONCRETE.defaultBlockState());
            case "sculk_moon_horror" -> List.of(Blocks.SCULK.defaultBlockState(), Blocks.SCULK_CATALYST.defaultBlockState(), Blocks.BLACK_CONCRETE.defaultBlockState(), Blocks.CRYING_OBSIDIAN.defaultBlockState());
            case "abyss_kraken" -> List.of(Blocks.DARK_PRISMARINE.defaultBlockState(), Blocks.BLACKSTONE.defaultBlockState(), Blocks.SOUL_SAND.defaultBlockState(), Blocks.SCULK.defaultBlockState());
            case "orbital_cannon" -> List.of(Blocks.IRON_BLOCK.defaultBlockState(), Blocks.SEA_LANTERN.defaultBlockState(), Blocks.REDSTONE_BLOCK.defaultBlockState(), Blocks.SMOOTH_STONE.defaultBlockState());
            default -> avatarBlockPalette(style);
        };
    }

    private static ParticleOptions avatarParticle(String style) {
        return switch (style) {
            case "frost_leviathan" -> ParticleTypes.SNOWFLAKE;
            case "crimson_seraph" -> ParticleTypes.DAMAGE_INDICATOR;
            case "solar_archangel" -> ParticleTypes.END_ROD;
            case "void_reaper" -> ParticleTypes.REVERSE_PORTAL;
            case "worldroot_titan" -> ParticleTypes.HAPPY_VILLAGER;
            case "royal_evoker_court" -> ParticleTypes.WITCH;
            case "ocean_emperor" -> ParticleTypes.BUBBLE;
            case "sculk_moon_horror" -> ParticleTypes.SCULK_SOUL;
            case "abyss_kraken" -> ParticleTypes.SQUID_INK;
            case "orbital_cannon" -> ParticleTypes.ELECTRIC_SPARK;
            default -> ParticleTypes.ENCHANT;
        };
    }

    private static SoundEvent avatarSound(String style) {
        return switch (style) {
            case "frost_leviathan" -> SoundRegistry.FROSTBITE_FREEZE.get();
            case "crimson_seraph" -> SoundEvents.WITHER_SHOOT;
            case "solar_archangel" -> SoundEvents.BEACON_ACTIVATE;
            case "void_reaper" -> SoundEvents.ENDERMAN_SCREAM;
            case "worldroot_titan" -> SoundEvents.ROOTED_DIRT_BREAK;
            case "royal_evoker_court" -> SoundEvents.EVOKER_PREPARE_ATTACK;
            case "ocean_emperor" -> SoundEvents.TRIDENT_THUNDER;
            case "sculk_moon_horror" -> SoundEvents.WARDEN_SONIC_BOOM;
            case "abyss_kraken" -> SoundEvents.ELDER_GUARDIAN_CURSE;
            case "orbital_cannon" -> SoundEvents.BEACON_POWER_SELECT;
            default -> SoundEvents.ENCHANTMENT_TABLE_USE;
        };
    }

    private static SoundEvent avatarChargeSound(String style) {
        return switch (style) {
            case "frost_leviathan" -> SoundEvents.GLASS_PLACE;
            case "crimson_seraph" -> SoundEvents.WITHER_AMBIENT;
            case "solar_archangel" -> SoundEvents.UI_TOAST_CHALLENGE_COMPLETE;
            case "void_reaper" -> SoundEvents.END_PORTAL_SPAWN;
            case "worldroot_titan" -> SoundEvents.AZALEA_LEAVES_PLACE;
            case "royal_evoker_court" -> SoundEvents.EVOKER_CAST_SPELL;
            case "ocean_emperor" -> SoundEvents.DOLPHIN_AMBIENT_WATER;
            case "sculk_moon_horror" -> SoundEvents.WARDEN_ANGRY;
            case "abyss_kraken" -> SoundEvents.ELDER_GUARDIAN_CURSE;
            case "orbital_cannon" -> SoundEvents.BEACON_AMBIENT;
            default -> SoundEvents.AMETHYST_BLOCK_CHIME;
        };
    }

    private static float avatarPitch(String style, float base) {
        return switch (style) {
            case "frost_leviathan", "abyss_kraken", "void_reaper" -> base * 0.72F;
            case "solar_archangel", "orbital_cannon" -> base * 1.28F;
            case "ocean_emperor" -> base * 0.88F;
            default -> base;
        };
    }

    private static void avatarDiveParticles(ServerLevel level, Vec3 center, Vec3 target, String style) {
        ParticleOptions particle = avatarParticle(style);
        Vec3 dir = target.subtract(center);
        int steps = 8;
        for (int i = 0; i <= steps; i++) {
            Vec3 p = center.add(dir.scale(i / (double) steps));
            level.sendParticles(particle, p.x, p.y, p.z, 6, 0.22D, 0.22D, 0.22D, 0.04D);
        }
        if ("solar_archangel".equals(style) || "orbital_cannon".equals(style)) {
            level.sendParticles(ParticleTypes.FLASH, center.x, center.y, center.z, 1, 0.1D, 0.1D, 0.1D, 0.0D);
        }
        if ("crimson_seraph".equals(style)) {
            level.sendParticles(ParticleTypes.DRIPPING_LAVA, center.x, center.y - 0.5D, center.z, 18, 1.6D, 1.0D, 1.6D, 0.02D);
        }
    }

    private static void elementalAvatarImpact(ServerPlayer player, LivingEntity target, ActiveElementalAvatar avatar) {
        ServerLevel level = player.serverLevel();
        Vec3 pos = target.position();
        double damageRadius = avatarDamageRadius(avatar.style);
        double floorRadius = avatarFloorRadius(avatar.style);
        fakeFloorCircle(player, pos, floorRadius, 220, avatarFloorPalette(avatar.style), 0.80D);
        if ("ocean_emperor".equals(avatar.style)) {
            fakeWaterCircle(player, pos, 12.0D, 190, 0.58D);
        } else if ("abyss_kraken".equals(avatar.style)) {
            fakeWaterCircle(player, pos, 13.0D, 190, 0.42D);
        }
        avatarImpactParticles(player, pos, avatar.style);
        impactFlashAndShake(player, pos, 32, "solar_archangel".equals(avatar.style) || "orbital_cannon".equals(avatar.style) || "sculk_moon_horror".equals(avatar.style));
        float totalHeal = 0.0F;
        AABB area = new AABB(pos.x - damageRadius, pos.y - 4.0D, pos.z - damageRadius, pos.x + damageRadius, pos.y + 8.0D, pos.z + damageRadius);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity.isAlive() && isPveEnemy(entity))) {
            float dealt = avatarDamageAndControl(player, entity, pos, avatar);
            totalHeal += Math.max(0.0F, dealt);
        }
        if ("crimson_seraph".equals(avatar.style) || "solar_archangel".equals(avatar.style)) {
            player.heal(Math.min(24.0F, totalHeal * ("crimson_seraph".equals(avatar.style) ? 0.18F : 0.08F)));
        }
        if ("solar_archangel".equals(avatar.style)) {
            AABB healArea = new AABB(pos.x - 9.0D, pos.y - 4.0D, pos.z - 9.0D, pos.x + 9.0D, pos.y + 8.0D, pos.z + 9.0D);
            for (LivingEntity ally : level.getEntitiesOfClass(LivingEntity.class, healArea, entity -> entity.isAlive() && (entity == player || isDefenderRecruit(entity)))) {
                ally.heal(8.0F);
                ally.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 180, 1, true, false));
                ally.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 120, 1, true, false));
            }
            setFlag(player, "CSTSolarArchangelField", 180);
            player.getPersistentData().putDouble("CSTSolarArchangelX", pos.x);
            player.getPersistentData().putDouble("CSTSolarArchangelY", pos.y);
            player.getPersistentData().putDouble("CSTSolarArchangelZ", pos.z);
        }
        if ("orbital_cannon".equals(avatar.style)) {
            spawnOrbitalLaserBarrage(player, pos);
            setFlag(player, "CSTOrbitalCannonField", 160);
            player.getPersistentData().putDouble("CSTOrbitalCannonX", pos.x);
            player.getPersistentData().putDouble("CSTOrbitalCannonY", pos.y);
            player.getPersistentData().putDouble("CSTOrbitalCannonZ", pos.z);
        }
        if ("frost_leviathan".equals(avatar.style)) {
            setFlag(player, "CSTFrostLeviathanField", 240);
            player.getPersistentData().putDouble("CSTFrostLeviathanX", pos.x);
            player.getPersistentData().putDouble("CSTFrostLeviathanY", pos.y);
            player.getPersistentData().putDouble("CSTFrostLeviathanZ", pos.z);
        }
        if ("royal_evoker_court".equals(avatar.style)) {
            fakeFloorRing(player, pos, 10.0D, 0.9D, 220, avatarFloorPalette(avatar.style), 0.92D);
            setFlag(player, "CSTRoyalEvokerCourtArena", 160);
            player.getPersistentData().putDouble("CSTRoyalEvokerCourtX", pos.x);
            player.getPersistentData().putDouble("CSTRoyalEvokerCourtY", pos.y);
            player.getPersistentData().putDouble("CSTRoyalEvokerCourtZ", pos.z);
            player.getPersistentData().putFloat("CSTRoyalEvokerCourtDamage", avatar.damage);
        }
        playAvatarGlobalImpactSounds(level, avatar.style);
        selfTrigger(player, avatar.title + " Impact " + Math.round(avatar.damage), avatarParticle(avatar.style), 96, avatarSound(avatar.style), 0);
    }

    private static double avatarDamageRadius(String style) {
        return switch (style) {
            case "frost_leviathan" -> 11.0D;
            case "crimson_seraph", "solar_archangel", "void_reaper", "royal_evoker_court", "abyss_kraken", "orbital_cannon" -> 10.0D;
            case "ocean_emperor" -> 9.0D;
            case "sculk_moon_horror" -> 10.0D;
            default -> 10.0D;
        };
    }

    private static double avatarFloorRadius(String style) {
        return switch (style) {
            case "frost_leviathan" -> 16.0D;
            case "crimson_seraph", "solar_archangel", "void_reaper", "abyss_kraken", "orbital_cannon" -> 14.0D;
            case "worldroot_titan", "ocean_emperor" -> 12.0D;
            case "sculk_moon_horror" -> 9.0D;
            default -> 12.0D;
        };
    }

    private static void avatarImpactParticles(ServerPlayer player, Vec3 pos, String style) {
        ServerLevel level = player.serverLevel();
        ParticleOptions particle = avatarParticle(style);
        sendRing(level, pos.x, pos.y + 0.14D, pos.z, 6.0D, particle, 140);
        sendRing(level, pos.x, pos.y + 0.35D, pos.z, 10.0D, particle, 190);
        sendRing(level, pos.x, pos.y + 0.55D, pos.z, avatarFloorRadius(style), particle, 220);
        level.sendParticles(particle, pos.x, pos.y + 1.2D, pos.z, 280, 9.2D, 3.0D, 9.2D, 0.22D);
        if ("frost_leviathan".equals(style)) {
            level.sendParticles(ParticleTypes.ITEM_SNOWBALL, pos.x, pos.y + 1.0D, pos.z, 230, 10.5D, 2.2D, 10.5D, 0.14D);
            level.sendParticles(ParticleRegistry.SNOW_DUST.get(), pos.x, pos.y + 0.4D, pos.z, 260, 12.0D, 0.9D, 12.0D, 0.09D);
        } else if ("crimson_seraph".equals(style)) {
            level.sendParticles(ParticleTypes.DAMAGE_INDICATOR, pos.x, pos.y + 1.4D, pos.z, 260, 9.5D, 2.8D, 9.5D, 0.18D);
            level.sendParticles(ParticleTypes.DRIPPING_LAVA, pos.x, pos.y + 1.6D, pos.z, 150, 9.5D, 2.3D, 9.5D, 0.04D);
            level.sendParticles(ParticleTypes.LARGE_SMOKE, pos.x, pos.y + 2.2D, pos.z, 110, 8.0D, 2.4D, 8.0D, 0.08D);
        } else if ("solar_archangel".equals(style)) {
            level.sendParticles(ParticleTypes.FLASH, pos.x, pos.y + 1.3D, pos.z, 16, 3.5D, 0.8D, 3.5D, 0.0D);
            level.sendParticles(ParticleTypes.END_ROD, pos.x, pos.y + 2.0D, pos.z, 380, 9.5D, 4.0D, 9.5D, 0.18D);
        } else if ("worldroot_titan".equals(style)) {
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER, pos.x, pos.y + 1.0D, pos.z, 240, 11.0D, 2.4D, 11.0D, 0.09D);
            level.sendParticles(ParticleTypes.COMPOSTER, pos.x, pos.y + 0.4D, pos.z, 170, 11.0D, 0.8D, 11.0D, 0.05D);
        } else if ("ocean_emperor".equals(style)) {
            level.sendParticles(ParticleTypes.SPLASH, pos.x, pos.y + 1.0D, pos.z, 360, 10.5D, 2.0D, 10.5D, 0.24D);
            level.sendParticles(ParticleTypes.BUBBLE, pos.x, pos.y + 1.8D, pos.z, 260, 10.0D, 2.8D, 10.0D, 0.14D);
        } else if ("abyss_kraken".equals(style)) {
            level.sendParticles(ParticleTypes.SQUID_INK, pos.x, pos.y + 1.0D, pos.z, 340, 11.0D, 2.8D, 11.0D, 0.15D);
            level.sendParticles(ParticleTypes.SOUL, pos.x, pos.y + 0.5D, pos.z, 220, 10.0D, 1.8D, 10.0D, 0.08D);
        } else if ("sculk_moon_horror".equals(style)) {
            level.sendParticles(ParticleTypes.SCULK_SOUL, pos.x, pos.y + 1.0D, pos.z, 280, 9.5D, 2.8D, 9.5D, 0.14D);
            level.sendParticles(ParticleTypes.SONIC_BOOM, pos.x, pos.y + 1.2D, pos.z, 28, 6.5D, 1.4D, 6.5D, 0.0D);
        } else if ("orbital_cannon".equals(style)) {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.x, pos.y + 1.0D, pos.z, 420, 10.5D, 3.0D, 10.5D, 0.22D);
            level.sendParticles(ParticleTypes.FLASH, pos.x, pos.y + 1.5D, pos.z, 20, 4.0D, 1.0D, 4.0D, 0.0D);
        }
    }

    private static float avatarDamageAndControl(ServerPlayer player, LivingEntity entity, Vec3 center, ActiveElementalAvatar avatar) {
        float damage = Math.max(10.0F, avatar.damage);
        String style = avatar.style;
        if ("solar_archangel".equals(style) && entity.getMobType() == MobType.UNDEAD) {
            damage *= 1.35F;
            entity.setSecondsOnFire(8);
        }
        entity.hurt(player.damageSources().magic(), damage);
        if ("frost_leviathan".equals(style)) {
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 180, 7, true, false));
            entity.addEffect(new MobEffectInstance(MobEffectRegistry.CHILLED.get(), 160, 1, true, false));
            entity.setTicksFrozen(Math.max(entity.getTicksFrozen(), 180));
        } else if ("crimson_seraph".equals(style)) {
            for (int i = 0; i < 4; i++) {
                applyStackingBleed(player, entity, "Crimson Seraph Bleed", false);
            }
            entity.addEffect(new MobEffectInstance(MobEffects.WITHER, 240, 1, true, false));
        } else if ("void_reaper".equals(style) || "abyss_kraken".equals(style)) {
            pullToward(entity, center, "abyss_kraken".equals(style) ? 1.45D : 1.2D);
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 110, 4, true, false));
            entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 110, 2, true, false));
        } else if ("worldroot_titan".equals(style)) {
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 160, 7, true, false));
            entity.addEffect(new MobEffectInstance(MobEffects.POISON, 80, 1, true, false));
        } else if ("royal_evoker_court".equals(style)) {
            entity.addEffect(new MobEffectInstance(MobEffects.LEVITATION, 34, 0, true, false));
            entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0, true, false));
        } else if ("ocean_emperor".equals(style)) {
            pullToward(entity, center, 1.0D);
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 3, true, false));
            entity.hurt(player.damageSources().drown(), damage * 0.22F);
        } else if ("sculk_moon_horror".equals(style)) {
            entity.addEffect(new MobEffectInstance(MobEffects.DARKNESS, 160, 0, true, false));
            entity.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 160, 1, true, false));
            entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 160, 2, true, false));
            entity.addEffect(new MobEffectInstance(MobEffects.WITHER, 100, 0, true, false));
        } else if ("orbital_cannon".equals(style)) {
            entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, 120, 0, true, false));
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2, true, false));
        }
        return damage;
    }

    private static void tickElementalImpactFields(ServerPlayer player) {
        CompoundTag tag = player.getPersistentData();
        ServerLevel level = player.serverLevel();
        if (flag(player, "CSTFrostLeviathanField")) {
            Vec3 center = new Vec3(tag.getDouble("CSTFrostLeviathanX"), tag.getDouble("CSTFrostLeviathanY"), tag.getDouble("CSTFrostLeviathanZ"));
            if (player.tickCount % 10 == 0) {
                sendRing(level, center.x, center.y + 0.15D, center.z, 11.0D, ParticleTypes.SNOWFLAKE, 120);
                level.sendParticles(ParticleRegistry.SNOW_DUST.get(), center.x, center.y + 0.45D, center.z, 150, 10.0D, 0.7D, 10.0D, 0.08D);
            }
            AABB area = new AABB(center.x - 11.0D, center.y - 4.0D, center.z - 11.0D, center.x + 11.0D, center.y + 6.0D, center.z + 11.0D);
            for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, e -> e.isAlive() && isPveEnemy(e))) {
                entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 35, 6, true, false));
                entity.addEffect(new MobEffectInstance(MobEffectRegistry.CHILLED.get(), 45, 1, true, false));
                entity.setTicksFrozen(Math.max(entity.getTicksFrozen(), 120));
                if (player.tickCount % 20 == 0) {
                    entity.hurt(player.damageSources().freeze(), 3.0F);
                }
            }
        }
        if (flag(player, "CSTSolarArchangelField")) {
            Vec3 center = new Vec3(tag.getDouble("CSTSolarArchangelX"), tag.getDouble("CSTSolarArchangelY"), tag.getDouble("CSTSolarArchangelZ"));
            if (player.tickCount % 10 == 0) {
                sendRing(level, center.x, center.y + 0.18D, center.z, 9.0D, ParticleTypes.END_ROD, 128);
                level.sendParticles(ParticleTypes.FLASH, center.x, center.y + 1.6D, center.z, 2, 2.4D, 0.4D, 2.4D, 0.0D);
            }
            AABB area = new AABB(center.x - 9.0D, center.y - 4.0D, center.z - 9.0D, center.x + 9.0D, center.y + 6.0D, center.z + 9.0D);
            for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, e -> e.isAlive())) {
                if (entity == player || isDefenderRecruit(entity)) {
                    entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 35, 0, true, false));
                    if (player.tickCount % 20 == 0) {
                        entity.heal(2.0F);
                    }
                } else if (isPveEnemy(entity) && entity.getMobType() == MobType.UNDEAD) {
                    entity.setSecondsOnFire(4);
                    entity.hurt(player.damageSources().onFire(), 3.0F);
                }
            }
        }
        if (flag(player, "CSTOrbitalCannonField")) {
            Vec3 center = new Vec3(tag.getDouble("CSTOrbitalCannonX"), tag.getDouble("CSTOrbitalCannonY"), tag.getDouble("CSTOrbitalCannonZ"));
            if (player.tickCount % 8 == 0) {
                sendRing(level, center.x, center.y + 0.2D, center.z, 14.0D, ParticleTypes.ELECTRIC_SPARK, 150);
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, center.x, center.y + 0.75D, center.z, 180, 12.0D, 0.7D, 12.0D, 0.22D);
            }
            if (player.tickCount % 24 == 0) {
                playGlobalSkillSound(level, SoundEvents.BEACON_POWER_SELECT, 0.95F, 1.45F);
                playGlobalSkillSound(level, SoundEvents.LIGHTNING_BOLT_IMPACT, 0.75F, 1.65F);
            }
            AABB area = new AABB(center.x - 14.0D, center.y - 4.0D, center.z - 14.0D, center.x + 14.0D, center.y + 8.0D, center.z + 14.0D);
            for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, e -> e.isAlive() && isPveEnemy(e))) {
                entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 2, true, false));
                if (player.tickCount % 12 == 0) {
                    entity.hurt(player.damageSources().magic(), 5.0F);
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK, entity.getX(), entity.getY() + 1.0D, entity.getZ(), 36, 0.55D, 0.8D, 0.55D, 0.18D);
                }
            }
        }
        if (flag(player, "CSTRoyalEvokerCourtArena")) {
            Vec3 center = new Vec3(tag.getDouble("CSTRoyalEvokerCourtX"), tag.getDouble("CSTRoyalEvokerCourtY"), tag.getDouble("CSTRoyalEvokerCourtZ"));
            float damage = Math.max(4.0F, tag.getFloat("CSTRoyalEvokerCourtDamage") * 0.10F);
            if (player.tickCount % 10 == 0) {
                sendRing(level, center.x, center.y + 0.16D, center.z, 10.0D, ParticleTypes.WITCH, 144);
                sendRing(level, center.x, center.y + 0.34D, center.z, 6.0D, ParticleTypes.CRIT, 96);
                level.sendParticles(ParticleTypes.WITCH, center.x, center.y + 1.0D, center.z, 120, 8.5D, 1.0D, 8.5D, 0.08D);
                fakeFloorRing(player, center, 10.0D, 0.9D, 80, avatarFloorPalette("royal_evoker_court"), 0.94D);
                playGlobalSkillSound(level, SoundEvents.EVOKER_CAST_SPELL, 1.05F, 0.72F);
            }
            AABB area = new AABB(center.x - 10.0D, center.y - 4.0D, center.z - 10.0D, center.x + 10.0D, center.y + 8.0D, center.z + 10.0D);
            for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, e -> e.isAlive() && isPveEnemy(e))) {
                if (player.tickCount % 10 == 0) {
                    Vec3 base = entity.position();
                    level.sendParticles(ParticleTypes.CRIT, base.x, base.y + 0.18D, base.z, 42, 0.62D, 0.18D, 0.62D, 0.12D);
                    level.sendParticles(ParticleTypes.WITCH, base.x, base.y + 0.75D, base.z, 18, 0.42D, 0.7D, 0.42D, 0.06D);
                    sendRing(level, base.x, base.y + 0.08D, base.z, 1.7D, ParticleTypes.CRIT, 32);
                    entity.hurt(player.damageSources().magic(), damage);
                    entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 5, true, false));
                    entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, 40, 0, true, false));
                }
            }
        }
    }

    private static void pullToward(LivingEntity entity, Vec3 center, double strength) {
        Vec3 pull = center.subtract(entity.position());
        if (pull.lengthSqr() < 0.001D) {
            return;
        }
        Vec3 normalized = pull.normalize().scale(strength);
        entity.push(normalized.x, Math.min(0.55D, normalized.y + 0.28D), normalized.z);
        entity.hurtMarked = true;
    }

    private static void spawnOrbitalLaserBarrage(ServerPlayer player, Vec3 center) {
        ServerLevel level = player.serverLevel();
        AABB area = new AABB(center.x - 12.0D, center.y - 5.0D, center.z - 12.0D, center.x + 12.0D, center.y + 10.0D, center.z + 12.0D);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity.isAlive() && isPveEnemy(entity));
        int beams = Math.min(12, targets.size());
        for (int i = 0; i < beams; i++) {
            LivingEntity target = targets.get(i);
            Vec3 top = target.position().add(0.0D, 16.0D, 0.0D);
            Vec3 bottom = target.position().add(0.0D, 0.6D, 0.0D);
            Vec3 dir = bottom.subtract(top);
            for (int s = 0; s <= 16; s++) {
                Vec3 p = top.add(dir.scale(s / 16.0D));
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 7, 0.12D, 0.12D, 0.12D, 0.04D);
                if (s % 4 == 0) {
                    level.sendParticles(ParticleTypes.END_ROD, p.x, p.y, p.z, 3, 0.08D, 0.08D, 0.08D, 0.01D);
                }
            }
            playGlobalSkillSound(level, SoundEvents.BEACON_POWER_SELECT, 0.9F, 1.35F);
            if (i % 3 == 0) {
                playGlobalSkillSound(level, SoundEvents.LIGHTNING_BOLT_IMPACT, 0.65F, 1.55F);
            }
        }
    }

    private static void startPhoenixMaster(ServerPlayer player, LivingEntity target, float damage) {
        ServerLevel level = player.serverLevel();
        ActivePhoenixMaster old = ACTIVE_PHOENIX_MASTERS.remove(player.getUUID());
        if (old != null) {
            restoreManagedFakeBlocks(level, old.currentBlocks);
        }
        Vec3 perch = player.position().add(0.0D, 14.0D, 0.0D);
        ActivePhoenixMaster phoenix = new ActivePhoenixMaster(target.getUUID(), perch, Math.max(10.0F, damage), player.tickCount, player.tickCount + 145, buildPhoenixOffsets(player));
        ACTIVE_PHOENIX_MASTERS.put(player.getUUID(), phoenix);
        selfTrigger(player, "Phoenix Master", ParticleTypes.FLAME, 100, SoundEvents.BLAZE_AMBIENT, 0);
        level.playSound(null, player.blockPosition(), SoundEvents.PHANTOM_FLAP, SoundSource.PLAYERS, 1.45F, 0.8F);
        level.playSound(null, player.blockPosition(), SoundEvents.ENDER_DRAGON_GROWL, SoundSource.PLAYERS, 1.25F, 1.55F);
        level.playSound(null, player.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 1.35F, 0.75F);
    }

    static void combatPhoenix(ServerPlayer player, LivingEntity target, float fireDamage) {
        if (cooldown(player, "CST_cd_phoenix_master", 1500))
            startPhoenixMaster(player, target, Math.max(10.0F, fireDamage * 15.0F));
    }

    private static List<CloudBlockOffset> buildPhoenixOffsets(ServerPlayer player) {
        ArrayList<CloudBlockOffset> offsets = new ArrayList<>();
        List<BlockState> fire = List.of(
                Blocks.ORANGE_CONCRETE.defaultBlockState(),
                Blocks.ORANGE_WOOL.defaultBlockState(),
                Blocks.RED_CONCRETE.defaultBlockState(),
                Blocks.YELLOW_CONCRETE.defaultBlockState(),
                Blocks.MAGMA_BLOCK.defaultBlockState());
        for (int z = -4; z <= 7; z++) {
            int half = z <= 0 ? 3 : 4;
            for (int x = -half; x <= half; x++) {
                offsets.add(new CloudBlockOffset(x, 0, z, fire.get(player.getRandom().nextInt(fire.size()))));
                if (Math.abs(x) <= 2 && z >= -1 && z <= 4 && player.getRandom().nextDouble() < 0.58D) {
                    offsets.add(new CloudBlockOffset(x, 1, z, Blocks.YELLOW_WOOL.defaultBlockState()));
                }
            }
        }
        for (int z = -2; z <= 4; z++) {
            int width = 14 - Math.abs(z) * 2;
            for (int side = -1; side <= 1; side += 2) {
                for (int x = 2; x <= width; x++) {
                    if (player.getRandom().nextDouble() < 0.86D) {
                        int y = x > 8 ? -1 : (x < 5 ? 1 : 0);
                        offsets.add(new CloudBlockOffset(side * x, y, z + player.getRandom().nextInt(2), fire.get(player.getRandom().nextInt(fire.size()))));
                        if (x % 3 == 0) {
                            offsets.add(new CloudBlockOffset(side * x, y + 1, z, Blocks.MAGMA_BLOCK.defaultBlockState()));
                        }
                    }
                }
            }
        }
        for (int z = 7; z <= 14; z++) {
            int width = Math.max(0, 14 - z);
            for (int x = -width; x <= width; x++) {
                if (player.getRandom().nextDouble() < 0.82D) {
                    offsets.add(new CloudBlockOffset(x, -1, z, z % 2 == 0 ? Blocks.RED_WOOL.defaultBlockState() : Blocks.ORANGE_WOOL.defaultBlockState()));
                }
            }
        }
        offsets.add(new CloudBlockOffset(0, 0, -5, Blocks.ORANGE_CONCRETE.defaultBlockState()));
        offsets.add(new CloudBlockOffset(0, 0, -6, Blocks.YELLOW_CONCRETE.defaultBlockState()));
        offsets.add(new CloudBlockOffset(-1, 1, -5, Blocks.GLASS.defaultBlockState()));
        offsets.add(new CloudBlockOffset(1, 1, -5, Blocks.GLASS.defaultBlockState()));
        return offsets;
    }

    private static void tickPhoenixMaster(ServerPlayer player) {
        ActivePhoenixMaster phoenix = ACTIVE_PHOENIX_MASTERS.get(player.getUUID());
        if (phoenix == null) {
            return;
        }
        ServerLevel level = player.serverLevel();
        Entity raw = level.getEntity(phoenix.target);
        LivingEntity target = raw instanceof LivingEntity living && living.isAlive() ? living : null;
        if (!has(player, "mage_phoenix_master_passive") || !player.isAlive() || player.tickCount >= phoenix.endTick || (target == null && player.tickCount - phoenix.startTick > 80)) {
            restoreManagedFakeBlocks(level, phoenix.currentBlocks);
            ACTIVE_PHOENIX_MASTERS.remove(player.getUUID());
            return;
        }
        if (target == null) {
            target = randomPveEnemy(player, 96.0D);
            if (target != null) {
                phoenix.target = target.getUUID();
            }
        }
        int age = player.tickCount - phoenix.startTick;
        Vec3 center = phoenix.perch.add(0.0D, Math.sin(age * 0.11D) * 0.35D, 0.0D);
        int visible = Math.max(4, (int) Math.ceil(phoenix.offsets.size() * Math.min(1.0D, age / 80.0D)));
        if (target != null && age >= 102) {
            Vec3 targetPos = target.position().add(0.0D, target.getBbHeight() * 0.55D, 0.0D);
            double t = Math.min(1.0D, (age - 102) / 12.0D);
            center = phoenix.perch.lerp(targetPos, t);
            visible = phoenix.offsets.size();
            slashLine(level, phoenix.lastCenter == null ? phoenix.perch : phoenix.lastCenter, center, ParticleTypes.FLAME);
            level.sendParticles(ParticleTypes.LAVA, center.x, center.y, center.z, 5, 0.3D, 0.3D, 0.3D, 0.0D);
            if (age % 3 == 0) {
                fakeFloorCircle(player, new Vec3(center.x, target.getY(), center.z), 2.2D, 120, List.of(Blocks.MAGMA_BLOCK.defaultBlockState(), Blocks.NETHERRACK.defaultBlockState(), Blocks.BLACKSTONE.defaultBlockState(), Blocks.RED_CONCRETE.defaultBlockState()), 0.58D);
            }
            if (t >= 1.0D) {
                restoreManagedFakeBlocks(level, phoenix.currentBlocks);
                phoenixExplosion(player, target.position(), phoenix.damage);
                ACTIVE_PHOENIX_MASTERS.remove(player.getUUID());
                return;
            }
        }
        if (player.tickCount >= phoenix.nextRenderTick) {
            phoenix.nextRenderTick = player.tickCount + 2;
            restoreManagedFakeBlocks(level, phoenix.currentBlocks);
            phoenix.currentBlocks.clear();
            double yaw = Math.toRadians(player.getYRot());
            for (int i = 0; i < Math.min(visible, phoenix.offsets.size()); i++) {
                CloudBlockOffset offset = phoenix.offsets.get(i);
                double rx = offset.dx() * Math.cos(yaw) - offset.dz() * Math.sin(yaw);
                double rz = offset.dx() * Math.sin(yaw) + offset.dz() * Math.cos(yaw);
                BlockPos pos = new BlockPos((int) Math.floor(center.x + rx), (int) Math.floor(center.y + offset.dy()), (int) Math.floor(center.z + rz));
                phoenix.currentBlocks.add(new FakeFloorBlock(pos, offset.state()));
            }
            sendManagedFakeBlocks(level, center, phoenix.currentBlocks, false);
        }
        phoenix.lastCenter = center;
        if (age % 5 == 0) {
            level.sendParticles(ParticleTypes.FLAME, center.x, center.y, center.z, age < 80 ? 30 : 54, 2.2D, 0.55D, 2.2D, 0.08D);
            level.sendParticles(ParticleTypes.SMALL_FLAME, center.x, center.y, center.z, 28, 3.0D, 0.4D, 3.0D, 0.05D);
        }
        if (player.tickCount >= phoenix.nextSoundTick) {
            phoenix.nextSoundTick = player.tickCount + (age < 95 ? 24 : 6);
            level.playSound(null, new BlockPos((int) center.x, (int) center.y, (int) center.z), age < 95 ? SoundEvents.PHANTOM_FLAP : SoundEvents.PHANTOM_SWOOP, SoundSource.PLAYERS, 1.0F, age < 95 ? 0.72F : 1.75F);
            if (age >= 95) {
                level.playSound(null, new BlockPos((int) center.x, (int) center.y, (int) center.z), SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 1.15F, 0.58F);
                level.playSound(null, player.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.9F, 1.85F);
            }
        }
    }

    private static void phoenixExplosion(ServerPlayer player, Vec3 pos, float damage) {
        ServerLevel level = player.serverLevel();
        double damageRadius = 10.0D;
        double heatRadius = 16.0D;
        double scorchRadius = 14.0D;
        fakeFloorCircle(player, pos, scorchRadius, 180, List.of(Blocks.MAGMA_BLOCK.defaultBlockState(), Blocks.NETHERRACK.defaultBlockState(), Blocks.BLACKSTONE.defaultBlockState(), Blocks.BASALT.defaultBlockState(), Blocks.FIRE.defaultBlockState()), 0.76D);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, pos.x, pos.y + 0.4D, pos.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        level.sendParticles(ParticleTypes.FLASH, pos.x, pos.y + 1.35D, pos.z, 18, 2.8D, 0.85D, 2.8D, 0.0D);
        level.sendParticles(ParticleTypes.FLAME, pos.x, pos.y + 1.0D, pos.z, 1100, 10.0D, 4.2D, 10.0D, 0.28D);
        level.sendParticles(ParticleTypes.SMALL_FLAME, pos.x, pos.y + 0.85D, pos.z, 760, 12.0D, 2.2D, 12.0D, 0.18D);
        level.sendParticles(ParticleTypes.LAVA, pos.x, pos.y + 0.35D, pos.z, 180, 7.0D, 1.8D, 7.0D, 0.0D);
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, pos.x, pos.y + 0.75D, pos.z, 260, 9.5D, 2.0D, 9.5D, 0.08D);
        sendRing(level, pos.x, pos.y + 0.18D, pos.z, 10.0D, ParticleTypes.FLAME, 180);
        sendRing(level, pos.x, pos.y + 0.55D, pos.z, 16.0D, ParticleTypes.SMALL_FLAME, 220);
        playGlobalSkillSound(level, SoundEvents.GENERIC_EXPLODE, 2.0F, 0.55F);
        playGlobalSkillSound(level, SoundEvents.ENDER_DRAGON_GROWL, 1.25F, 1.85F);
        playGlobalSkillSound(level, SoundEvents.BLAZE_SHOOT, 1.8F, 0.42F);
        playGlobalSkillSound(level, SoundEvents.FIRECHARGE_USE, 1.15F, 0.65F);
        impactFlashAndShake(player, pos, 30.0D, true);
        AABB area = new AABB(pos.x - heatRadius, pos.y - 3.0D, pos.z - heatRadius, pos.x + heatRadius, pos.y + 6.0D, pos.z + heatRadius);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity.isAlive() && isPveEnemy(entity))) {
            double dist = Math.max(1.0D, Math.sqrt(entity.distanceToSqr(pos)));
            if (dist <= damageRadius) {
                float scaled = (float) (damage * Math.max(0.35D, 1.0D - dist / (damageRadius + 4.0D)));
                entity.hurt(player.damageSources().onFire(), scaled);
                entity.setSecondsOnFire(14);
            } else {
                entity.setSecondsOnFire(8);
            }
            Vec3 away = entity.position().subtract(pos);
            if (away.lengthSqr() < 0.001D) {
                away = player.getLookAngle();
            }
            away = away.normalize();
            entity.push(away.x * (dist <= damageRadius ? 3.2D : 1.65D), dist <= damageRadius ? 1.85D : 0.9D, away.z * (dist <= damageRadius ? 3.2D : 1.65D));
            entity.hurtMarked = true;
        }
        selfTrigger(player, "Phoenix Impact " + Math.round(damage), ParticleTypes.FLAME, 90, SoundEvents.GENERIC_EXPLODE, 0);
    }

    private static void startDireWolf(ServerPlayer player, LivingEntity target, float damage) {
        ServerLevel level = player.serverLevel();
        ActiveDireWolf old = ACTIVE_DIRE_WOLVES.remove(player.getUUID());
        if (old != null) {
            restoreManagedFakeBlocks(level, old.currentBlocks);
        }
        Vec3 perch = player.position().add(0.0D, 11.0D, 0.0D);
        ActiveDireWolf wolf = new ActiveDireWolf(target.getUUID(), perch, Math.max(10.0F, damage), player.tickCount, player.tickCount + 145, buildDireWolfOffsets(player));
        ACTIVE_DIRE_WOLVES.put(player.getUUID(), wolf);
        selfTrigger(player, "Dire Wolf Storm", ParticleTypes.ELECTRIC_SPARK, 100, SoundEvents.WOLF_GROWL, 0);
        playGlobalSkillSound(level, SoundEvents.LIGHTNING_BOLT_THUNDER, 1.25F, 1.65F);
        playGlobalSkillSound(level, SoundEvents.WOLF_GROWL, 1.35F, 0.55F);
    }

    private static List<CloudBlockOffset> buildDireWolfOffsets(ServerPlayer player) {
        ArrayList<CloudBlockOffset> offsets = new ArrayList<>();
        List<BlockState> storm = List.of(
                Blocks.YELLOW_CONCRETE.defaultBlockState(),
                Blocks.YELLOW_WOOL.defaultBlockState(),
                Blocks.GOLD_BLOCK.defaultBlockState(),
                Blocks.GLOWSTONE.defaultBlockState(),
                Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState());
        for (int z = -4; z <= 8; z++) {
            int half = z <= 3 ? 4 : 3;
            for (int x = -half; x <= half; x++) {
                if (player.getRandom().nextDouble() < 0.90D) {
                    offsets.add(new CloudBlockOffset(x, 0, z, storm.get(player.getRandom().nextInt(storm.size()))));
                }
                if (Math.abs(x) <= 3 && z >= -2 && z <= 7 && player.getRandom().nextDouble() < 0.65D) {
                    offsets.add(new CloudBlockOffset(x, 1, z, Blocks.YELLOW_WOOL.defaultBlockState()));
                }
            }
        }
        for (int x = -6; x <= 6; x++) {
            if (player.getRandom().nextDouble() < 0.72D) {
                offsets.add(new CloudBlockOffset(x, 2, -1, Blocks.GLOWSTONE.defaultBlockState()));
            }
        }
        for (int x = -4; x <= 4; x++) {
            offsets.add(new CloudBlockOffset(x, 0, -4, storm.get(player.getRandom().nextInt(storm.size()))));
            if (Math.abs(x) <= 2) {
                offsets.add(new CloudBlockOffset(x, 1, -4, Blocks.YELLOW_CONCRETE.defaultBlockState()));
            }
        }
        offsets.add(new CloudBlockOffset(-2, 2, -5, Blocks.YELLOW_WOOL.defaultBlockState()));
        offsets.add(new CloudBlockOffset(2, 2, -5, Blocks.YELLOW_WOOL.defaultBlockState()));
        offsets.add(new CloudBlockOffset(-1, 1, -5, Blocks.LIME_CONCRETE.defaultBlockState()));
        offsets.add(new CloudBlockOffset(1, 1, -5, Blocks.LIME_CONCRETE.defaultBlockState()));
        offsets.add(new CloudBlockOffset(-1, 0, -6, Blocks.WHITE_CONCRETE.defaultBlockState()));
        offsets.add(new CloudBlockOffset(1, 0, -6, Blocks.WHITE_CONCRETE.defaultBlockState()));
        for (int z = 3; z <= 11; z++) {
            int half = Math.max(0, 6 - Math.abs(z - 4));
            for (int x = -half; x <= half; x++) {
                if (player.getRandom().nextDouble() < 0.48D) {
                    offsets.add(new CloudBlockOffset(x, 2, z, Blocks.LIGHTNING_ROD.defaultBlockState()));
                }
            }
        }
        for (int legX : new int[] {-3, -1, 1, 3}) {
            offsets.add(new CloudBlockOffset(legX, -1, -1, Blocks.GOLD_BLOCK.defaultBlockState()));
            offsets.add(new CloudBlockOffset(legX, -2, -1, Blocks.YELLOW_CONCRETE.defaultBlockState()));
            offsets.add(new CloudBlockOffset(legX, -1, 3, Blocks.GOLD_BLOCK.defaultBlockState()));
            offsets.add(new CloudBlockOffset(legX, -2, 3, Blocks.YELLOW_CONCRETE.defaultBlockState()));
        }
        for (int x = -10; x <= 10; x++) {
            if (Math.abs(x) > 4 && player.getRandom().nextDouble() < 0.64D) {
                offsets.add(new CloudBlockOffset(x, 0, player.getRandom().nextInt(6) - 2, Blocks.YELLOW_WOOL.defaultBlockState()));
            }
        }
        return offsets;
    }

    private static void tickDireWolf(ServerPlayer player) {
        ActiveDireWolf wolf = ACTIVE_DIRE_WOLVES.get(player.getUUID());
        if (wolf == null) {
            return;
        }
        ServerLevel level = player.serverLevel();
        Entity raw = level.getEntity(wolf.target);
        LivingEntity target = raw instanceof LivingEntity living && living.isAlive() ? living : null;
        if (!has(player, "mage_dire_wolf_passive") || !player.isAlive() || player.tickCount >= wolf.endTick || (target == null && player.tickCount - wolf.startTick > 80)) {
            restoreManagedFakeBlocks(level, wolf.currentBlocks);
            ACTIVE_DIRE_WOLVES.remove(player.getUUID());
            return;
        }
        if (target == null) {
            target = randomPveEnemy(player, 96.0D);
            if (target != null) {
                wolf.target = target.getUUID();
            }
        }
        int age = player.tickCount - wolf.startTick;
        Vec3 center = wolf.perch.add(0.0D, Math.sin(age * 0.14D) * 0.45D, 0.0D);
        int visible = Math.max(5, (int) Math.ceil(wolf.offsets.size() * Math.min(1.0D, age / 80.0D)));
        if (target != null && age >= 102) {
            Vec3 targetPos = target.position().add(0.0D, target.getBbHeight() * 0.65D, 0.0D);
            double t = Math.min(1.0D, (age - 102) / 10.0D);
            center = wolf.perch.lerp(targetPos, t);
            visible = wolf.offsets.size();
            slashLine(level, wolf.lastCenter == null ? wolf.perch : wolf.lastCenter, center, ParticleTypes.ELECTRIC_SPARK);
            slashLine(level, wolf.lastCenter == null ? wolf.perch : wolf.lastCenter, center.add(0.0D, 0.4D, 0.0D), ParticleTypes.FLASH);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, center.x, center.y, center.z, 12, 0.55D, 0.55D, 0.55D, 0.2D);
            if (age % 3 == 0) {
                fakeFloorCircle(player, new Vec3(center.x, target.getY(), center.z), 2.4D, 120, List.of(Blocks.YELLOW_CONCRETE.defaultBlockState(), Blocks.GLOWSTONE.defaultBlockState(), Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState(), Blocks.BLACKSTONE.defaultBlockState()), 0.62D);
            }
            if (t >= 1.0D) {
                restoreManagedFakeBlocks(level, wolf.currentBlocks);
                direWolfExplosion(player, target.position(), wolf.damage);
                ACTIVE_DIRE_WOLVES.remove(player.getUUID());
                return;
            }
        }
        if (player.tickCount >= wolf.nextRenderTick) {
            wolf.nextRenderTick = player.tickCount + 2;
            restoreManagedFakeBlocks(level, wolf.currentBlocks);
            wolf.currentBlocks.clear();
            double yaw = player.getYRot() * Math.PI / 180.0D;
            if (target != null) {
                Vec3 dir = target.position().subtract(center);
                if (dir.horizontalDistanceSqr() > 0.001D) {
                    yaw = Math.atan2(-dir.x, dir.z);
                }
            }
            for (int i = 0; i < Math.min(visible, wolf.offsets.size()); i++) {
                CloudBlockOffset offset = wolf.offsets.get(i);
                double rx = offset.dx() * Math.cos(yaw) - offset.dz() * Math.sin(yaw);
                double rz = offset.dx() * Math.sin(yaw) + offset.dz() * Math.cos(yaw);
                BlockPos pos = new BlockPos((int) Math.floor(center.x + rx), (int) Math.floor(center.y + offset.dy()), (int) Math.floor(center.z + rz));
                wolf.currentBlocks.add(new FakeFloorBlock(pos, offset.state()));
            }
            sendManagedFakeBlocks(level, center, wolf.currentBlocks, false);
        }
        wolf.lastCenter = center;
        if (age % 5 == 0) {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, center.x, center.y, center.z, age < 80 ? 36 : 70, 2.4D, 0.7D, 2.4D, 0.12D);
            level.sendParticles(ParticleTypes.FLASH, center.x, center.y + 0.6D, center.z, 2, 1.2D, 0.35D, 1.2D, 0.0D);
        }
        if (player.tickCount >= wolf.nextSoundTick) {
            wolf.nextSoundTick = player.tickCount + (age < 95 ? 24 : 6);
            level.playSound(null, new BlockPos((int) center.x, (int) center.y, (int) center.z), age < 95 ? SoundEvents.WOLF_GROWL : SoundEvents.LIGHTNING_BOLT_THUNDER, SoundSource.PLAYERS, 1.05F, age < 95 ? 0.55F : 1.65F);
        }
    }

    private static void direWolfExplosion(ServerPlayer player, Vec3 pos, float damage) {
        ServerLevel level = player.serverLevel();
        double damageRadius = 10.0D;
        double scorchRadius = 14.0D;
        fakeFloorCircle(player, pos, scorchRadius, 180, List.of(Blocks.YELLOW_CONCRETE.defaultBlockState(), Blocks.GLOWSTONE.defaultBlockState(), Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState(), Blocks.BLACKSTONE.defaultBlockState(), Blocks.LIGHT_BLUE_CONCRETE.defaultBlockState()), 0.76D);
        spawnLightningAt(level, player, pos);
        level.sendParticles(ParticleTypes.EXPLOSION_EMITTER, pos.x, pos.y + 0.4D, pos.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, pos.x, pos.y + 1.0D, pos.z, 1050, 10.0D, 3.2D, 10.0D, 0.36D);
        level.sendParticles(ParticleTypes.FLASH, pos.x, pos.y + 1.1D, pos.z, 18, 2.8D, 0.85D, 2.8D, 0.0D);
        level.sendParticles(ParticleTypes.END_ROD, pos.x, pos.y + 0.8D, pos.z, 340, 8.5D, 1.8D, 8.5D, 0.14D);
        sendRing(level, pos.x, pos.y + 0.12D, pos.z, 5.0D, ParticleTypes.ELECTRIC_SPARK, 92);
        sendRing(level, pos.x, pos.y + 0.22D, pos.z, 10.0D, ParticleTypes.ELECTRIC_SPARK, 150);
        sendRing(level, pos.x, pos.y + 0.32D, pos.z, 14.0D, ParticleTypes.FLASH, 120);
        playGlobalSkillSound(level, SoundEvents.LIGHTNING_BOLT_THUNDER, 2.0F, 0.75F);
        playGlobalSkillSound(level, SoundEvents.WOLF_GROWL, 1.45F, 0.45F);
        playGlobalSkillSound(level, SoundEvents.TRIDENT_THUNDER, 1.65F, 1.45F);
        playGlobalSkillSound(level, SoundEvents.LIGHTNING_BOLT_IMPACT, 1.15F, 0.65F);
        impactFlashAndShake(player, pos, 30.0D, false);
        AABB area = new AABB(pos.x - damageRadius, pos.y - 3.0D, pos.z - damageRadius, pos.x + damageRadius, pos.y + 5.0D, pos.z + damageRadius);
        List<LivingEntity> shocked = new ArrayList<>();
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity.isAlive() && isPveEnemy(entity))) {
            double dist = Math.max(1.0D, Math.sqrt(entity.distanceToSqr(pos)));
            float scaled = (float) (damage * Math.max(0.35D, 1.0D - dist / (damageRadius + 4.0D)));
            entity.hurt(player.damageSources().lightningBolt(), scaled);
            shocked.add(entity);
            spawnLightningAt(level, player, entity.position());
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 3, true, false));
            entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 1, true, false));
            Vec3 away = entity.position().subtract(pos);
            if (away.lengthSqr() < 0.001D) {
                away = player.getLookAngle();
            }
            away = away.normalize();
            entity.push(away.x * 3.0D, 1.8D, away.z * 3.0D);
            entity.hurtMarked = true;
        }
        for (LivingEntity source : shocked) {
            AABB chain = source.getBoundingBox().inflate(8.0D);
            for (LivingEntity chained : level.getEntitiesOfClass(LivingEntity.class, chain, entity -> entity.isAlive() && isPveEnemy(entity) && entity != source)) {
                slashLine(level, source.position().add(0.0D, source.getBbHeight() * 0.6D, 0.0D), chained.position().add(0.0D, chained.getBbHeight() * 0.6D, 0.0D), ParticleTypes.ELECTRIC_SPARK);
                chained.hurt(player.damageSources().lightningBolt(), Math.max(3.0F, damage * 0.22F));
                chained.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 2, true, false));
                if (player.getRandom().nextDouble() < 0.35D) {
                    spawnLightningAt(level, player, chained.position());
                }
            }
        }
        selfTrigger(player, "Dire Wolf Thunder Impact " + Math.round(damage), ParticleTypes.ELECTRIC_SPARK, 90, SoundEvents.LIGHTNING_BOLT_THUNDER, 0);
    }

    private static void spawnLightningAt(ServerLevel level, ServerPlayer player, Vec3 pos) {
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(pos.x, pos.y, pos.z);
            bolt.setCause(player);
            level.addFreshEntity(bolt);
        }
    }

    private static void playGlobalSkillSound(ServerLevel level, SoundEvent sound, float volume, float pitch) {
        for (ServerPlayer viewer : level.getServer().getPlayerList().getPlayers()) {
            if (viewer.isAlive()) {
                viewer.playNotifySound(sound, SoundSource.PLAYERS, volume, pitch);
            }
        }
    }

    private static void playAvatarGlobalImpactSounds(ServerLevel level, String style) {
        playGlobalSkillSound(level, avatarSound(style), 1.75F, avatarPitch(style, 0.72F));
        playGlobalSkillSound(level, SoundEvents.GENERIC_EXPLODE, 1.35F, 0.58F);
        switch (style) {
            case "phoenix_master" -> playGlobalSkillSound(level, SoundEvents.FIRECHARGE_USE, 1.3F, 0.7F);
            case "frost_leviathan" -> playGlobalSkillSound(level, SoundRegistry.ICE_IMPACT.get(), 1.45F, 0.62F);
            case "crimson_seraph" -> playGlobalSkillSound(level, SoundEvents.WITHER_SPAWN, 1.15F, 0.72F);
            case "solar_archangel" -> {
                playGlobalSkillSound(level, SoundEvents.BEACON_ACTIVATE, 1.55F, 0.82F);
                playGlobalSkillSound(level, SoundEvents.TRIDENT_THUNDER, 0.95F, 1.65F);
            }
            case "void_reaper" -> playGlobalSkillSound(level, SoundEvents.ENDERMAN_SCREAM, 1.35F, 0.58F);
            case "worldroot_titan" -> playGlobalSkillSound(level, SoundEvents.ROOTED_DIRT_BREAK, 1.35F, 0.62F);
            case "royal_evoker_court" -> {
                playGlobalSkillSound(level, SoundEvents.EVOKER_CAST_SPELL, 1.7F, 0.62F);
                playGlobalSkillSound(level, SoundEvents.EVOKER_PREPARE_ATTACK, 1.4F, 0.72F);
            }
            case "ocean_emperor" -> playGlobalSkillSound(level, SoundEvents.TRIDENT_THUNDER, 1.45F, 0.9F);
            case "sculk_moon_horror" -> {
                playGlobalSkillSound(level, SoundEvents.WARDEN_SONIC_BOOM, 1.8F, 0.62F);
                playGlobalSkillSound(level, SoundEvents.WARDEN_ROAR, 1.25F, 0.58F);
            }
            case "abyss_kraken" -> playGlobalSkillSound(level, SoundEvents.ELDER_GUARDIAN_CURSE, 1.35F, 0.65F);
            case "orbital_cannon" -> {
                playGlobalSkillSound(level, SoundEvents.BEACON_POWER_SELECT, 1.8F, 0.82F);
                playGlobalSkillSound(level, SoundEvents.LIGHTNING_BOLT_THUNDER, 1.55F, 1.35F);
            }
            default -> {
            }
        }
    }

    private static void impactFlashAndShake(ServerPlayer player, Vec3 pos, double radius, boolean fire) {
        ServerLevel level = player.serverLevel();
        playGlobalSkillSound(level, fire ? SoundEvents.GENERIC_EXPLODE : SoundEvents.WARDEN_SONIC_BOOM, fire ? 1.45F : 1.25F, fire ? 0.58F : 0.82F);
        playGlobalSkillSound(level, fire ? SoundEvents.FIRECHARGE_USE : SoundEvents.TRIDENT_THUNDER, fire ? 1.2F : 1.15F, fire ? 0.72F : 1.2F);
        double radiusSqr = radius * radius;
        for (ServerPlayer viewer : level.getServer().getPlayerList().getPlayers()) {
            if (!viewer.isAlive()) {
                continue;
            }
            boolean sameLevel = viewer.serverLevel() == level;
            double distSqr = sameLevel ? viewer.distanceToSqr(pos) : radiusSqr + 1.0D;
            boolean nearImpact = sameLevel && distSqr <= radiusSqr;
            viewer.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, nearImpact ? (fire ? 10 : 8) : 4, 0, true, false));
            if (nearImpact) {
                viewer.addEffect(new MobEffectInstance(MobEffects.CONFUSION, fire ? 24 : 18, 0, true, false));
                Vec3 away = viewer.position().subtract(pos);
                if (away.lengthSqr() < 0.001D) {
                    away = viewer.getLookAngle().scale(-1.0D);
                }
                away = away.normalize();
                double strength = Math.max(0.04D, 0.16D * (1.0D - Math.min(1.0D, Math.sqrt(distSqr) / radius)));
                viewer.push(away.x * strength, 0.055D, away.z * strength);
                viewer.hurtMarked = true;
            }
            viewer.serverLevel().sendParticles(fire ? ParticleTypes.FLASH : ParticleTypes.ELECTRIC_SPARK, viewer.getX(), viewer.getY() + 1.0D, viewer.getZ(), fire ? 2 : 16, 0.35D, 0.25D, 0.35D, fire ? 0.0D : 0.08D);
        }
    }

    private static void startGrimoireAegis(ServerPlayer player) {
        ActiveGrimoireAegis old = ACTIVE_GRIMOIRE_AEGIS.remove(player.getUUID());
        if (old != null) {
            restoreManagedFakeBlocks(player.serverLevel(), old.currentBlocks);
        }
        ACTIVE_GRIMOIRE_AEGIS.put(player.getUUID(), new ActiveGrimoireAegis(player.tickCount, player.tickCount + 600));
        player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1.2F, 0.65F);
    }

    private static void tickGrimoireAegis(ServerPlayer player) {
        ActiveGrimoireAegis aegis = ACTIVE_GRIMOIRE_AEGIS.get(player.getUUID());
        if (aegis == null) {
            return;
        }
        ServerLevel level = player.serverLevel();
        if (!has(player, "mage_grimoire_aegis_passive") || !player.isAlive() || player.tickCount >= aegis.endTick) {
            restoreManagedFakeBlocks(level, aegis.currentBlocks);
            ACTIVE_GRIMOIRE_AEGIS.remove(player.getUUID());
            selfTrigger(player, "Grimoire Aegis Fades", ParticleTypes.ENCHANT, 18, SoundEvents.BOOK_PAGE_TURN, 0);
            return;
        }
        restoreManagedFakeBlocks(level, aegis.currentBlocks);
        aegis.currentBlocks.clear();
        double radius = 2.9D;
        for (int i = 0; i < 3; i++) {
            double angle = (player.tickCount - aegis.startTick) * 0.28D + i * Math.PI * 2.0D / 3.0D;
            double x = player.getX() + Math.cos(angle) * radius;
            double z = player.getZ() + Math.sin(angle) * radius;
            int y = (int) Math.floor(player.getY() + 1.15D + Math.sin(angle * 1.7D) * 0.35D);
            BlockPos base = new BlockPos((int) Math.floor(x), y, (int) Math.floor(z));
            aegis.currentBlocks.add(new FakeFloorBlock(base, i == 1 ? Blocks.CHISELED_BOOKSHELF.defaultBlockState() : Blocks.BOOKSHELF.defaultBlockState()));
            aegis.currentBlocks.add(new FakeFloorBlock(base.above(), i == 2 ? Blocks.LECTERN.defaultBlockState() : Blocks.BOOKSHELF.defaultBlockState()));
            level.sendParticles(ParticleTypes.ENCHANT, x, y + 0.7D, z, 10, 0.24D, 0.35D, 0.24D, 0.05D);
            level.sendParticles(ParticleTypes.WITCH, x, y + 0.9D, z, 3, 0.15D, 0.2D, 0.15D, 0.03D);
            if (player.tickCount >= aegis.nextBlastTick) {
                AABB trigger = new AABB(x - 2.2D, player.getY() - 1.0D, z - 2.2D, x + 2.2D, player.getY() + 3.5D, z + 2.2D);
                List<LivingEntity> enemies = level.getEntitiesOfClass(LivingEntity.class, trigger, entity -> entity.isAlive() && isPveEnemy(entity));
                if (!enemies.isEmpty()) {
                    grimoireBlast(player, new Vec3(x, player.getY() + 1.0D, z), enemies);
                    aegis.nextBlastTick = player.tickCount + 18;
                }
            }
        }
        sendManagedFakeBlocks(level, player.position(), aegis.currentBlocks, false);
        if (player.tickCount % 30 == 0) {
            level.playSound(null, player.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 0.85F, 1.4F + player.getRandom().nextFloat() * 0.35F);
        }
    }

    private static void grimoireBlast(ServerPlayer player, Vec3 pos, List<LivingEntity> enemies) {
        ServerLevel level = player.serverLevel();
        level.sendParticles(ParticleTypes.EXPLOSION, pos.x, pos.y, pos.z, 2, 0.2D, 0.2D, 0.2D, 0.0D);
        level.sendParticles(ParticleTypes.ENCHANT, pos.x, pos.y, pos.z, 70, 0.9D, 0.55D, 0.9D, 0.14D);
        level.playSound(null, new BlockPos((int) pos.x, (int) pos.y, (int) pos.z), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.15F, 1.45F);
        for (LivingEntity entity : enemies) {
            entity.hurt(player.damageSources().magic(), Math.max(6.0F, (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.35F));
            Vec3 away = entity.position().subtract(pos);
            if (away.lengthSqr() < 0.001D) {
                away = player.getLookAngle();
            }
            away = away.normalize();
            entity.push(away.x * 3.8D, 1.1D, away.z * 3.8D);
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 45, 2, true, false));
            entity.hurtMarked = true;
        }
    }

    private static void startGrandArchivum(ServerPlayer player, LivingEntity target) {
        ServerLevel level = player.serverLevel();
        ActiveGrandArchivum old = ACTIVE_GRAND_ARCHIVUMS.remove(player.getUUID());
        if (old != null) {
            restoreManagedFakeBlocks(level, old.decorations);
        }
        Vec3 center = player.position();
        ActiveGrandArchivum archivum = new ActiveGrandArchivum(center.x, center.y, center.z, player.tickCount + 600, buildGrandArchivumDecorations(player, center));
        ACTIVE_GRAND_ARCHIVUMS.put(player.getUUID(), archivum);
        fakeFloorCircle(player, center, 30.0D, 600, List.of(
                Blocks.STONE_BRICKS.defaultBlockState(),
                Blocks.CRACKED_STONE_BRICKS.defaultBlockState(),
                Blocks.MOSSY_STONE_BRICKS.defaultBlockState(),
                Blocks.OAK_PLANKS.defaultBlockState(),
                Blocks.BOOKSHELF.defaultBlockState(),
                Blocks.CHISELED_BOOKSHELF.defaultBlockState()), 0.43D);
        fakeFloorRing(player, center, 29.0D, 1.4D, 600, List.of(Blocks.BOOKSHELF.defaultBlockState(), Blocks.CHISELED_BOOKSHELF.defaultBlockState(), Blocks.OAK_PLANKS.defaultBlockState(), Blocks.GLOWSTONE.defaultBlockState()), 0.78D);
        sendManagedFakeBlocks(level, center, archivum.decorations, false);
        level.playSound(null, player.blockPosition(), SoundEvents.EVOKER_PREPARE_SUMMON, SoundSource.PLAYERS, 1.35F, 0.65F);
        level.playSound(null, player.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1.4F, 0.8F);
        if (target != null) {
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 2, true, false));
        }
    }

    private static List<FakeFloorBlock> buildGrandArchivumDecorations(ServerPlayer player, Vec3 center) {
        ArrayList<FakeFloorBlock> blocks = new ArrayList<>();
        ServerLevel level = player.serverLevel();
        for (int i = 0; i < 95 && blocks.size() < 620; i++) {
            double angle = player.getRandom().nextDouble() * Math.PI * 2.0D;
            double radius = 4.0D + player.getRandom().nextDouble() * 25.0D;
            int x = (int) Math.floor(center.x + Math.cos(angle) * radius);
            int z = (int) Math.floor(center.z + Math.sin(angle) * radius);
            BlockPos floor = findIceFieldFloor(level, x, (int) Math.floor(center.y), z);
            if (floor == null) {
                continue;
            }
            int style = player.getRandom().nextInt(5);
            if (style <= 1) {
                int height = 2 + player.getRandom().nextInt(3);
                for (int y = 1; y <= height; y++) {
                    blocks.add(new FakeFloorBlock(floor.above(y), player.getRandom().nextBoolean() ? Blocks.BOOKSHELF.defaultBlockState() : Blocks.CHISELED_BOOKSHELF.defaultBlockState()));
                }
            } else if (style == 2) {
                blocks.add(new FakeFloorBlock(floor.above(), Blocks.LECTERN.defaultBlockState()));
                if (player.getRandom().nextBoolean()) {
                    blocks.add(new FakeFloorBlock(floor.above(2), Blocks.CANDLE.defaultBlockState()));
                }
            } else if (style == 3) {
                int height = 2 + player.getRandom().nextInt(4);
                for (int y = 1; y <= height; y++) {
                    blocks.add(new FakeFloorBlock(floor.above(y), y == height ? Blocks.GLOWSTONE.defaultBlockState() : Blocks.CRACKED_STONE_BRICKS.defaultBlockState()));
                }
            } else {
                blocks.add(new FakeFloorBlock(floor.above(), Blocks.ENCHANTING_TABLE.defaultBlockState()));
                blocks.add(new FakeFloorBlock(floor.above(2), Blocks.AMETHYST_BLOCK.defaultBlockState()));
            }
        }
        return blocks;
    }

    private static void tickGrandArchivum(ServerPlayer player) {
        ActiveGrandArchivum archivum = ACTIVE_GRAND_ARCHIVUMS.get(player.getUUID());
        if (archivum == null) {
            return;
        }
        ServerLevel level = player.serverLevel();
        if (!has(player, "mage_grand_archivum_passive") || !player.isAlive() || player.tickCount >= archivum.endTick) {
            restoreManagedFakeBlocks(level, archivum.decorations);
            ACTIVE_GRAND_ARCHIVUMS.remove(player.getUUID());
            selfTrigger(player, "Grand Archivum Closes", ParticleTypes.ENCHANT, 30, SoundEvents.BOOK_PAGE_TURN, 0);
            return;
        }
        Vec3 center = new Vec3(archivum.x, archivum.y, archivum.z);
        if (player.tickCount >= archivum.nextRefreshTick) {
            archivum.nextRefreshTick = player.tickCount + 60;
            sendManagedFakeBlocks(level, center, archivum.decorations, false);
        }
        if (player.tickCount % 10 == 0) {
            sendRing(level, archivum.x, archivum.y + 0.14D, archivum.z, 30.0D, ParticleTypes.ENCHANT, 120);
            level.sendParticles(ParticleTypes.WITCH, player.getX(), player.getY() + 1.1D, player.getZ(), grandArchivumEmpowered(player) ? 28 : 10, 0.65D, 0.65D, 0.65D, 0.04D);
        }
        if (player.tickCount >= archivum.nextSoundTick) {
            archivum.nextSoundTick = player.tickCount + 80;
            level.playSound(null, new BlockPos((int) archivum.x, (int) archivum.y, (int) archivum.z), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1.0F, 0.65F + player.getRandom().nextFloat() * 0.25F);
        }
    }

    private static boolean grandArchivumEmpowered(ServerPlayer player) {
        ActiveGrandArchivum archivum = ACTIVE_GRAND_ARCHIVUMS.get(player.getUUID());
        return archivum != null && player.tickCount < archivum.endTick && player.distanceToSqr(archivum.x, player.getY(), archivum.z) <= 30.0D * 30.0D;
    }

    private static void tickFrostMonarch(ServerPlayer player) {
        ActiveFrostMonarch frost = ACTIVE_FROST_MONARCHS.get(player.getUUID());
        if (frost == null && has(player, "warrior_frost_monarch_passive") && player.getHealth() <= player.getMaxHealth() * 0.35F && cooldown(player, "CST_cd_frost_monarch", 1200)) {
            startFrostMonarch(player);
            frost = ACTIVE_FROST_MONARCHS.get(player.getUUID());
        }
        if (frost == null) {
            return;
        }
        ServerLevel level = player.serverLevel();
        if (!has(player, "warrior_frost_monarch_passive") || player.tickCount >= frost.endTick || !player.isAlive()) {
            ACTIVE_FROST_MONARCHS.remove(player.getUUID());
            selfTrigger(player, "Frost Monarch Fades", ParticleTypes.SNOWFLAKE, 22, SoundEvents.GLASS_BREAK, 0);
            return;
        }
        double missingRatio = 1.0D - player.getHealth() / Math.max(1.0F, player.getMaxHealth());
        if (player.tickCount % 4 == 0) {
            sendRing(level, player.getX(), player.getY() + 0.18D, player.getZ(), 2.2D + missingRatio * 1.8D, ParticleRegistry.SNOWFLAKE_PARTICLE.get(), 58);
            level.sendParticles(ParticleRegistry.SNOW_DUST.get(), player.getX(), player.getY() + 1.1D, player.getZ(), 36, 0.9D + missingRatio, 0.75D, 0.9D + missingRatio, 0.045D);
        }
        if (player.tickCount % 12 == 0) {
            fakeFloorCircle(player, player.position(), 2.4D, 80, List.of(Blocks.SNOW_BLOCK.defaultBlockState(), Blocks.PACKED_ICE.defaultBlockState(), Blocks.ICE.defaultBlockState()), 0.36D);
            AABB aura = player.getBoundingBox().inflate(2.8D + missingRatio * 1.5D);
            for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, aura, entity -> entity != player && entity.isAlive() && isPveEnemy(entity))) {
                reactionElement(player, entity, "cryo", 1.8F + (float) (missingRatio * 2.2D), 140, 0.85F, "Frost Monarch Aura");
                entity.hurt(player.damageSources().magic(), 1.8F + (float) (missingRatio * 2.2D));
                entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 3, true, false));
                if (player.getRandom().nextDouble() < 0.25D) {
                    entity.addEffect(new MobEffectInstance(MobEffectRegistry.CHILLED.get(), 30, 0, true, false));
                }
                level.sendParticles(ParticleRegistry.SNOWFLAKE_PARTICLE.get(), entity.getX(), entity.getY() + entity.getBbHeight() * 0.55D, entity.getZ(), 18, 0.28D, 0.38D, 0.28D, 0.06D);
            }
        }
    }

    private static void startFrostMonarch(ServerPlayer player) {
        ACTIVE_FROST_MONARCHS.put(player.getUUID(), new ActiveFrostMonarch(
                player.tickCount + CombatTreeRules.activeTicks("warrior_frost_monarch_passive")));
        player.getPersistentData().putInt("CSTFrostMonarchHits", 0);
        player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 300, 1, true, false));
        player.serverLevel().playSound(null, player.blockPosition(), SoundRegistry.ICE_CAST.get(), SoundSource.PLAYERS, 1.25F, 0.65F);
        selfTrigger(player, "Frost Monarch", ParticleRegistry.SNOWFLAKE_PARTICLE.get(), 72, SoundRegistry.FROSTBITE_FREEZE.get(), 0);
    }

    private static void frostShardCone(ServerPlayer player, LivingEntity target) {
        ServerLevel level = player.serverLevel();
        Vec3 look = new Vec3(player.getLookAngle().x, 0.0D, player.getLookAngle().z);
        if (look.lengthSqr() < 0.001D) {
            look = target.position().subtract(player.position());
        }
        look = new Vec3(look.x, 0.0D, look.z).normalize();
        Vec3 right = new Vec3(-look.z, 0.0D, look.x).normalize();
        Vec3 start = player.position().add(0.0D, 1.0D, 0.0D);
        HashSet<UUID> hit = new HashSet<>();
        for (int step = 1; step <= 8; step++) {
            double forward = step * 0.85D;
            double width = 0.35D + step * 0.22D;
            for (int side = -1; side <= 1; side++) {
                Vec3 point = start.add(look.scale(forward)).add(right.scale(side * width));
                level.sendParticles(ParticleRegistry.SNOWFLAKE_PARTICLE.get(), point.x, point.y, point.z, 8, 0.14D, 0.12D, 0.14D, 0.035D);
                level.sendParticles(ParticleTypes.ITEM_SNOWBALL, point.x, point.y, point.z, 3, 0.08D, 0.08D, 0.08D, 0.02D);
                AABB area = new AABB(point.x - 0.8D, point.y - 1.1D, point.z - 0.8D, point.x + 0.8D, point.y + 1.2D, point.z + 0.8D);
                for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity != player && entity.isAlive() && isPveEnemy(entity) && hit.add(entity.getUUID()))) {
                    reactionElement(player, entity, "cryo", Math.max(1.5F, (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.22F), 140, 0.85F, "Frost Shard");
                    entity.hurt(player.damageSources().magic(), Math.max(1.5F, (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.22F));
                    entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 45, 2, true, false));
                }
            }
        }
        level.playSound(null, target.blockPosition(), SoundRegistry.ICE_IMPACT.get(), SoundSource.PLAYERS, 0.75F, 1.35F);
    }

    private static void frostPrison(ServerPlayer player, LivingEntity target) {
        ServerLevel level = player.serverLevel();
        reactionElement(player, target, "cryo", Math.max(4.0F, (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.65F), 180, 1.1F, "Frost Prison");
        target.addEffect(new MobEffectInstance(MobEffectRegistry.CHILLED.get(), 40, 0, true, false));
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 255, true, false));
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 100, 2, true, false));
        fakeFloorCircle(player, target.position(), 3.2D, 160, List.of(Blocks.PACKED_ICE.defaultBlockState(), Blocks.BLUE_ICE.defaultBlockState(), Blocks.SNOW_BLOCK.defaultBlockState()), 0.62D);
        for (int i = 0; i < 48; i++) {
            double angle = Math.PI * 2.0D * i / 48.0D;
            double radius = 1.25D;
            level.sendParticles(ParticleRegistry.SNOWFLAKE_PARTICLE.get(), target.getX() + Math.cos(angle) * radius, target.getY() + 1.0D, target.getZ() + Math.sin(angle) * radius, 2, 0.04D, 0.4D, 0.04D, 0.03D);
        }
        AABB burst = target.getBoundingBox().inflate(3.5D);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, burst, entity -> entity != player && entity.isAlive() && isPveEnemy(entity))) {
            reactionElement(player, entity, "cryo", Math.max(4.0F, (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.65F), 160, 1.0F, "Frost Prison Burst");
            entity.hurt(player.damageSources().magic(), Math.max(4.0F, (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.65F));
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 70, 3, true, false));
            level.sendParticles(ParticleRegistry.SNOW_DUST.get(), entity.getX(), entity.getY() + entity.getBbHeight() * 0.45D, entity.getZ(), 20, 0.35D, 0.45D, 0.35D, 0.08D);
        }
        trigger(player, target, "Frost Prison", ParticleRegistry.SNOWFLAKE_PARTICLE.get(), 66, SoundRegistry.FROSTBITE_FREEZE.get(), 0);
    }

    private static void tickFakeFloors(ServerPlayer player) {
        List<ActiveFakeFloor> floors = ACTIVE_FAKE_FLOORS.get(player.getUUID());
        if (floors == null || floors.isEmpty()) {
            return;
        }
        ServerLevel level = player.serverLevel();
        Iterator<ActiveFakeFloor> iterator = floors.iterator();
        while (iterator.hasNext()) {
            ActiveFakeFloor floor = iterator.next();
            if (player.tickCount >= floor.endTick) {
                restoreFakeFloorBlocks(level, floor, floor.blocks.size());
                iterator.remove();
                continue;
            }
            if (player.tickCount >= floor.fadeStartTick && player.tickCount >= floor.nextFadeTick) {
                floor.nextFadeTick = player.tickCount + 4;
                int remainingFadeTicks = Math.max(1, floor.endTick - player.tickCount);
                int batches = Math.max(1, remainingFadeTicks / 4);
                int count = Math.max(1, (int) Math.ceil(floor.blocks.size() / (double) batches));
                restoreFakeFloorBlocks(level, floor, count);
            } else if (player.tickCount >= floor.nextRefreshTick) {
                floor.nextRefreshTick = player.tickCount + 60;
                sendFakeFloorBlocks(level, floor, false);
            }
        }
        if (floors.isEmpty()) {
            ACTIVE_FAKE_FLOORS.remove(player.getUUID());
        }
    }

    private static void fakeFloorCircle(ServerPlayer player, Vec3 center, double radius, int durationTicks, List<BlockState> palette, double chance) {
        ArrayList<BlockPos> blocks = new ArrayList<>();
        int r = (int) Math.ceil(radius);
        double radiusSq = radius * radius;
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                double distSq = dx * dx + dz * dz;
                if (distSq > radiusSq || player.getRandom().nextDouble() > chance) {
                    continue;
                }
                BlockPos floor = findIceFieldFloor(player.serverLevel(), (int) Math.floor(center.x) + dx, (int) Math.floor(center.y), (int) Math.floor(center.z) + dz);
                if (floor != null) {
                    blocks.add(floor);
                }
            }
        }
        startFakeFloor(player, center, blocks, palette, durationTicks);
    }

    private static void fakeFloorRing(ServerPlayer player, Vec3 center, double radius, double thickness, int durationTicks, List<BlockState> palette, double chance) {
        ArrayList<BlockPos> blocks = new ArrayList<>();
        int r = (int) Math.ceil(radius + thickness);
        double inner = Math.max(0.0D, radius - thickness);
        double innerSq = inner * inner;
        double outerSq = (radius + thickness) * (radius + thickness);
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                double distSq = dx * dx + dz * dz;
                if (distSq < innerSq || distSq > outerSq || player.getRandom().nextDouble() > chance) {
                    continue;
                }
                BlockPos floor = findIceFieldFloor(player.serverLevel(), (int) Math.floor(center.x) + dx, (int) Math.floor(center.y), (int) Math.floor(center.z) + dz);
                if (floor != null) {
                    blocks.add(floor);
                }
            }
        }
        startFakeFloor(player, center, blocks, palette, durationTicks);
    }

    private static void fakeWaterCircle(ServerPlayer player, Vec3 center, double radius, int durationTicks, double chance) {
        ServerLevel level = player.serverLevel();
        HashSet<BlockPos> seen = new HashSet<>();
        ArrayList<BlockPos> blocks = new ArrayList<>();
        int r = (int) Math.ceil(radius);
        double radiusSq = radius * radius;
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                double distSq = dx * dx + dz * dz;
                if (distSq > radiusSq || player.getRandom().nextDouble() > chance) {
                    continue;
                }
                BlockPos floor = findIceFieldFloor(level, (int) Math.floor(center.x) + dx, (int) Math.floor(center.y), (int) Math.floor(center.z) + dz);
                if (floor == null) {
                    continue;
                }
                BlockPos water = floor.above();
                if (!seen.add(water)) {
                    continue;
                }
                BlockState real = level.getBlockState(water);
                if (!real.getCollisionShape(level, water).isEmpty()) {
                    continue;
                }
                blocks.add(water);
            }
        }
        startFakeFloor(player, center, blocks, List.of(Blocks.WATER.defaultBlockState()), durationTicks);
    }

    private static void fakeFloorPath(ServerPlayer player, Vec3 start, Vec3 direction, double length, double width, int durationTicks, List<BlockState> palette, double chance) {
        Vec3 dir = new Vec3(direction.x, 0.0D, direction.z);
        if (dir.lengthSqr() < 0.001D) {
            dir = Vec3.directionFromRotation(0.0F, player.getYRot());
        }
        dir = dir.normalize();
        Vec3 right = new Vec3(-dir.z, 0.0D, dir.x).normalize();
        HashSet<BlockPos> seen = new HashSet<>();
        ArrayList<BlockPos> blocks = new ArrayList<>();
        for (double f = 0.0D; f <= length; f += 0.85D) {
            double localWidth = width * (0.65D + player.getRandom().nextDouble() * 0.6D);
            for (double s = -localWidth; s <= localWidth; s += 0.75D) {
                if (player.getRandom().nextDouble() > chance) {
                    continue;
                }
                Vec3 p = start.add(dir.scale(f)).add(right.scale(s + (player.getRandom().nextDouble() - 0.5D) * 0.7D));
                BlockPos floor = findIceFieldFloor(player.serverLevel(), (int) Math.floor(p.x), (int) Math.floor(start.y), (int) Math.floor(p.z));
                if (floor != null && seen.add(floor)) {
                    blocks.add(floor);
                }
            }
        }
        startFakeFloor(player, start.add(dir.scale(length * 0.5D)), blocks, palette, durationTicks);
    }

    private static void fakeFloorStar(ServerPlayer player, Vec3 center, double radius, double width, int durationTicks, List<BlockState> palette) {
        int[] order = new int[] {0, 2, 4, 1, 3, 0};
        for (int i = 0; i < order.length - 1; i++) {
            Vec3 a = starPoint(center, radius, order[i]);
            Vec3 b = starPoint(center, radius, order[i + 1]);
            Vec3 dir = b.subtract(a);
            fakeFloorPath(player, a, dir, dir.horizontalDistance(), width, durationTicks, palette, 0.78D);
        }
    }

    private static void startFakeFloor(ServerPlayer player, Vec3 center, List<BlockPos> positions, List<BlockState> palette, int durationTicks) {
        if (positions.isEmpty() || palette.isEmpty()) {
            return;
        }
        int limit = 900;
        ArrayList<FakeFloorBlock> blocks = new ArrayList<>();
        for (BlockPos pos : positions) {
            if (blocks.size() >= limit) {
                break;
            }
            BlockState state = palette.get(player.getRandom().nextInt(palette.size()));
            blocks.add(new FakeFloorBlock(pos, state));
        }
        ActiveFakeFloor floor = new ActiveFakeFloor(center.x, center.y, center.z, player.tickCount + Math.max(20, durationTicks - 60), player.tickCount + durationTicks, blocks);
        ACTIVE_FAKE_FLOORS.computeIfAbsent(player.getUUID(), id -> new ArrayList<>()).add(floor);
        sendFakeFloorBlocks(player.serverLevel(), floor, false);
    }

    private static void sendFakeFloorBlocks(ServerLevel level, ActiveFakeFloor floor, boolean restore) {
        double viewRadius = 128.0D;
        double viewRadiusSq = viewRadius * viewRadius;
        for (ServerPlayer viewer : level.players()) {
            if (viewer.distanceToSqr(floor.x, floor.y, floor.z) > viewRadiusSq) {
                continue;
            }
            for (FakeFloorBlock block : floor.blocks) {
                BlockState state = restore ? level.getBlockState(block.pos) : block.state;
                viewer.connection.send(new ClientboundBlockUpdatePacket(block.pos, state));
            }
        }
    }

    private static void restoreFakeFloorBlocks(ServerLevel level, ActiveFakeFloor floor, int count) {
        int actual = Math.min(count, floor.blocks.size());
        if (actual <= 0) {
            return;
        }
        double viewRadiusSq = 128.0D * 128.0D;
        for (ServerPlayer viewer : level.players()) {
            if (viewer.distanceToSqr(floor.x, floor.y, floor.z) > viewRadiusSq) {
                continue;
            }
            for (int i = 0; i < actual; i++) {
                FakeFloorBlock block = floor.blocks.get(i);
                viewer.connection.send(new ClientboundBlockUpdatePacket(block.pos, level.getBlockState(block.pos)));
            }
        }
        floor.blocks.subList(0, actual).clear();
    }

    private static void sendManagedFakeBlocks(ServerLevel level, Vec3 center, List<FakeFloorBlock> blocks, boolean restore) {
        if (blocks == null || blocks.isEmpty()) {
            return;
        }
        double viewRadiusSq = 160.0D * 160.0D;
        for (ServerPlayer viewer : level.players()) {
            if (viewer.distanceToSqr(center.x, center.y, center.z) > viewRadiusSq) {
                continue;
            }
            for (FakeFloorBlock block : blocks) {
                BlockState state = restore ? level.getBlockState(block.pos) : block.state;
                viewer.connection.send(new ClientboundBlockUpdatePacket(block.pos, state));
            }
        }
    }

    private static void restoreManagedFakeBlocks(ServerLevel level, List<FakeFloorBlock> blocks) {
        if (blocks == null || blocks.isEmpty()) {
            return;
        }
        double sx = 0.0D;
        double sy = 0.0D;
        double sz = 0.0D;
        for (FakeFloorBlock block : blocks) {
            sx += block.pos.getX() + 0.5D;
            sy += block.pos.getY() + 0.5D;
            sz += block.pos.getZ() + 0.5D;
        }
        sendManagedFakeBlocks(level, new Vec3(sx / blocks.size(), sy / blocks.size(), sz / blocks.size()), blocks, true);
        blocks.clear();
    }

    private static void freezeIceFieldTargets(ServerPlayer player, ActiveIceField field, boolean opening) {
        ServerLevel level = player.serverLevel();
        AABB area = new AABB(field.x - ICE_FIELD_RADIUS, field.y - 4.0D, field.z - ICE_FIELD_RADIUS, field.x + ICE_FIELD_RADIUS, field.y + 8.0D, field.z + ICE_FIELD_RADIUS);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity.isAlive() && entity != player && isPveEnemy(entity))) {
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 45, 4, true, false));
            entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 45, 1, true, false));
            entity.addEffect(new MobEffectInstance(MobEffects.GLOWING, 45, 0, true, false));
            if (field.frozen.add(entity.getUUID())) {
                entity.addEffect(new MobEffectInstance(MobEffectRegistry.CHILLED.get(), 30, 0, true, false));
                level.playSound(null, entity.blockPosition(), SoundRegistry.FROSTBITE_FREEZE.get(), SoundSource.PLAYERS, opening ? 1.15F : 0.85F, 0.7F);
            }
            iceSpikeVisual(player, entity);
            reactionElement(player, entity, "cryo", opening ? 3.0F : 1.25F, 150, opening ? 1.0F : 0.65F, "Ice Field Spike");
            entity.hurt(player.damageSources().magic(), opening ? 3.0F : 1.25F);
        }
    }

    private static void iceSpikeVisual(ServerPlayer player, LivingEntity target) {
        ServerLevel level = player.serverLevel();
        double x = target.getX();
        double y = target.getY();
        double z = target.getZ();
        for (int i = 0; i < 14; i++) {
            double height = i * 0.28D;
            level.sendParticles(ParticleRegistry.SNOWFLAKE_PARTICLE.get(), x, y + height, z, 10, 0.16D + i * 0.022D, 0.05D, 0.16D + i * 0.022D, 0.025D);
            level.sendParticles(ParticleTypes.ITEM_SNOWBALL, x, y + height, z, 4, 0.1D, 0.025D, 0.1D, 0.0D);
        }
        sendRing(level, x, y + 0.25D, z, 1.2D, ParticleRegistry.SNOW_DUST.get(), 34);
        level.playSound(null, target.blockPosition(), SoundRegistry.ICE_IMPACT.get(), SoundSource.PLAYERS, 0.75F, 0.8F + player.getRandom().nextFloat() * 0.25F);
    }

    private static void iceHitBurst(ServerPlayer player, LivingEntity target) {
        ActiveIceField field = ACTIVE_ICE_FIELDS.get(player.getUUID());
        if (field == null || target.distanceToSqr(field.x, target.getY(), field.z) > ICE_FIELD_RADIUS * ICE_FIELD_RADIUS) {
            return;
        }
        ServerLevel level = player.serverLevel();
        Vec3 center = target.position().add(0.0D, target.getBbHeight() * 0.52D, 0.0D);
        level.sendParticles(ParticleRegistry.SNOWFLAKE_PARTICLE.get(), center.x, center.y, center.z, 95, 1.0D, 0.9D, 1.0D, 0.13D);
        level.sendParticles(ParticleRegistry.SNOW_DUST.get(), center.x, center.y, center.z, 60, 0.75D, 0.7D, 0.75D, 0.08D);
        level.sendParticles(ParticleTypes.ITEM_SNOWBALL, center.x, center.y, center.z, 28, 0.55D, 0.55D, 0.55D, 0.12D);
        level.sendParticles(ParticleTypes.FLASH, center.x, center.y, center.z, 1, 0.02D, 0.02D, 0.02D, 0.0D);
        sendRing(level, target.getX(), target.getY() + 0.18D, target.getZ(), 2.7D, ParticleRegistry.SNOWFLAKE_PARTICLE.get(), 58);
        iceSpikeVisual(player, target);
        level.playSound(null, target.blockPosition(), SoundRegistry.ICE_IMPACT.get(), SoundSource.PLAYERS, 1.15F, 1.15F);
        float damage = Math.max(1.5F, (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.45F);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(2.8D), entity -> entity.isAlive() && entity != player && isPveEnemy(entity))) {
            reactionElement(player, entity, "cryo", damage, 150, 0.9F, "Ice Hit Burst");
            entity.hurt(player.damageSources().magic(), damage);
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 35, 2, true, false));
        }
    }

    private static void iceFieldSpikeStorm(ServerPlayer player, ActiveIceField field, int spikes, boolean opening) {
        ServerLevel level = player.serverLevel();
        for (int i = 0; i < spikes; i++) {
            double angle = player.getRandom().nextDouble() * Math.PI * 2.0D;
            double distance = Math.sqrt(player.getRandom().nextDouble()) * ICE_FIELD_RADIUS;
            double x = field.x + Math.cos(angle) * distance;
            double z = field.z + Math.sin(angle) * distance;
            double y = field.y + 0.08D + player.getRandom().nextDouble() * 0.35D;
            int heightSteps = opening ? 12 + player.getRandom().nextInt(7) : 7 + player.getRandom().nextInt(6);
            for (int h = 0; h < heightSteps; h++) {
                double height = h * 0.22D;
                double spread = Math.max(0.04D, 0.36D - h * 0.018D);
                level.sendParticles(ParticleRegistry.SNOWFLAKE_PARTICLE.get(), x, y + height, z, 5, spread, 0.025D, spread, 0.018D);
                level.sendParticles(ParticleTypes.ITEM_SNOWBALL, x, y + height, z, 2, spread * 0.55D, 0.015D, spread * 0.55D, 0.0D);
            }
            if (opening || i % 3 == 0) {
                level.sendParticles(ParticleRegistry.SNOW_DUST.get(), x, y + 0.2D, z, 16, 0.55D, 0.08D, 0.55D, 0.035D);
            }
        }
    }

    private static void thunderBite(ServerPlayer player, LivingEntity target) {
        ServerLevel level = player.serverLevel();
        Vec3 look = new Vec3(player.getLookAngle().x, 0.0D, player.getLookAngle().z);
        if (look.lengthSqr() < 0.001D) {
            look = Vec3.directionFromRotation(0.0F, player.getYRot());
        }
        look = look.normalize();
        Vec3 right = new Vec3(-look.z, 0.0D, look.x).normalize();
        Vec3 start = player.position().add(0.0D, 1.0D, 0.0D);
        fakeFloorPath(player, player.position(), look, 12.0D, 1.9D, 160, List.of(Blocks.YELLOW_CONCRETE.defaultBlockState(), Blocks.GLOWSTONE.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState(), Blocks.CRACKED_STONE_BRICKS.defaultBlockState()), 0.64D);
        Set<UUID> hit = new HashSet<>();
        for (int i = 0; i <= 18; i++) {
            double forward = i * (12.0D / 18.0D);
            Vec3 center = start.add(look.scale(forward));
            double width = 1.1D + Math.sin(i * 0.55D) * 0.35D;
            Vec3 left = center.add(right.scale(-width));
            Vec3 rightPoint = center.add(right.scale(width));
            slashLine(level, left, rightPoint, ParticleTypes.ELECTRIC_SPARK);
            level.sendParticles(ParticleTypes.END_ROD, center.x, center.y, center.z, 7, 0.28D, 0.18D, 0.28D, 0.05D);
            AABB area = new AABB(center.x - 1.8D, center.y - 1.5D, center.z - 1.8D, center.x + 1.8D, center.y + 1.8D, center.z + 1.8D);
            for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity.isAlive() && entity != player && isPveEnemy(entity) && !hit.contains(entity.getUUID()))) {
                hit.add(entity.getUUID());
                entity.hurt(player.damageSources().magic(), Math.max(4.0F, (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE) * 3.0F));
                entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 45, 2, true, false));
                callLightning(player, entity);
            }
        }
        callLightning(player, target);
        level.playSound(null, target.blockPosition(), SoundEvents.TRIDENT_THUNDER, SoundSource.PLAYERS, 1.35F, 1.4F);
    }

    private static void dazzlingCut(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        Vec3 look = new Vec3(player.getLookAngle().x, 0.0D, player.getLookAngle().z);
        if (look.lengthSqr() < 0.001D) {
            look = Vec3.directionFromRotation(0.0F, player.getYRot());
        }
        look = look.normalize();
        Vec3 start = player.position();
        Vec3 end = start;
        double traveled = 0.0D;
        while (traveled < 24.0D) {
            Vec3 step = look.scale(0.65D);
            if (!level.noCollision(player, player.getBoundingBox().move(step.x, 0.0D, step.z))) {
                break;
            }
            end = end.add(step);
            traveled += 0.65D;
        }
        Set<UUID> hit = new HashSet<>();
        int steps = Math.max(1, (int) Math.ceil(start.distanceTo(end) / 0.75D));
        for (int i = 0; i <= steps; i++) {
            Vec3 point = start.lerp(end, i / (double) steps).add(0.0D, 0.8D, 0.0D);
            level.sendParticles(ParticleTypes.SMOKE, point.x, point.y, point.z, 18, 0.35D, 0.25D, 0.35D, 0.06D);
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, point.x, point.y, point.z, 4, 0.22D, 0.18D, 0.22D, 0.02D);
            AABB cut = new AABB(point.x - 2.0D, point.y - 1.7D, point.z - 2.0D, point.x + 2.0D, point.y + 1.7D, point.z + 2.0D);
            for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, cut, entity -> entity.isAlive() && entity != player && isPveEnemy(entity) && !hit.contains(entity.getUUID()))) {
                hit.add(entity.getUUID());
                entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 255, true, false));
                entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 2, true, false));
                entity.hurt(player.damageSources().playerAttack(player), TreeSkillDamage.scaled((float) player.getAttributeValue(Attributes.ATTACK_DAMAGE), TreeSkillDamage.DAZZLE, 7));
                if (has(player, "rogue_thunder_bite_passive")) {
                    callLightning(player, entity);
                    entity.hurt(player.damageSources().magic(), Math.max(2.0F, (float) player.getAttributeValue(Attributes.ATTACK_DAMAGE) * 1.5F));
                    level.sendParticles(ParticleTypes.ELECTRIC_SPARK, entity.getX(), entity.getY() + entity.getBbHeight() * 0.65D, entity.getZ(), 30, 0.42D, 0.5D, 0.42D, 0.12D);
                }
                Vec3 away = entity.position().subtract(point);
                if (away.lengthSqr() < 0.001D) {
                    away = new Vec3(-look.z, 0.0D, look.x);
                }
                away = new Vec3(away.x, 0.0D, away.z).normalize();
                entity.push(away.x * 2.2D, 0.42D, away.z * 2.2D);
                entity.hurtMarked = true;
                level.sendParticles(ParticleTypes.CRIT, entity.getX(), entity.getY() + entity.getBbHeight() * 0.55D, entity.getZ(), 32, 0.45D, 0.45D, 0.45D, 0.12D);
            }
        }
        if (has(player, "rogue_thunder_bite_passive")) {
            Vec3 dash = end.subtract(start);
            fakeFloorPath(player, start, dash, Math.max(1.0D, dash.horizontalDistance()), 2.15D, 160, List.of(Blocks.BLACKSTONE.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState(), Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), Blocks.YELLOW_CONCRETE.defaultBlockState(), Blocks.GLOWSTONE.defaultBlockState()), 0.66D);
        }
        player.teleportTo(end.x, player.getY(), end.z);
        WarriorRework.trail(player,start,player.position(),com.rabpitz.classskilltree.data.CombatChoreography.Motif.DASH_TRAIL,
                com.rabpitz.classskilltree.data.CombatAbilityCatalog.Tone.CYAN,12,0);
        player.hurtMarked = true;
        slashLine(level, start.add(0.0D, 1.0D, 0.0D), end.add(0.0D, 1.0D, 0.0D), ParticleTypes.SWEEP_ATTACK);
        selfTrigger(player, "Dazzling Cut", ParticleTypes.FLASH, 56, SoundEvents.PLAYER_ATTACK_SWEEP, 0);
        level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.2F, 1.75F);
    }

    private static void startThornedRose(ServerPlayer player, float damage) {
        ServerLevel level = player.serverLevel();
        Vec3 look = new Vec3(player.getLookAngle().x, 0.0D, player.getLookAngle().z);
        if (look.lengthSqr() < 0.001D) {
            look = Vec3.directionFromRotation(0.0F, player.getYRot());
        }
        look = look.normalize();
        Vec3 right = new Vec3(-look.z, 0.0D, look.x).normalize();
        Vec3 origin = player.position();
        double halfBase = 4.5D;
        double height = Math.sqrt(81.0D - halfBase * halfBase);
        Vec3 left = origin.add(right.scale(-halfBase));
        Vec3 baseRight = origin.add(right.scale(halfBase));
        Vec3 apex = origin.add(look.scale(height));
        ACTIVE_THORNED_ROSES.put(player.getUUID(), new ActiveThornedRose(origin, left, apex, baseRight, damage, player.tickCount + 36));
        thornedRoseCherryFloor(player, origin, left, baseRight, apex);
        roseBlink(player, origin, left);
        level.sendParticles(ParticleTypes.CHERRY_LEAVES, origin.x, origin.y + 1.0D, origin.z, 36, 0.55D, 0.55D, 0.55D, 0.08D);
        level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8F, 1.75F);
    }

    private static void thornedRoseCherryFloor(ServerPlayer player, Vec3 origin, Vec3 left, Vec3 right, Vec3 apex) {
        ServerLevel level = player.serverLevel();
        HashSet<BlockPos> seen = new HashSet<>();
        ArrayList<BlockPos> blocks = new ArrayList<>();
        int minX = (int) Math.floor(Math.min(Math.min(left.x, right.x), apex.x)) - 1;
        int maxX = (int) Math.ceil(Math.max(Math.max(left.x, right.x), apex.x)) + 1;
        int minZ = (int) Math.floor(Math.min(Math.min(left.z, right.z), apex.z)) - 1;
        int maxZ = (int) Math.ceil(Math.max(Math.max(left.z, right.z), apex.z)) + 1;
        for (int x = minX; x <= maxX; x++) {
            for (int z = minZ; z <= maxZ; z++) {
                Vec3 p = new Vec3(x + 0.5D, origin.y, z + 0.5D);
                if (!insideTriangle2D(p, left, right, apex)) {
                    continue;
                }
                double fromCenter = p.subtract(origin).horizontalDistance();
                double chance = 0.52D + Math.min(0.22D, fromCenter * 0.018D);
                if (player.getRandom().nextDouble() > chance) {
                    continue;
                }
                BlockPos floor = findIceFieldFloor(level, x, (int) Math.floor(origin.y), z);
                if (floor != null && seen.add(floor)) {
                    blocks.add(floor);
                }
            }
        }
        for (Vec3 point : List.of(left, right, apex, origin)) {
            BlockPos floor = findIceFieldFloor(level, (int) Math.floor(point.x), (int) Math.floor(origin.y), (int) Math.floor(point.z));
            if (floor != null && seen.add(floor)) {
                blocks.add(floor);
            }
        }
        startFakeFloor(player, origin, blocks, List.of(
                Blocks.PINK_PETALS.defaultBlockState(),
                Blocks.CHERRY_LEAVES.defaultBlockState(),
                Blocks.CHERRY_PLANKS.defaultBlockState(),
                Blocks.PINK_WOOL.defaultBlockState(),
                Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState()
        ), 100);
        for (int i = 0; i < 70; i++) {
            double a = player.getRandom().nextDouble();
            double b = player.getRandom().nextDouble();
            if (a + b > 1.0D) {
                a = 1.0D - a;
                b = 1.0D - b;
            }
            Vec3 point = left.add(right.subtract(left).scale(a)).add(apex.subtract(left).scale(b));
            level.sendParticles(ParticleTypes.CHERRY_LEAVES, point.x, origin.y + 0.18D, point.z, 2, 0.18D, 0.05D, 0.18D, 0.025D);
        }
    }

    private static void tickThornedRose(ServerPlayer player) {
        ActiveThornedRose rose = ACTIVE_THORNED_ROSES.get(player.getUUID());
        if (rose == null) {
            return;
        }
        if (!has(player, "rogue_thorned_rose_passive") || !player.isAlive() || player.tickCount > rose.endTick) {
            ACTIVE_THORNED_ROSES.remove(player.getUUID());
            player.teleportTo(rose.origin.x, rose.origin.y, rose.origin.z);
            return;
        }
        if (player.tickCount < rose.nextSlashTick) {
            drawThornedRoseEdges(player.serverLevel(), rose);
            return;
        }
        if (rose.phase == 0) {
            thornedRoseSlash(player, rose, rose.left, rose.apex);
            rose.nextSlashTick = player.tickCount + 5;
            rose.phase++;
        } else if (rose.phase == 1) {
            thornedRoseSlash(player, rose, rose.apex, rose.right);
            rose.nextSlashTick = player.tickCount + 5;
            rose.phase++;
        } else if (rose.phase == 2) {
            thornedRoseSlash(player, rose, rose.right, rose.left);
            rose.nextSlashTick = player.tickCount + 4;
            rose.phase++;
        } else {
            ACTIVE_THORNED_ROSES.remove(player.getUUID());
            roseBlink(player, player.position(), rose.origin);
            player.teleportTo(rose.origin.x, rose.origin.y, rose.origin.z);
            player.hurtMarked = true;
            player.serverLevel().sendParticles(ParticleTypes.FLASH, rose.origin.x, rose.origin.y + 1.0D, rose.origin.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.7F);
        }
    }

    private static void thornedRoseSlash(ServerPlayer player, ActiveThornedRose rose, Vec3 from, Vec3 to) {
        ServerLevel level = player.serverLevel();
        roseBlink(player, from, to);
        drawThornedRoseEdges(level, rose);
        AABB area = new AABB(
                Math.min(Math.min(rose.left.x, rose.right.x), rose.apex.x) - 1.4D,
                rose.origin.y - 1.6D,
                Math.min(Math.min(rose.left.z, rose.right.z), rose.apex.z) - 1.4D,
                Math.max(Math.max(rose.left.x, rose.right.x), rose.apex.x) + 1.4D,
                rose.origin.y + 3.0D,
                Math.max(Math.max(rose.left.z, rose.right.z), rose.apex.z) + 1.4D
        );
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity.isAlive() && entity != player && isPveEnemy(entity))) {
            Vec3 pos = entity.position();
            if (!insideTriangle2D(pos, rose.left, rose.right, rose.apex)) {
                continue;
            }
            float finalDamage = Math.max(3.0F, rose.damage + entity.getMaxHealth() * 0.30F);
            entity.hurt(player.damageSources().playerAttack(player), finalDamage);
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 2, true, false));
            slashParticles(player, entity, ParticleTypes.SWEEP_ATTACK, 22);
            level.sendParticles(ParticleTypes.CRIT, entity.getX(), entity.getY() + entity.getBbHeight() * 0.62D, entity.getZ(), 30, 0.45D, 0.45D, 0.45D, 0.1D);
        }
        for (int i = 0; i < 42; i++) {
            double a = player.getRandom().nextDouble();
            double b = player.getRandom().nextDouble();
            if (a + b > 1.0D) {
                a = 1.0D - a;
                b = 1.0D - b;
            }
            Vec3 point = rose.left.add(rose.right.subtract(rose.left).scale(a)).add(rose.apex.subtract(rose.left).scale(b)).add(0.0D, 0.18D + player.getRandom().nextDouble() * 1.2D, 0.0D);
            level.sendParticles(player.getRandom().nextBoolean() ? ParticleTypes.SWEEP_ATTACK : ParticleTypes.CHERRY_LEAVES, point.x, point.y, point.z, 2, 0.15D, 0.14D, 0.15D, 0.02D);
        }
        level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.25F, 1.7F + rose.phase * 0.12F);
        level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.65F, 1.85F);
    }

    private static void roseBlink(ServerPlayer player, Vec3 from, Vec3 to) {
        ServerLevel level = player.serverLevel();
        Vec3 delta = to.subtract(from);
        int steps = Math.max(2, (int) Math.ceil(delta.horizontalDistance() / 0.6D));
        for (int i = 1; i <= steps; i++) {
            Vec3 point = from.lerp(to, i / (double) steps);
            Vec3 eye = point.add(0.0D, 1.0D, 0.0D);
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, eye.x, eye.y, eye.z, 3, 0.18D, 0.12D, 0.18D, 0.01D);
            level.sendParticles(ParticleTypes.CHERRY_LEAVES, eye.x, eye.y, eye.z, 2, 0.2D, 0.18D, 0.2D, 0.02D);
            if (i % 4 == 0) {
                level.playSound(null, new BlockPos((int) point.x, (int) point.y, (int) point.z), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.55F, 1.6F + player.getRandom().nextFloat() * 0.28F);
            }
        }
        slashLine(level, from.add(0.0D, 1.0D, 0.0D), to.add(0.0D, 1.0D, 0.0D), ParticleTypes.SWEEP_ATTACK);
        slashLine(level, from.add(0.0D, 1.18D, 0.0D), to.add(0.0D, 1.18D, 0.0D), ParticleTypes.CHERRY_LEAVES);
        if (canTeleportPlayerTo(player, to)) {
            player.teleportTo(to.x, player.getY(), to.z);
            WarriorRework.trail(player,from,player.position(),com.rabpitz.classskilltree.data.CombatChoreography.Motif.DASH_TRAIL,
                    com.rabpitz.classskilltree.data.CombatAbilityCatalog.Tone.PINK,10,0);
            player.hurtMarked = true;
        }
    }

    private static void drawThornedRoseEdges(ServerLevel level, ActiveThornedRose rose) {
        slashLine(level, rose.left.add(0.0D, 0.9D, 0.0D), rose.apex.add(0.0D, 0.9D, 0.0D), ParticleTypes.CHERRY_LEAVES);
        slashLine(level, rose.apex.add(0.0D, 0.9D, 0.0D), rose.right.add(0.0D, 0.9D, 0.0D), ParticleTypes.CHERRY_LEAVES);
        slashLine(level, rose.right.add(0.0D, 0.9D, 0.0D), rose.left.add(0.0D, 0.9D, 0.0D), ParticleTypes.SWEEP_ATTACK);
    }

    private static boolean canTeleportPlayerTo(ServerPlayer player, Vec3 target) {
        AABB moved = player.getBoundingBox().move(target.x - player.getX(), target.y - player.getY(), target.z - player.getZ());
        return player.serverLevel().noCollision(player, moved);
    }

    private static boolean insideTriangle2D(Vec3 p, Vec3 a, Vec3 b, Vec3 c) {
        double d1 = triangleSign2D(p, a, b);
        double d2 = triangleSign2D(p, b, c);
        double d3 = triangleSign2D(p, c, a);
        boolean hasNeg = d1 < 0.0D || d2 < 0.0D || d3 < 0.0D;
        boolean hasPos = d1 > 0.0D || d2 > 0.0D || d3 > 0.0D;
        return !(hasNeg && hasPos);
    }

    private static double triangleSign2D(Vec3 p1, Vec3 p2, Vec3 p3) {
        return (p1.x - p3.x) * (p2.z - p3.z) - (p2.x - p3.x) * (p1.z - p3.z);
    }

    private static ItemStack playerHead(ServerPlayer player) {
        ItemStack head = new ItemStack(Items.PLAYER_HEAD);
        head.getOrCreateTag().putString("SkullOwner", player.getGameProfile().getName());
        return head;
    }

    private static void specterRecall(ServerPlayer player) {
        LivingEntity king = findDefenderKing(player);
        if (king != null) {
            Vec3 offset = king.getLookAngle().normalize().scale(-2.0D);
            player.teleportTo(king.getX() + offset.x, king.getY(), king.getZ() + offset.z);
        }
        ServerLevel level = player.serverLevel();
        level.sendParticles(ParticleTypes.END_ROD, player.getX(), player.getY() + 1.0D, player.getZ(), 70, 0.55D, 1.2D, 0.55D, 0.08D);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY() + 1.0D, player.getZ(), 55, 0.65D, 0.9D, 0.65D, 0.04D);
        selfTrigger(player, king == null ? "Specter Recall" : "Specter Recall: Defender King", ParticleTypes.END_ROD, 24, SoundEvents.BEACON_ACTIVATE, 0);
    }

    private static LivingEntity findDefenderKing(ServerPlayer player) {
        AABB area = player.getBoundingBox().inflate(512.0D);
        LivingEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (LivingEntity entity : player.serverLevel().getEntitiesOfClass(LivingEntity.class, area, entity -> entity.isAlive() && isDefenderRecruit(entity) && isKingLike(entity))) {
            double dist = entity.distanceToSqr(player);
            if (dist < bestDist) {
                best = entity;
                bestDist = dist;
            }
        }
        return best;
    }

    private static void dashSlash(ServerPlayer player, LivingEntity target) {
        Vec3 origin = player.position();
        Vec3 direction = target.position().subtract(player.position());
        double distance = Math.max(0.0D, Math.min(5.5D, direction.horizontalDistance() - 1.1D));
        if (distance <= 0.05D) {
            return;
        }
        Vec3 step = new Vec3(direction.x, 0.0D, direction.z).normalize().scale(0.45D);
        ServerLevel level = player.serverLevel();
        double moved = 0.0D;
        while (moved < distance) {
            Vec3 next = player.position().add(step);
            if (!level.noCollision(player, player.getBoundingBox().move(step.x, 0.0D, step.z))) {
                break;
            }
            player.teleportTo(next.x, player.getY(), next.z);
            level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, player.getX(), player.getY() + 0.9D, player.getZ(), 8, 0.18D, 0.18D, 0.18D, 0.02D);
            moved += 0.45D;
        }
        level.playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.25f, 1.35f);
        WarriorRework.trail(player,origin,player.position(),com.rabpitz.classskilltree.data.CombatChoreography.Motif.DASH_TRAIL,
                com.rabpitz.classskilltree.data.CombatAbilityCatalog.Tone.VIOLET,10,0);
    }

    private static boolean incomingProjectile(LivingHurtEvent event) {
        Entity direct = event.getSource().getDirectEntity();
        String sig = signature(event);
        return direct instanceof AbstractArrow
                || direct instanceof ThrowableProjectile
                || sig.contains("arrow")
                || sig.contains("projectile")
                || sig.contains("trident")
                || sig.contains("bolt");
    }

    private static boolean isDark(ServerPlayer player) {
        return player.serverLevel().getMaxLocalRawBrightness(player.blockPosition()) <= 7;
    }

    private static double moonlitCritBonus(ServerPlayer player) {
        long day = player.serverLevel().getDayTime() % 24000L;
        if (day >= 13000L && day <= 23000L) {
            long ticks = day - 13000L;
            return Math.min(1.25D, 0.45D + (ticks / 600L) * 0.02D);
        }
        return 0.45D;
    }

    private static void rememberMageSpellDamage(ServerPlayer player, LivingEntity target, float amount, String school, AbstractSpell spell) {
        CompoundTag tag = player.getPersistentData();
        tag.putUUID("CSTMageLastTarget", target.getUUID());
        tag.putFloat("CSTMageLastDamage", amount);
        tag.putString("CSTMageLastSchool", school);
        if (spell != null) {
            tag.putString("CSTMageLastSpellId", spell.getSpellId());
        }
    }

    private static String mageLastKillSchool(ServerPlayer player, LivingEntity killed) {
        CompoundTag tag = player.getPersistentData();
        return tag.hasUUID("CSTMageLastTarget") && tag.getUUID("CSTMageLastTarget").equals(killed.getUUID()) ? tag.getString("CSTMageLastSchool") : "";
    }

    private static void chainFire(ServerPlayer player, LivingEntity start, float damage, int maxChains) {
        ServerLevel level = player.serverLevel();
        java.util.Set<UUID> hit = new java.util.HashSet<>();
        LivingEntity current = start;
        boolean solar = maxChains > 10 && has(player, "mage_solar_eclipse_passive") && isDay(level);
        for (int i = 0; i < maxChains && current != null; i++) {
            hit.add(current.getUUID());
            fakeFloorCircle(player, current.position(), solar ? 2.4D : 2.0D, 160, solar
                    ? List.of(Blocks.GOLD_BLOCK.defaultBlockState(), Blocks.YELLOW_CONCRETE.defaultBlockState(), Blocks.MAGMA_BLOCK.defaultBlockState(), Blocks.GLOWSTONE.defaultBlockState())
                    : List.of(Blocks.MAGMA_BLOCK.defaultBlockState(), Blocks.NETHERRACK.defaultBlockState(), Blocks.BLACKSTONE.defaultBlockState()), 0.58D);
            current.setSecondsOnFire(7);
            current.hurt(player.damageSources().magic(), damage);
            level.sendParticles(ParticleTypes.FLAME, current.getX(), current.getY() + current.getBbHeight() * 0.65D, current.getZ(), 22, 0.35D, 0.35D, 0.35D, 0.05D);
            level.playSound(null, current.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.PLAYERS, 0.9f, 1.05f);
            current = nearestChainTarget(level, current, hit, 2.0D);
        }
    }

    private static void chainLightning(ServerPlayer player, LivingEntity start, float damage, int maxChains) {
        ServerLevel level = player.serverLevel();
        java.util.Set<UUID> hit = new java.util.HashSet<>();
        LivingEntity current = start;
        for (int i = 0; i < maxChains && current != null; i++) {
            hit.add(current.getUUID());
            fakeFloorCircle(player, current.position(), 2.2D, 160, List.of(Blocks.YELLOW_CONCRETE.defaultBlockState(), Blocks.GLOWSTONE.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState(), Blocks.CRACKED_STONE_BRICKS.defaultBlockState()), 0.58D);
            callLightning(player, current);
            current.hurt(player.damageSources().magic(), damage);
            current.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, 255, true, false));
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, current.getX(), current.getY() + current.getBbHeight() * 0.65D, current.getZ(), 48, 0.45D, 0.65D, 0.45D, 0.18D);
            level.sendParticles(ParticleTypes.FLASH, current.getX(), current.getY() + current.getBbHeight() * 0.5D, current.getZ(), 2, 0.1D, 0.1D, 0.1D, 0.0D);
            level.playSound(null, current.blockPosition(), SoundEvents.TRIDENT_THUNDER, SoundSource.PLAYERS, 1.0f, 1.35f);
            current = nearestChainTarget(level, current, hit, 2.0D);
        }
    }

    private static LivingEntity nearestChainTarget(ServerLevel level, LivingEntity from, java.util.Set<UUID> hit, double radius) {
        LivingEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, from.getBoundingBox().inflate(radius), entity -> entity.isAlive() && !hit.contains(entity.getUUID()) && isPveEnemy(entity))) {
            double dist = entity.distanceToSqr(from);
            if (dist < bestDist) {
                best = entity;
                bestDist = dist;
            }
        }
        return best;
    }

    private static void holyPulse(ServerPlayer player) {
        fakeFloorCircle(player, player.position(), 5.0D, 160, List.of(Blocks.GOLD_BLOCK.defaultBlockState(), Blocks.WHITE_CONCRETE.defaultBlockState(), Blocks.SMOOTH_QUARTZ.defaultBlockState(), Blocks.GLOWSTONE.defaultBlockState()), 0.46D);
        AABB area = player.getBoundingBox().inflate(5.0D);
        for (LivingEntity entity : player.serverLevel().getEntitiesOfClass(LivingEntity.class, area, entity -> entity != player && entity.isAlive() && isUndeadLike(entity))) {
            entity.setSecondsOnFire(6);
            knockbackTarget(player, entity, 2.8D);
            entity.hurt(player.damageSources().magic(), 5.0f);
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1, true, false));
        }
        player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20, 0, true, false));
        selfTrigger(player, "Holy Pulse", ParticleTypes.END_ROD, 36, SoundEvents.BEACON_POWER_SELECT, 0);
    }

    private static void markBleed(ServerPlayer player, LivingEntity target) {
        applyStackingBleed(player, target, "Blood Pact Bleed", false);
    }

    private static void applyStackingBleed(ServerPlayer player, LivingEntity target, String label, boolean blackVenom) {
        CompoundTag tag = target.getPersistentData();
        int oldTier = tag.getInt("CSTBleedExpire") > target.tickCount ? tag.getInt("CSTBleedTier") : 0;
        int tier = Math.min(10, Math.max(0, oldTier) + 1);
        tag.putInt("CSTBleedTier", tier);
        tag.putInt("CSTBleedExpire", target.tickCount + 120);
        tag.putFloat("CSTBleedBaseDamage", 3.0F);
        tag.putBoolean("CSTBleedBlackVenom", blackVenom || tag.getBoolean("CSTBleedBlackVenom"));
        tag.putUUID("CSTBleedOwner", player.getUUID());
        tag.remove("CSTBloodPactBleed");
        tag.remove("CSTTrueAssassinBleed");
        tag.remove("CSTBlackVenom");
        String announceKey = "CSTBleedAnnounce_" + player.getUUID();
        boolean milestone = tier == 1 || (tier > oldTier && (tier == 5 || tier == 10));
        if (milestone || tag.getInt(announceKey) <= target.tickCount) {
            tag.putInt(announceKey, target.tickCount + 120);
            trigger(player, target, label + " Tier " + tier, blackVenom ? ParticleTypes.WITCH : ParticleTypes.DAMAGE_INDICATOR, blackVenom ? 34 : 26, blackVenom ? SoundEvents.SPIDER_HURT : SoundEvents.PLAYER_ATTACK_CRIT, 12);
        } else if (target.getCommandSenderWorld() instanceof ServerLevel level) {
            level.sendParticles(blackVenom ? ParticleTypes.WITCH : ParticleTypes.DAMAGE_INDICATOR, target.getX(), target.getY() + target.getBbHeight() * 0.65D, target.getZ(), blackVenom ? 18 : 14, 0.34D, 0.26D, 0.34D, 0.05D);
        }
    }

    private static void tickStackedBleed(LivingEntity entity) {
        CompoundTag tag = entity.getPersistentData();
        int expire = tag.getInt("CSTBleedExpire");
        if (expire <= 0) {
            return;
        }
        if (expire <= entity.tickCount) {
            clearStackedBleed(tag);
            return;
        }
        if (entity.tickCount % 20 != 0) {
            return;
        }
        int tier = Math.min(10, Math.max(1, tag.getInt("CSTBleedTier")));
        float baseDamage = Math.max(0.25F, tag.getFloat("CSTBleedBaseDamage"));
        float damage = baseDamage * (1.0F + (tier - 1) * 0.5F);
        entity.hurt(entity.damageSources().magic(), damage);
        if (entity.getCommandSenderWorld() instanceof ServerLevel level) {
            boolean blackVenom = tag.getBoolean("CSTBleedBlackVenom");
            double y = entity.getY() + entity.getBbHeight() + 0.16D;
            level.sendParticles(blackVenom ? ParticleTypes.WITCH : ParticleTypes.DAMAGE_INDICATOR, entity.getX(), y, entity.getZ(), 10 + tier * 2, 0.22D + tier * 0.015D, 0.16D, 0.22D + tier * 0.015D, 0.03D);
            if (tier >= 4) {
                level.sendParticles(ParticleTypes.DRIPPING_LAVA, entity.getX(), entity.getY() + entity.getBbHeight() * 0.65D, entity.getZ(), Math.min(18, tier * 2), 0.25D, 0.22D, 0.25D, 0.02D);
            }
        }
    }

    private static void clearStackedBleed(CompoundTag tag) {
        tag.remove("CSTBleedTier");
        tag.remove("CSTBleedExpire");
        tag.remove("CSTBleedBaseDamage");
        tag.remove("CSTBleedBlackVenom");
        tag.remove("CSTBleedOwner");
    }

    private static void addArcaneSurge(ServerPlayer player, int amount) {
        CompoundTag tag = player.getPersistentData();
        int stacks = Math.min(100, tag.getInt("CSTArcaneSurgeStacks") + amount);
        tag.putInt("CSTArcaneSurgeStacks", stacks);
        selfTrigger(player, "Arcane Surge Ready: Next Magic +" + stacks + "%", ParticleTypes.ENCHANT, 10, SoundEvents.AMETHYST_BLOCK_CHIME, 80);
    }

    private static void manaImplosion(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        double radius = 6.0D;
        sendRing(level, player.getX(), player.getY() + 0.15D, player.getZ(), radius, ParticleTypes.ENCHANT, 96);
        sendRing(level, player.getX(), player.getY() + 1.25D, player.getZ(), radius * 0.72D, ParticleTypes.WITCH, 72);
        AABB area = player.getBoundingBox().inflate(radius);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity != player && entity.isAlive())) {
            knockbackTarget(player, entity, 4.4D);
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 45, 1, true, false));
            entity.hurt(player.damageSources().magic(), TreeSkillDamage.IMPLOSION);
            level.sendParticles(ParticleTypes.FLASH, entity.getX(), entity.getY() + entity.getBbHeight() * 0.5D, entity.getZ(), 1, 0.1D, 0.1D, 0.1D, 0.0D);
        }
        selfTrigger(player, "Mana Implosion +25% Mana", ParticleTypes.ENCHANT, 54, SoundEvents.GENERIC_EXPLODE, 0);
    }

    private static void reduceLastSpellCooldown(ServerPlayer player, double fraction) {
        String spellId = player.getPersistentData().getString("CSTMageLastSpellId");
        if (spellId.isBlank()) {
            return;
        }
        CooldownInstance instance = MagicData.getPlayerMagicData(player).getPlayerCooldowns().getSpellCooldowns().get(spellId);
        if (instance != null) {
            instance.decrementBy((int) Math.round(instance.getCooldownRemaining() * fraction));
            MagicData.getPlayerMagicData(player).getPlayerCooldowns().syncToPlayer(player);
        }
    }

    private static void voidEcho(ServerPlayer player, LivingEntity killed) {
        if (!CombatAbilities.treeTriggered(player, "mage_void_echo_passive", 20, 240)) return;
        CompoundTag tag = player.getPersistentData();
        float damage = Math.max(1.0f, tag.getFloat("CSTMageLastDamage") * 1.25f);
        boolean nightWitchLink = has(player, "mage_night_witch_passive") && isNight(player.serverLevel());
        AABB area = killed.getBoundingBox().inflate(3.0D);
        for (LivingEntity entity : killed.getCommandSenderWorld().getEntitiesOfClass(LivingEntity.class, area, entity -> entity != player && entity != killed && entity.isAlive())) {
            entity.hurt(player.damageSources().magic(), nightWitchLink ? damage * 1.35F : damage);
            if (entity.getCommandSenderWorld() instanceof ServerLevel level) {
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, entity.getX(), entity.getY() + entity.getBbHeight() * 0.65D, entity.getZ(), nightWitchLink ? 32 : 18, 0.32D, 0.35D, 0.32D, 0.04D);
                if (nightWitchLink) {
                    var chainTargets = new ArrayList<LivingEntity>(4);
                    level.getEntities(net.minecraft.world.level.entity.EntityTypeTest.forClass(LivingEntity.class),
                            entity.getBoundingBox().inflate(2.5D), chained -> chained != killed && chained != entity
                                    && chained.isAlive() && isPveEnemy(chained), chainTargets, 4);
                    for (LivingEntity chained : chainTargets) {
                        chained.hurt(player.damageSources().magic(), damage * 0.55F);
                        slashLine(level, entity.position().add(0.0D, entity.getBbHeight() * 0.55D, 0.0D), chained.position().add(0.0D, chained.getBbHeight() * 0.55D, 0.0D), ParticleTypes.REVERSE_PORTAL);
                    }
                }
            }
        }
        trigger(player, killed, nightWitchLink ? "Night Witch Void Echo " + Math.round(damage) : "Void Echo " + Math.round(damage), ParticleTypes.REVERSE_PORTAL, nightWitchLink ? 58 : 34, SoundEvents.ENDERMAN_TELEPORT, 0);
    }

    private static void recordTimeSnapshot(LivingEntity entity) {
        if (entity.tickCount % 5 != 0 || !isTimeReversalEntity(entity)) {
            return;
        }
        ArrayDeque<TimePoint> points = TIME_HISTORY.computeIfAbsent(entity.getUUID(), id -> new ArrayDeque<>());
        List<MobEffectInstance> effects = new ArrayList<>();
        for (MobEffectInstance effect : entity.getActiveEffects()) {
            effects.add(new MobEffectInstance(effect));
        }
        points.addLast(new TimePoint(entity.tickCount, entity.getX(), entity.getY(), entity.getZ(), entity.getHealth(), entity.getAbsorptionAmount(), entity.getYRot(), entity.getXRot(), effects));
        while (points.size() > 135) {
            points.removeFirst();
        }
    }

    private static void tickActiveRewind(LivingEntity entity) {
        RewindTarget target = ACTIVE_REWINDS.get(entity.getUUID());
        if (target == null) {
            return;
        }
        int remaining = target.endTick - entity.tickCount;
        if (remaining <= 0) {
            entity.teleportTo(target.point.x, target.point.y, target.point.z);
            entity.setHealth(Math.min(entity.getMaxHealth(), Math.max(1.0f, target.point.health)));
            entity.setAbsorptionAmount(target.point.absorption);
            restoreTimeEffects(entity, target.point.effects);
            ACTIVE_REWINDS.remove(entity.getUUID());
            if (entity.getCommandSenderWorld() instanceof ServerLevel level) {
                level.sendParticles(ParticleTypes.REVERSE_PORTAL, entity.getX(), entity.getY() + entity.getBbHeight() * 0.5D, entity.getZ(), 34, 0.45D, 0.45D, 0.45D, 0.08D);
                level.playSound(null, entity.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.0F, 0.65F);
            }
            return;
        }
        double pull = 0.38D;
        double nx = entity.getX() + (target.point.x - entity.getX()) * pull;
        double ny = entity.getY() + (target.point.y - entity.getY()) * pull;
        double nz = entity.getZ() + (target.point.z - entity.getZ()) * pull;
        entity.teleportTo(nx, ny, nz);
        entity.setDeltaMovement(Vec3.ZERO);
        if (entity.getCommandSenderWorld() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, nx, ny + entity.getBbHeight() * 0.5D, nz, 16, 0.28D, 0.35D, 0.28D, 0.12D);
            level.sendParticles(ParticleTypes.END_ROD, nx, ny + entity.getBbHeight() * 0.5D, nz, 5, 0.18D, 0.22D, 0.18D, 0.04D);
        }
    }

    private static void restoreTimeEffects(LivingEntity entity, List<MobEffectInstance> effects) {
        List<MobEffectInstance> current = new ArrayList<>();
        for (MobEffectInstance effect : entity.getActiveEffects()) {
            current.add(new MobEffectInstance(effect));
        }
        for (MobEffectInstance effect : current) {
            entity.removeEffect(effect.getEffect());
        }
        for (MobEffectInstance effect : effects) {
            entity.addEffect(new MobEffectInstance(effect));
        }
    }

    private static void triggerTimeReverse(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        AABB area = player.getBoundingBox().inflate(18.0D);
        int targetTick = player.tickCount - 600;
        int affected = 0;
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity.isAlive() && (entity == player || entity instanceof ServerPlayer || isPveEnemy(entity)))) {
            TimePoint point = snapshotAt(entity, targetTick);
            if (point == null) {
                continue;
            }
            ACTIVE_REWINDS.put(entity.getUUID(), new RewindTarget(point, entity.tickCount + 12));
            if (entity != player && has(player, "mage_cryo_lock_passive")) {
                entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 180, 4, true, false));
                level.sendParticles(ParticleTypes.SNOWFLAKE, entity.getX(), entity.getY() + entity.getBbHeight() * 0.65D, entity.getZ(), 22, 0.32D, 0.42D, 0.32D, 0.04D);
            }
            affected++;
            if (entity instanceof ServerPlayer other) {
                other.displayClientMessage(Component.literal("TIME REVERSE").withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD), true);
            }
        }
        for (AbstractArrow arrow : level.getEntitiesOfClass(AbstractArrow.class, area)) {
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, arrow.getX(), arrow.getY(), arrow.getZ(), 12, 0.12D, 0.12D, 0.12D, 0.05D);
            arrow.discard();
        }
        for (ThrowableProjectile projectile : level.getEntitiesOfClass(ThrowableProjectile.class, area)) {
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, projectile.getX(), projectile.getY(), projectile.getZ(), 12, 0.12D, 0.12D, 0.12D, 0.05D);
            projectile.discard();
        }
        selfTrigger(player, "Chrono Reversal x" + affected, ParticleTypes.REVERSE_PORTAL, 90, SoundEvents.END_PORTAL_SPAWN, 0);
        for (int i = 0; i < 72; i++) {
            double angle = Math.PI * 2.0D * i / 72.0D;
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, player.getX() + Math.cos(angle) * 7.5D, player.getY() + 1.0D, player.getZ() + Math.sin(angle) * 7.5D, 3, 0.04D, 0.35D, 0.04D, 0.08D);
        }
    }

    private static TimePoint snapshotAt(LivingEntity entity, int targetTick) {
        ArrayDeque<TimePoint> points = TIME_HISTORY.get(entity.getUUID());
        if (points == null || points.isEmpty()) {
            return null;
        }
        TimePoint best = points.peekFirst();
        for (TimePoint point : points) {
            if (point.tick <= targetTick) {
                best = point;
            } else {
                break;
            }
        }
        return best;
    }

    private static boolean isTimeReversalEntity(LivingEntity entity) {
        return entity instanceof ServerPlayer || isPveEnemy(entity);
    }

    private static void tickRadiantWard(ServerPlayer player) {
        if (!flag(player, "CSTRadiantWard")) {
            return;
        }
        ServerLevel level = player.serverLevel();
        double radius = 7.5D;
        for (int ring = 0; ring < 3; ring++) {
            double y = player.getY() + 0.25D + ring * 1.25D;
            double ringRadius = radius - ring * 0.35D;
            for (int i = 0; i < 56; i++) {
                double angle = Math.PI * 2.0D * i / 56.0D;
                level.sendParticles(ParticleTypes.END_ROD, player.getX() + Math.cos(angle) * ringRadius, y, player.getZ() + Math.sin(angle) * ringRadius, 2, 0.02D, 0.35D, 0.02D, 0.01D);
            }
        }
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius), entity -> entity != player && entity.isAlive())) {
            Vec3 away = entity.position().subtract(player.position());
            if (away.lengthSqr() < 0.01D) {
                away = entity.getLookAngle();
            }
            double distance = Math.max(0.35D, Math.sqrt(away.x * away.x + away.z * away.z));
            away = new Vec3(away.x, 0.0D, away.z).normalize();
            double force = Math.min(6.0D, 2.8D + (radius - distance) * 0.65D);
            entity.setDeltaMovement(entity.getDeltaMovement().add(away.x * force, 0.28D, away.z * force));
            entity.push(away.x * force, 0.24D, away.z * force);
            entity.hurtMarked = true;
            level.sendParticles(ParticleTypes.FLASH, entity.getX(), entity.getY() + entity.getBbHeight() * 0.5D, entity.getZ(), 1, 0.04D, 0.04D, 0.04D, 0.0D);
            level.sendParticles(ParticleTypes.END_ROD, entity.getX(), entity.getY() + entity.getBbHeight() * 0.5D, entity.getZ(), 18, 0.25D, 0.35D, 0.25D, 0.08D);
            if (player.tickCount % 10 == 0) {
                level.playSound(null, entity.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.PLAYERS, 0.9F, 0.65F);
            }
        }
        if (has(player, "mage_holy_pulse_passive")) {
            player.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 45, 0, true, false));
            if (player.tickCount % 4 == 0) {
                sendRing(level, player.getX(), player.getY() + 1.65D, player.getZ(), radius * 0.82D, ParticleTypes.END_ROD, 72);
            }
            for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius), entity -> entity.isAlive())) {
                if (entity == player || isDefenderRecruit(entity)) {
                    entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 45, 0, true, false));
                    continue;
                }
                if (isUndeadLike(entity)) {
                    entity.setSecondsOnFire(5);
                    entity.hurt(player.damageSources().magic(), 2.0F);
                    entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 45, 1, true, false));
                    level.sendParticles(ParticleTypes.FLAME, entity.getX(), entity.getY() + entity.getBbHeight() * 0.55D, entity.getZ(), 12, 0.25D, 0.3D, 0.25D, 0.04D);
                }
            }
            selfTrigger(player, "Radiant Holy Ward", ParticleTypes.END_ROD, 28, SoundEvents.BEACON_POWER_SELECT, 80);
        }
    }

    private static float maxMana(ServerPlayer player) {
        Attribute attribute = ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation("irons_spellbooks:max_mana"));
        AttributeInstance instance = attribute == null ? null : player.getAttribute(attribute);
        return instance == null ? 100.0f : (float) instance.getValue();
    }

    private static String schoolKey(SchoolType school) {
        return school == null || school.getId() == null ? "" : school.getId().getPath().toLowerCase(Locale.ROOT);
    }

    private static boolean isSchool(String school, String... names) {
        for (String name : names) {
            if (school.contains(name)) {
                return true;
            }
        }
        return false;
    }

    private static void refreshWarriorPassiveAttributes(ServerPlayer player) {
        boolean guardian = has(player, "warrior_guardian_wall_passive");
        applyPercentOfCurrent(player, Attributes.ARMOR, GUARDIAN_ARMOR_ID, "Class Skill Tree Guardian Armor", guardian ? 0.25D : 0.0D);
        applyPercentOfCurrent(player, Attributes.ARMOR_TOUGHNESS, GUARDIAN_TOUGHNESS_ID, "Class Skill Tree Guardian Toughness", guardian ? 0.25D : 0.0D);

        apply(player, Attributes.ATTACK_SPEED, COLOSSUS_SPEED_ID, "Class Skill Tree Colossus Slow", has(player, "warrior_colossus_grip_passive") ? -0.75D : 0.0D, AttributeModifier.Operation.MULTIPLY_TOTAL);
        apply(player, Attributes.KNOCKBACK_RESISTANCE, TROLLHIDE_KNOCKBACK_ID, "Class Skill Tree Trollhide Knockback", has(player, "warrior_trollhide_surge_passive") ? 0.40D : 0.0D, AttributeModifier.Operation.ADDITION);
        boolean golem = has(player, "warrior_golem_heart_passive");
        applyPercentOfCurrent(player, Attributes.ARMOR, GOLEM_ARMOR_ID, "Class Skill Tree Golem Heart Armor", golem ? 1.20D : 0.0D);
        applyPercentOfCurrent(player, Attributes.MAX_HEALTH, GOLEM_HEALTH_ID, "Class Skill Tree Golem Heart Health", golem ? 0.40D : 0.0D);
        apply(player, Attributes.ATTACK_SPEED, GOLEM_ATTACK_SPEED_ID, "Class Skill Tree Golem Heart Attack Speed", golem ? -0.50D : 0.0D, AttributeModifier.Operation.MULTIPLY_TOTAL);
        boolean fireGiant = has(player, "warrior_fire_giant_passive");
        applyPercentOfCurrent(player, Attributes.MAX_HEALTH, FIRE_GIANT_HEALTH_ID, "Class Skill Tree Fire Giant Health", fireGiant ? 0.40D : 0.0D);
        ActiveFrostMonarch frostMonarch = ACTIVE_FROST_MONARCHS.get(player.getUUID());
        double frostArmor = 0.0D;
        if (frostMonarch != null) {
            double missingRatio = 1.0D - player.getHealth() / Math.max(1.0F, player.getMaxHealth());
            frostArmor = 0.75D + Math.max(0.0D, missingRatio - 0.65D) * 5.0D;
        }
        applyPercentOfCurrent(player, Attributes.ARMOR, FROST_MONARCH_ARMOR_ID, "Class Skill Tree Frost Monarch Armor", frostArmor);
        int mountainBloodStacks = has(player, "warrior_mountain_blood_passive") ? Math.min(60, player.getPersistentData().getInt("CSTMountainBloodStacks")) : 0;
        applyPercentOfCurrent(player, Attributes.ARMOR, MOUNTAIN_BLOOD_ARMOR_ID, "Class Skill Tree Mountain Blood Armor", mountainBloodStacks * 0.05D);
        if (fireGiant) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 1, true, false));
            player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 80, 0, true, false));
        }

        if (has(player, "warrior_siege_guardian_passive")) {
            int recruits = countLivingRecruits(player.serverLevel(), player, 192.0D);
            apply(player, Attributes.MAX_HEALTH, SIEGE_HEALTH_ID, "Class Skill Tree Siege Guardian Health", recruits, AttributeModifier.Operation.ADDITION);
            apply(player, Attributes.MOVEMENT_SPEED, SIEGE_SPEED_ID, "Class Skill Tree Siege Guardian Slow", -Math.min(0.55D, recruits * 0.003D), AttributeModifier.Operation.MULTIPLY_TOTAL);
            apply(player, Attributes.ATTACK_SPEED, SIEGE_ATTACK_SPEED_ID, "Class Skill Tree Siege Guardian Attack Slow", -Math.min(0.45D, recruits * 0.002D), AttributeModifier.Operation.MULTIPLY_TOTAL);
            if (mainGateAlive(player.serverLevel(), player, 320.0D)) {
                player.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 40, 0, true, false));
                player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40, 0, true, false));
                selfTrigger(player, "Siege Guardian Gate Buff", ParticleTypes.ENCHANT, 10, SoundEvents.BEACON_POWER_SELECT, 100);
            }
        } else {
            apply(player, Attributes.MAX_HEALTH, SIEGE_HEALTH_ID, "Class Skill Tree Siege Guardian Health", 0.0D, AttributeModifier.Operation.ADDITION);
            apply(player, Attributes.MOVEMENT_SPEED, SIEGE_SPEED_ID, "Class Skill Tree Siege Guardian Slow", 0.0D, AttributeModifier.Operation.MULTIPLY_TOTAL);
            apply(player, Attributes.ATTACK_SPEED, SIEGE_ATTACK_SPEED_ID, "Class Skill Tree Siege Guardian Attack Slow", 0.0D, AttributeModifier.Operation.MULTIPLY_TOTAL);
        }

        if (has(player, "warrior_paladin_vow_passive") && isDay(player.serverLevel())) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 40, 0, true, false));
        }
    }

    private static void refreshMagePassiveAttributes(ServerPlayer player) {
        boolean quick = has(player, "mage_quick_chant_passive");
        applyPercentOfCurrent(player, Attributes.MAX_HEALTH, QUICK_CHANT_HEALTH_ID, "Quick Chant Memory Debuff Health", quick ? -0.10D : 0.0D);
        apply(player, Attributes.MOVEMENT_SPEED, QUICK_CHANT_SPEED_ID, "Quick Chant Memory Debuff Slow", quick ? -0.15D : 0.0D, AttributeModifier.Operation.MULTIPLY_TOTAL);
        applyOptional(player, "irons_spellbooks:cast_time_reduction", "classskilltree:quick_chant_cast", quick ? 0.50D : 0.0D, AttributeModifier.Operation.ADDITION);
        if (quick) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0, true, false));
        }

        boolean blood = has(player, "mage_blood_pact_passive");
        apply(player, Attributes.MAX_HEALTH, BLOOD_PACT_HEALTH_ID, "Blood Pact Debuff Health", blood ? -8.0D : 0.0D, AttributeModifier.Operation.ADDITION);
        applyPercentOfCurrent(player, Attributes.ARMOR, BLOOD_PACT_ARMOR_ID, "Blood Pact Debuff Defense", blood ? -0.25D : 0.0D);

        boolean abyssal = has(player, "mage_abyssal_bargain_passive");
        applyPercentOfCurrent(player, Attributes.MAX_HEALTH, ABYSSAL_HEALTH_ID, "Abyssal Bargain Health", abyssal ? -0.45D : 0.0D);
        applyPercentOfCurrent(player, Attributes.ARMOR, ABYSSAL_ARMOR_ID, "Abyssal Bargain Defense", abyssal ? -0.20D : 0.0D);
        apply(player, Attributes.MOVEMENT_SPEED, ABYSSAL_SLOW_ID, "Abyssal Bargain Slow", abyssal ? -0.15D : 0.0D, AttributeModifier.Operation.MULTIPLY_TOTAL);
        applyOptional(player, "irons_spellbooks:spell_power", "classskilltree:abyssal_spell_power", abyssal ? 0.50D : 0.0D, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:fire_spell_power", "classskilltree:abyssal_fire", abyssal ? 0.50D : 0.0D, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:ice_spell_power", "classskilltree:abyssal_ice", abyssal ? 0.50D : 0.0D, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:lightning_spell_power", "classskilltree:abyssal_lightning", abyssal ? 0.50D : 0.0D, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:nature_spell_power", "classskilltree:abyssal_nature", abyssal ? 0.50D : 0.0D, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:holy_spell_power", "classskilltree:abyssal_holy", abyssal ? 0.50D : 0.0D, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:ender_spell_power", "classskilltree:abyssal_ender", abyssal ? 0.50D : 0.0D, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:blood_spell_power", "classskilltree:abyssal_blood", abyssal ? 0.50D : 0.0D, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:evocation_spell_power", "classskilltree:abyssal_evocation", abyssal ? 0.50D : 0.0D, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "traveloptics:aqua_spell_power", "classskilltree:abyssal_aqua", abyssal ? 0.50D : 0.0D, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:eldritch_spell_power", "classskilltree:abyssal_eldritch", abyssal ? 0.50D : 0.0D, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "cataclysm_spellbooks:abyssal_spell_power", "classskilltree:abyssal_abyssal", abyssal ? 0.50D : 0.0D, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "cataclysm_spellbooks:technomancy_spell_power", "classskilltree:abyssal_technomancy", abyssal ? 0.50D : 0.0D, AttributeModifier.Operation.ADDITION);
        if (abyssal) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 0, true, false));
        }

        boolean solar = has(player, "mage_solar_eclipse_passive");
        boolean day = isDay(player.serverLevel());
        double fireHoly = solar ? (day ? 1.00D : -1.00D) : 0.0D;
        double enderBlood = solar ? (day ? -1.00D : 1.00D) : 0.0D;
        double other = solar ? -1.00D : 0.0D;
        applyOptional(player, "irons_spellbooks:fire_spell_power", "classskilltree:solar_fire", fireHoly, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:holy_spell_power", "classskilltree:solar_holy", fireHoly, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:ender_spell_power", "classskilltree:solar_ender", enderBlood, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:blood_spell_power", "classskilltree:solar_blood", enderBlood, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:ice_spell_power", "classskilltree:solar_ice", other, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:lightning_spell_power", "classskilltree:solar_lightning", other, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:nature_spell_power", "classskilltree:solar_nature", other, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:evocation_spell_power", "classskilltree:solar_evocation", other, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "traveloptics:aqua_spell_power", "classskilltree:solar_aqua", other, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:eldritch_spell_power", "classskilltree:solar_eldritch", other, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "cataclysm_spellbooks:abyssal_spell_power", "classskilltree:solar_abyssal", other, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "cataclysm_spellbooks:technomancy_spell_power", "classskilltree:solar_technomancy", other, AttributeModifier.Operation.ADDITION);

        boolean unlawful = has(player, "mage_unlawful_art_passive");
        double unlawfulDamage = unlawful ? -0.80D : 0.0D;
        applyOptional(player, "irons_spellbooks:max_mana", "classskilltree:unlawful_art_mana", unlawful ? 2900.0D : 0.0D, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:mana_regen", "classskilltree:unlawful_art_regen", unlawful ? 1000.0D : 0.0D, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:cast_time_reduction", "classskilltree:unlawful_art_cast", unlawful ? 0.90D : 0.0D, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:spell_power", "classskilltree:unlawful_art_spell", unlawfulDamage, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:fire_spell_power", "classskilltree:unlawful_art_fire", unlawfulDamage, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:ice_spell_power", "classskilltree:unlawful_art_ice", unlawfulDamage, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:lightning_spell_power", "classskilltree:unlawful_art_lightning", unlawfulDamage, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:nature_spell_power", "classskilltree:unlawful_art_nature", unlawfulDamage, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:holy_spell_power", "classskilltree:unlawful_art_holy", unlawfulDamage, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:ender_spell_power", "classskilltree:unlawful_art_ender", unlawfulDamage, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:blood_spell_power", "classskilltree:unlawful_art_blood", unlawfulDamage, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:evocation_spell_power", "classskilltree:unlawful_art_evocation", unlawfulDamage, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "traveloptics:aqua_spell_power", "classskilltree:unlawful_art_aqua", unlawfulDamage, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:eldritch_spell_power", "classskilltree:unlawful_art_eldritch", unlawfulDamage, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "cataclysm_spellbooks:abyssal_spell_power", "classskilltree:unlawful_art_abyssal", unlawfulDamage, AttributeModifier.Operation.ADDITION);
        applyOptional(player, "cataclysm_spellbooks:technomancy_spell_power", "classskilltree:unlawful_art_technomancy", unlawfulDamage, AttributeModifier.Operation.ADDITION);

        applyOptional(player, "irons_spellbooks:mana_regen", "classskilltree:grand_archivum_regen", grandArchivumEmpowered(player) ? 1.00D : 0.0D, AttributeModifier.Operation.ADDITION);
    }

    private static void refreshRoguePassiveAttributes(ServerPlayer player) {
        int cutpurseStacks = has(player, "rogue_cutpurse_luck_passive") ? Math.min(300, player.getPersistentData().getInt("CSTCutpurseLuck")) : 0;
        apply(player, Attributes.LUCK, CUTPURSE_LUCK_ID, "Special Luck", cutpurseStacks * 0.01D, AttributeModifier.Operation.ADDITION);
        boolean glass = has(player, "rogue_glass_cannon_passive");
        apply(player, Attributes.ATTACK_SPEED, GLASS_ATTACK_SPEED_ID, "Class Skill Tree Glass Cannon Speed", glass ? 0.45D : 0.0D, AttributeModifier.Operation.MULTIPLY_TOTAL);
        applyPercentOfCurrent(player, Attributes.MAX_HEALTH, GLASS_HEALTH_ID, "Class Skill Tree Glass Cannon Health", glass ? -0.65D : 0.0D);
        boolean trueAssassin = has(player, "rogue_true_assassin_passive");
        applyPercentOfCurrent(player, Attributes.MAX_HEALTH, TRUE_ASSASSIN_HEALTH_ID, "Class Skill Tree True Assassin Health", trueAssassin ? -0.35D : 0.0D);
        apply(player, Attributes.ATTACK_SPEED, TRUE_ASSASSIN_ATTACK_SPEED_ID, "Class Skill Tree True Assassin Dual Wield", trueAssassin && isDualWieldingWeapons(player) ? 0.70D : 0.0D, AttributeModifier.Operation.MULTIPLY_TOTAL);
        if (trueAssassin) {
            player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 80, 0, true, false));
        }
    }

    private static void applyElementResists(ServerPlayer player, Map<String, Double> stats) {
        applyOptional(player, "irons_spellbooks:fire_magic_resist", "classskilltree:tier_fire_resist", stats.getOrDefault("fire_magic_resist", 0.0D), AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:ice_magic_resist", "classskilltree:tier_ice_resist", stats.getOrDefault("ice_magic_resist", 0.0D), AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:lightning_magic_resist", "classskilltree:tier_lightning_resist", stats.getOrDefault("lightning_magic_resist", 0.0D), AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:blood_magic_resist", "classskilltree:tier_blood_resist", stats.getOrDefault("blood_magic_resist", 0.0D), AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:holy_magic_resist", "classskilltree:tier_holy_resist", stats.getOrDefault("holy_magic_resist", 0.0D), AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:ender_magic_resist", "classskilltree:tier_ender_resist", stats.getOrDefault("ender_magic_resist", 0.0D), AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:nature_magic_resist", "classskilltree:tier_nature_resist", stats.getOrDefault("nature_magic_resist", 0.0D), AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:evocation_magic_resist", "classskilltree:tier_evocation_resist", stats.getOrDefault("evocation_magic_resist", 0.0D), AttributeModifier.Operation.ADDITION);
        applyOptional(player, "traveloptics:aqua_magic_resist", "classskilltree:tier_aqua_resist", stats.getOrDefault("aqua_magic_resist", 0.0D), AttributeModifier.Operation.ADDITION);
        applyOptional(player, "irons_spellbooks:eldritch_magic_resist", "classskilltree:tier_eldritch_resist", stats.getOrDefault("eldritch_magic_resist", 0.0D), AttributeModifier.Operation.ADDITION);
        applyOptional(player, "cataclysm_spellbooks:abyssal_magic_resist", "classskilltree:tier_abyssal_resist", stats.getOrDefault("abyssal_magic_resist", 0.0D), AttributeModifier.Operation.ADDITION);
        applyOptional(player, "cataclysm_spellbooks:technomancy_magic_resist", "classskilltree:tier_technomancy_resist", stats.getOrDefault("technomancy_magic_resist", 0.0D), AttributeModifier.Operation.ADDITION);
    }

    private static void refreshPehkuiScale(ServerPlayer player) {
        float target = 1.0F;
        String label = "";
        if (has(player, "warrior_golem_heart_passive")) {
            target = 3.0F;
            label = "Golem Heart Size x3";
        } else if (has(player, "warrior_fire_giant_passive")) {
            target = 2.0F;
            label = "Fire Giant Size x2";
        }
        CompoundTag tag = player.getPersistentData();
        float current = tag.contains("CSTPehkuiScale") ? tag.getFloat("CSTPehkuiScale") : 1.0F;
        boolean hadScale = tag.getBoolean("CSTPehkuiScaleApplied");
        if (Math.abs(current - target) < 0.001F && (target != 1.0F || !hadScale)) {
            return;
        }
        setPehkuiBaseScale(player, target);
        if (target == 1.0F) {
            tag.remove("CSTPehkuiScale");
            tag.remove("CSTPehkuiScaleApplied");
            selfTrigger(player, "Giant Scale Reset", ParticleTypes.POOF, 20, SoundEvents.ENCHANTMENT_TABLE_USE, 0);
        } else {
            tag.putFloat("CSTPehkuiScale", target);
            tag.putBoolean("CSTPehkuiScaleApplied", true);
            selfTrigger(player, label, target >= 3.0F ? ParticleTypes.CAMPFIRE_COSY_SMOKE : ParticleTypes.FLAME, 32, SoundEvents.IRON_GOLEM_REPAIR, 0);
        }
    }

    private static void setPehkuiBaseScale(ServerPlayer player, float target) {
        ScaleData data = ScaleTypes.BASE.getScaleData(player);
        data.setPersistence(true);
        data.setScaleTickDelay(20);
        data.setTargetScale(target);
        data.markForSync(true);
    }

    private static void setPehkuiBaseScale(Entity entity, float target) {
        ScaleData data = ScaleTypes.BASE.getScaleData(entity);
        data.setPersistence(false);
        data.setScaleTickDelay(10);
        data.setTargetScale(target);
        data.markForSync(true);
    }

    private static void tickKingsAnchor(ServerPlayer player) {
        if (!has(player, "warrior_kings_anchor_passive")) {
            player.getPersistentData().remove("CSTKingsAnchorCount");
            return;
        }
        AABB area = player.getBoundingBox().inflate(5.0D);
        List<LivingEntity> recruits = player.serverLevel().getEntitiesOfClass(LivingEntity.class, area, entity -> entity.isAlive() && isDefenderRecruit(entity));
        LivingEntity king = has(player, "warrior_kings_favourite_passive") ? findDefenderKing(player) : null;
        boolean royalFormation = king != null && king.distanceTo(player) <= 12.0D && !recruits.isEmpty();
        for (LivingEntity recruit : recruits) {
            recruit.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 60, royalFormation ? 2 : 1, true, false));
            recruit.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, royalFormation ? 1 : 0, true, false));
            recruit.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, royalFormation ? 1 : 0, true, false));
            player.serverLevel().sendParticles(royalFormation ? ParticleTypes.FLAME : ParticleTypes.END_ROD, recruit.getX(), recruit.getY() + recruit.getBbHeight() * 0.8D, recruit.getZ(), royalFormation ? 14 : 8, 0.25D, 0.35D, 0.25D, 0.02D);
        }
        if (recruits.isEmpty()) {
            player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
        } else {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1, true, false));
        }
        if (royalFormation) {
            ServerLevel level = player.serverLevel();
            if (player.tickCount % 4 == 0) {
                sendRing(level, player.getX(), player.getY() + 0.25D, player.getZ(), 5.5D, ParticleTypes.FLAME, 56);
                sendRing(level, player.getX(), player.getY() + 1.4D, player.getZ(), 3.5D, ParticleTypes.END_ROD, 36);
            }
            AABB royalArea = player.getBoundingBox().inflate(5.5D);
            for (LivingEntity enemy : level.getEntitiesOfClass(LivingEntity.class, royalArea, entity -> entity.isAlive() && entity != player && isPveEnemy(entity))) {
                enemy.setSecondsOnFire(4);
                enemy.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 2, true, false));
                if (player.tickCount % 10 == 0) {
                    enemy.hurt(player.damageSources().onFire(), 1.5F);
                    level.sendParticles(ParticleTypes.FLAME, enemy.getX(), enemy.getY() + enemy.getBbHeight() * 0.5D, enemy.getZ(), 14, 0.28D, 0.35D, 0.28D, 0.05D);
                }
            }
        }
        int last = player.getPersistentData().getInt("CSTKingsAnchorCount");
        int current = recruits.size() + (royalFormation ? 1000 : 0);
        if (last != current) {
            player.getPersistentData().putInt("CSTKingsAnchorCount", current);
            selfTrigger(player, royalFormation ? "Royal Formation" : "King's Anchor x" + recruits.size(), royalFormation ? ParticleTypes.FLAME : ParticleTypes.TOTEM_OF_UNDYING, royalFormation ? 52 : 28, SoundEvents.BEACON_POWER_SELECT, 20);
        }
    }

    private static void addGolemWeight(ServerPlayer player) {
        CompoundTag tag = player.getPersistentData();
        int stacks = Math.min(12, tag.getInt("CSTGolemWeight") + 1);
        tag.putInt("CSTGolemWeight", stacks);
        tag.putInt("CSTGolemWeightExpire", player.tickCount + 100);
        player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 120, Math.min(255, stacks - 1), true, false));
        selfTrigger(player, "Golem Weight " + stacks, ParticleTypes.CAMPFIRE_COSY_SMOKE, 10, SoundEvents.IRON_GOLEM_DAMAGE, 60);
    }

    private static void tickGolemWeight(ServerPlayer player) {
        CompoundTag tag = player.getPersistentData();
        if (tag.getInt("CSTGolemWeight") <= 0) {
            return;
        }
        if (tag.getInt("CSTGolemWeightExpire") <= player.tickCount) {
            tag.remove("CSTGolemWeight");
            tag.remove("CSTGolemWeightExpire");
            player.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            selfTrigger(player, "Golem Weight Released", ParticleTypes.POOF, 16, SoundEvents.IRON_GOLEM_REPAIR, 0);
        } else {
            int stacks = Math.min(255, Math.max(0, tag.getInt("CSTGolemWeight") - 1));
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, stacks, true, false));
        }
    }

    private static void addMountainBlood(ServerPlayer player) {
        CompoundTag tag = player.getPersistentData();
        tag.putInt("CSTMountainBloodKnockbackGrace", player.tickCount + 24);
        if (isMountainBloodManualMoving(player)) {
            resetMountainBlood(player);
            return;
        }
        int stacks = tag.getInt("CSTMountainBloodStacks");
        if (stacks <= 0 && !cooldown(player, "CST_cd_mountain_blood", 1200)) {
            return;
        }
        CombatAbilities.refreshTriggeredTreeSkill(player, "warrior_mountain_blood_passive");
        int gain = has(player, "warrior_golem_heart_passive") ? 2 : 1;
        stacks = Math.min(60, stacks + gain);
        tag.putInt("CSTMountainBloodStacks", stacks);
        tag.putInt("CSTMountainBloodLastHit", player.tickCount);
        tag.putDouble("CSTMountainBloodX", player.getX());
        tag.putDouble("CSTMountainBloodZ", player.getZ());
        if (has(player, "warrior_golem_heart_passive") && stacks % 5 <= gain - 1) {
            mountainBloodShockwave(player, stacks);
        }
        selfTrigger(player, has(player, "warrior_golem_heart_passive") ? "Mountain Golem Blood +" + (stacks * 5) + "%" : "Mountain Blood Armor +" + (stacks * 5) + "%", ParticleTypes.CAMPFIRE_COSY_SMOKE, has(player, "warrior_golem_heart_passive") ? 20 : 12, SoundEvents.ANVIL_PLACE, 35);
    }

    private static void mountainBloodShockwave(ServerPlayer player, int stacks) {
        ServerLevel level = player.serverLevel();
        double radius = Math.min(6.0D, 2.5D + stacks * 0.05D);
        sendRing(level, player.getX(), player.getY() + 0.12D, player.getZ(), radius, ParticleTypes.CAMPFIRE_COSY_SMOKE, 56);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius), entity -> entity != player && entity.isAlive() && !isDefenderRecruit(entity))) {
            knockbackTarget(player, entity, 1.4D);
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 45, 1, true, false));
            entity.hurt(player.damageSources().magic(), 2.0F + stacks * 0.05F);
        }
        selfTrigger(player, "Mountain Golem Shockwave", ParticleTypes.EXPLOSION, 22, SoundEvents.IRON_GOLEM_ATTACK, 20);
    }

    private static void tickMountainBlood(ServerPlayer player) {
        if (!has(player, "warrior_mountain_blood_passive")) {
            resetMountainBlood(player);
            return;
        }
        CompoundTag tag = player.getPersistentData();
        if (tag.getInt("CSTMountainBloodStacks") > 0 && isMountainBloodManualMoving(player)) {
            resetMountainBlood(player);
            selfTrigger(player, "Mountain Blood Reset", ParticleTypes.POOF, 12, SoundEvents.STONE_BREAK, 20);
            return;
        }
        if (tag.getInt("CSTMountainBloodStacks") > 0 && tag.getInt("CSTMountainBloodLastHit") > 0 && player.tickCount - tag.getInt("CSTMountainBloodLastHit") > 100) {
            resetMountainBlood(player);
            selfTrigger(player, "Mountain Blood Faded", ParticleTypes.POOF, 12, SoundEvents.STONE_BREAK, 20);
            return;
        }
        tag.putDouble("CSTMountainBloodX", player.getX());
        tag.putDouble("CSTMountainBloodZ", player.getZ());
    }

    private static boolean isMountainBloodMoving(ServerPlayer player) {
        CompoundTag tag = player.getPersistentData();
        if (!tag.contains("CSTMountainBloodX") || !tag.contains("CSTMountainBloodZ")) {
            return false;
        }
        double dx = player.getX() - tag.getDouble("CSTMountainBloodX");
        double dz = player.getZ() - tag.getDouble("CSTMountainBloodZ");
        return dx * dx + dz * dz > 0.018D;
    }

    private static boolean isMountainBloodManualMoving(ServerPlayer player) {
        return Math.abs(player.xxa) > 0.01F || Math.abs(player.zza) > 0.01F;
    }

    private static void resetMountainBlood(ServerPlayer player) {
        CompoundTag tag = player.getPersistentData();
        if (tag.getInt("CSTMountainBloodStacks") > 0)
            CombatAbilities.treeEnded(player, "warrior_mountain_blood_passive");
        tag.remove("CSTMountainBloodStacks");
        tag.remove("CSTMountainBloodX");
        tag.remove("CSTMountainBloodZ");
        tag.remove("CSTMountainBloodKnockbackGrace");
        tag.remove("CSTMountainBloodLastHit");
    }

    private static void tickNightWitch(ServerPlayer player) {
        if (!has(player, "mage_night_witch_passive")) {
            return;
        }
        if (isNight(player.serverLevel())) {
            player.addEffect(new MobEffectInstance(MobEffects.GLOWING, 80, 0, true, false));
            player.serverLevel().sendParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY() + 1.0D, player.getZ(), 10, 0.38D, 0.48D, 0.38D, 0.04D);
            selfTrigger(player, "Night Witch Ender Power", ParticleTypes.REVERSE_PORTAL, 18, SoundEvents.ENDERMAN_AMBIENT, 100);
        }
    }

    private static void tickMageReadyIndicators(ServerPlayer player) {
        if (!"mage".equals(SkillTreeServer.path(player)) || player.tickCount % 40 != 0) {
            return;
        }
        CompoundTag tag = player.getPersistentData();
        ArrayList<String> ready = new ArrayList<>();
        if (has(player, "mage_meteor_memory_passive") && flag(player, "CSTMeteorMemory")) {
            ready.add("Meteor +100%");
        }
        if (has(player, "mage_elemental_roulette_passive") && flag(player, "CSTElementalRouletteBoost")) {
            ready.add("Roulette +25%");
        }
        int surge = Math.min(100, tag.getInt("CSTArcaneSurgeStacks"));
        if (has(player, "mage_arcane_surge_passive") && surge > 0) {
            ready.add("Surge +" + surge + "%");
        }
        if (ready.isEmpty()) {
            return;
        }
        player.displayClientMessage(Component.literal("NEXT MAGIC READY: " + String.join(" | ", ready)).withStyle(ChatFormatting.LIGHT_PURPLE, ChatFormatting.BOLD), true);
        if (player.tickCount % 80 == 0) {
            player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.65F, 1.45F);
        }
    }

    private static void scanSecretTechniques(ServerPlayer player) {
        String path = SkillTreeServer.path(player);
        if ("warrior".equals(path)) {
            if (inventoryHasNamedItem(player, "fantasy_weapons:weapon_royal_greatsword", "General Great Sword")) {
                SkillTreeServer.unlockSecretTechnique(player, "warrior_general_quake_passive", "General Quake");
            }
            if (inventoryHasNamedItem(player, "spartanfire:lightning_dragon_bone_pike", "Engulfing Lightning")) {
                SkillTreeServer.unlockSecretTechnique(player, "warrior_musou_no_hitotachi_passive", "musou no hitotachi");
            }
        } else if ("rogue".equals(path) && inventoryHasNamedItem(player, "lfpirates:poison_bone_cutlass", "Pirate Commander Cutlass")) {
            SkillTreeServer.unlockSecretTechnique(player, "rogue_pirate_armada_passive", "Pirate Armada");
        }
    }

    private static boolean inventoryHasNamedItem(ServerPlayer player, String itemId, String name) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            if (isNamedItem(player.getInventory().getItem(i), itemId, name)) {
                return true;
            }
        }
        return false;
    }

    private static boolean holdingNamedItem(ServerPlayer player, String itemId, String name) {
        return isNamedItem(player.getMainHandItem(), itemId, name) || isNamedItem(player.getOffhandItem(), itemId, name);
    }

    private static boolean isNamedItem(ItemStack stack, String itemId, String name) {
        if (stack.isEmpty()) {
            return false;
        }
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (key == null || !key.toString().equals(itemId)) {
            return false;
        }
        return stack.getHoverName().getString().toLowerCase(Locale.ROOT).contains(name.toLowerCase(Locale.ROOT));
    }

    private static boolean isShieldBlocking(ServerPlayer player) {
        if (!player.isBlocking()) {
            return false;
        }
        ItemStack using = player.getUseItem();
        return isShieldLike(using) || isShieldLike(player.getMainHandItem()) || isShieldLike(player.getOffhandItem());
    }

    private static boolean isShieldLike(ItemStack stack) {
        return !stack.isEmpty() && (stack.getItem() instanceof ShieldItem || stack.is(Items.SHIELD) || stack.getDescriptionId().toLowerCase(Locale.ROOT).contains("shield"));
    }

    private static boolean isDualWieldingWeapons(ServerPlayer player) {
        return isWeaponLike(player.getMainHandItem()) && isWeaponLike(player.getOffhandItem());
    }

    private static boolean isWeaponLike(ItemStack stack) {
        if (stack.isEmpty() || isShieldLike(stack)) {
            return false;
        }
        String id = ForgeRegistries.ITEMS.getKey(stack.getItem()) == null ? stack.getDescriptionId().toLowerCase(Locale.ROOT) : ForgeRegistries.ITEMS.getKey(stack.getItem()).toString().toLowerCase(Locale.ROOT);
        return id.contains("sword") || id.contains("axe") || id.contains("dagger") || id.contains("knife") || id.contains("spear") || id.contains("katana") || id.contains("rapier") || id.contains("mace") || id.contains("hammer");
    }

    private static void bannerRally(ServerPlayer player) {
        AABB area = player.getBoundingBox().inflate(5.0D);
        for (ServerPlayer ally : player.serverLevel().players()) {
            if (ally.distanceTo(player) <= 5.0D) {
                applyBannerRallyBuff(ally);
            }
        }
        for (LivingEntity entity : player.serverLevel().getEntitiesOfClass(LivingEntity.class, area, entity -> entity != player && isDefenderRecruit(entity))) {
            applyBannerRallyBuff(entity);
        }
    }

    private static void applyBannerRallyBuff(LivingEntity entity) {
        entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 60, 0, true, false));
        entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 20, 0, true, false));
        entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 0, true, false));
    }

    private static void startBannerOfLastWar(ServerPlayer player, boolean rallyLink) {
        ServerLevel level = player.serverLevel();
        ActiveWarBanner old = ACTIVE_WAR_BANNERS.remove(player.getUUID());
        if (old != null) {
            restoreManagedFakeBlocks(level, old.blocks);
        }
        Vec3 center = player.position();
        ActiveWarBanner banner = new ActiveWarBanner(center.x, center.y, center.z,
                player.tickCount + CombatTreeRules.activeTicks("warrior_banner_of_last_war_passive"), rallyLink);
        banner.blocks.addAll(buildWarBannerBlocks(player, banner));
        ACTIVE_WAR_BANNERS.put(player.getUUID(), banner);
        sendManagedFakeBlocks(level, center, banner.blocks, false);
        applyWarBannerPulse(player, banner, true);
        sendRing(level, center.x, center.y + 0.08D, center.z, rallyLink ? 12.0D : 10.0D, rallyLink ? ParticleTypes.TOTEM_OF_UNDYING : ParticleTypes.ENCHANT, rallyLink ? 150 : 110);
        level.playSound(null, player.blockPosition(), SoundEvents.RAID_HORN.value(), SoundSource.PLAYERS, 1.8F, rallyLink ? 0.72F : 0.82F);
        level.playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.2F, 0.65F);
    }

    private static void tickBannerOfLastWar(ServerPlayer player) {
        ActiveWarBanner banner = ACTIVE_WAR_BANNERS.get(player.getUUID());
        if (banner == null) {
            return;
        }
        ServerLevel level = player.serverLevel();
        if (!has(player, "warrior_banner_of_last_war_passive") || !player.isAlive() || player.tickCount >= banner.endTick) {
            ACTIVE_WAR_BANNERS.remove(player.getUUID());
            restoreManagedFakeBlocks(level, banner.blocks);
            level.playSound(null, new BlockPos((int) Math.floor(banner.x), (int) Math.floor(banner.y), (int) Math.floor(banner.z)), SoundEvents.BEACON_DEACTIVATE, SoundSource.PLAYERS, 0.9F, 0.75F);
            return;
        }
        Vec3 center = new Vec3(banner.x, banner.y, banner.z);
        if (player.tickCount >= banner.nextRefreshTick) {
            sendManagedFakeBlocks(level, center, banner.blocks, false);
            banner.nextRefreshTick = player.tickCount + 20;
        }
        if (player.tickCount >= banner.nextPulseTick) {
            applyWarBannerPulse(player, banner, false);
            banner.nextPulseTick = player.tickCount + 20;
        }
        if (player.tickCount >= banner.nextSoundTick) {
            level.playSound(null, new BlockPos((int) Math.floor(banner.x), (int) Math.floor(banner.y), (int) Math.floor(banner.z)), banner.rallyLink ? SoundEvents.BELL_BLOCK : SoundEvents.NOTE_BLOCK_BELL.value(), SoundSource.PLAYERS, banner.rallyLink ? 1.35F : 1.0F, banner.rallyLink ? 0.72F : 0.95F);
            banner.nextSoundTick = player.tickCount + 60;
        }
        if (player.tickCount % 10 == 0) {
            sendRing(level, banner.x, banner.y + 0.12D, banner.z, banner.rallyLink ? 12.0D : 10.0D, banner.rallyLink ? ParticleTypes.TOTEM_OF_UNDYING : ParticleTypes.ENCHANT, banner.rallyLink ? 86 : 62);
            level.sendParticles(ParticleTypes.FIREWORK, banner.x, banner.y + 5.2D, banner.z, banner.rallyLink ? 34 : 24, 5.5D, 1.6D, 5.5D, 0.03D);
        }
    }

    private static void applyWarBannerPulse(ServerPlayer player, ActiveWarBanner banner, boolean opening) {
        ServerLevel level = player.serverLevel();
        AABB area = new AABB(banner.x - 15.0D, banner.y - 5.0D, banner.z - 15.0D, banner.x + 15.0D, banner.y + 8.0D, banner.z + 15.0D);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, LivingEntity::isAlive)) {
            if (isDefenderRecruit(entity)) {
                entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 2, true, false));
                entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 60, 1, true, false));
                entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 0, true, false));
                if (banner.rallyLink) {
                    entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 80, 1, true, false));
                    entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 0, true, false));
                }
                level.sendParticles(banner.rallyLink ? ParticleTypes.TOTEM_OF_UNDYING : ParticleTypes.HAPPY_VILLAGER, entity.getX(), entity.getY() + entity.getBbHeight() * 0.75D, entity.getZ(), opening ? 18 : 8, 0.35D, 0.35D, 0.35D, 0.03D);
            } else if (isPveEnemy(entity)) {
                entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, banner.rallyLink ? 2 : 1, true, false));
                entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 50, 0, true, false));
                if (banner.rallyLink) {
                    entity.setSecondsOnFire(3);
                }
                if (opening || player.tickCount % 20 == 0) {
                    level.sendParticles(ParticleTypes.ASH, entity.getX(), entity.getY() + entity.getBbHeight() * 0.45D, entity.getZ(), 10, 0.35D, 0.28D, 0.35D, 0.02D);
                }
            }
        }
        if (banner.rallyLink) {
            for (ServerPlayer ally : level.players()) {
                if (!ally.isSpectator() && ally.distanceToSqr(banner.x, banner.y, banner.z) <= 225.0D) {
                    ally.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 60, 0, true, false));
                    ally.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 60, 0, true, false));
                    ally.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 0, true, false));
                }
            }
        }
    }

    private static List<FakeFloorBlock> buildWarBannerBlocks(ServerPlayer player, ActiveWarBanner banner) {
        ServerLevel level = player.serverLevel();
        ArrayList<FakeFloorBlock> blocks = new ArrayList<>();
        HashSet<BlockPos> seen = new HashSet<>();
        Vec3 look = player.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0.0D, look.z);
        if (flat.lengthSqr() < 0.001D) {
            flat = Vec3.directionFromRotation(0.0F, player.getYRot());
            flat = new Vec3(flat.x, 0.0D, flat.z);
        }
        flat = flat.normalize();
        Vec3 right = new Vec3(-flat.z, 0.0D, flat.x).normalize();
        int baseY = (int) Math.floor(banner.y);
        List<BlockState> floorPalette = banner.rallyLink ? List.of(
                Blocks.GOLD_BLOCK.defaultBlockState(),
                Blocks.YELLOW_CONCRETE.defaultBlockState(),
                Blocks.ORANGE_CONCRETE.defaultBlockState(),
                Blocks.RED_CONCRETE.defaultBlockState(),
                Blocks.GLOWSTONE.defaultBlockState()
        ) : List.of(
                Blocks.RED_CONCRETE.defaultBlockState(),
                Blocks.ORANGE_CONCRETE.defaultBlockState(),
                Blocks.YELLOW_WOOL.defaultBlockState(),
                Blocks.GOLD_BLOCK.defaultBlockState(),
                Blocks.RED_WOOL.defaultBlockState()
        );
        for (int dx = -10; dx <= 10; dx++) {
            for (int dz = -10; dz <= 10; dz++) {
                double dist = Math.sqrt(dx * dx + dz * dz);
                if (dist > (banner.rallyLink ? 10.5D : 9.0D) || (dist < 3.0D && player.getRandom().nextDouble() < 0.40D)) {
                    continue;
                }
                if (player.getRandom().nextDouble() > (dist > 7.0D ? 0.42D : 0.22D)) {
                    continue;
                }
                BlockPos floor = findIceFieldFloor(level, (int) Math.floor(banner.x + dx), baseY, (int) Math.floor(banner.z + dz));
                if (floor == null) {
                    continue;
                }
                addPirateBlock(blocks, seen, floor, floorPalette.get(player.getRandom().nextInt(floorPalette.size())));
            }
        }
        int[] bannerOffsets = banner.rallyLink ? new int[] {-7, -3, 0, 3, 7} : new int[] {-5, 0, 5};
        for (int offset : bannerOffsets) {
            double x = banner.x + right.x * offset + flat.x * 1.5D;
            double z = banner.z + right.z * offset + flat.z * 1.5D;
            BlockPos floor = findIceFieldFloor(level, (int) Math.floor(x), baseY, (int) Math.floor(z));
            if (floor == null) {
                floor = new BlockPos((int) Math.floor(x), baseY - 1, (int) Math.floor(z));
            }
            for (int y = 1; y <= 8; y++) {
                addPirateBlock(blocks, seen, floor.above(y), y % 3 == 0 ? Blocks.CHAIN.defaultBlockState() : Blocks.OAK_FENCE.defaultBlockState());
            }
            for (int side = -1; side <= 1; side++) {
                for (int y = 4; y <= 8; y++) {
                    BlockPos cloth = floor.above(y).offset((int) Math.round(right.x * side), 0, (int) Math.round(right.z * side));
                    BlockState state = y == 8 ? Blocks.GOLD_BLOCK.defaultBlockState() : side == 0 ? Blocks.RED_CONCRETE.defaultBlockState() : (banner.rallyLink ? Blocks.YELLOW_CONCRETE.defaultBlockState() : Blocks.ORANGE_WOOL.defaultBlockState());
                    addPirateBlock(blocks, seen, cloth, state);
                }
            }
            addPirateBlock(blocks, seen, floor.above(9), banner.rallyLink ? Blocks.GLOWSTONE.defaultBlockState() : Blocks.GOLD_BLOCK.defaultBlockState());
        }
        return blocks;
    }

    private static void addAldousStacks(ServerPlayer player, LivingEntity killed) {
        boolean burstKill = killed.getPersistentData().hasUUID("CSTAldousBurstKiller") && killed.getPersistentData().getUUID("CSTAldousBurstKiller").equals(player.getUUID());
        int gain = burstKill ? 3 : 1;
        killed.getPersistentData().remove("CSTAldousBurstKiller");
        CompoundTag tag = player.getPersistentData();
        int stacks = Math.min(2000, tag.getInt("CSTAldousStacks") + gain);
        tag.putInt("CSTAldousStacks", stacks);
        selfTrigger(player, "Aldous +" + gain + " Stack (" + stacks + ")", ParticleTypes.SOUL, 18, SoundEvents.EXPERIENCE_ORB_PICKUP, 0);
        SkillTreeServer.requestSync(player);
    }

    private static boolean wardenReady(ServerPlayer player) {
        return player.getPersistentData().getBoolean("CSTWardenReady");
    }

    private static void setWardenReady(ServerPlayer player, boolean ready) {
        player.getPersistentData().putBoolean("CSTWardenReady", ready);
    }

    private static boolean isMeleeCritical(ServerPlayer player) {
        return player.fallDistance > 0.0F && !player.onGround() && !player.onClimbable() && !player.isInWater() && !player.hasEffect(MobEffects.BLINDNESS) && !player.isPassenger() && !player.isSprinting();
    }

    private static boolean isAnyRecruit(LivingEntity entity) {
        String key = entityKey(entity);
        return key.contains("recruits:") || entity.getTags().contains("PVERecruitEnemy") || entity.getTags().contains("PVECustomRecruitEnemy") || entity.getTags().contains("PVEDefender");
    }

    private static boolean isEnemyRecruit(LivingEntity entity) {
        return entity.getTags().contains("PVERecruitEnemy")
                || entity.getTags().contains("PVECustomRecruitEnemy")
                || teamName(entity).equals("Attacker") && entityKey(entity).contains("recruits:");
    }

    private static boolean isPveEnemy(LivingEntity entity) {
        return entity.getTags().contains("PVEEnemy")
                || entity.getTags().contains("PVERecruitEnemy")
                || entity.getTags().contains("PVECustomRecruitEnemy")
                || isEnemyRecruit(entity);
    }

    static boolean isDefenderRecruit(LivingEntity entity) {
        return entity.getTags().contains("PVEDefender")
                || teamName(entity).equals("Defender") && entityKey(entity).contains("recruits:");
    }

    static boolean isCommanderRecruit(LivingEntity entity) {
        String key = entityKey(entity);
        String name = entity.getName().getString().toLowerCase(Locale.ROOT);
        return isEnemyRecruit(entity) && (key.contains("commander") || key.contains("captain") || key.contains("king") || key.contains("general") || name.contains("commander") || name.contains("captain") || name.contains("king") || name.contains("general"));
    }

    private static String teamName(LivingEntity entity) {
        return entity.getTeam() == null ? "" : entity.getTeam().getName();
    }

    private static int countLivingRecruits(ServerLevel level, ServerPlayer player, double radius) {
        return level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius), SkillTreeEvents::isAnyRecruit).size();
    }

    private static boolean mainGateAlive(ServerLevel level, ServerPlayer player, double radius) {
        return !level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius), entity -> entity.getHealth() > 0.0f && (entity.getTags().contains("PVEGate") || entity.getTags().contains("PVEGateLure"))).isEmpty();
    }

    private static void stunTarget(ServerPlayer player, LivingEntity target) {
        trigger(player, target, "Siege Guardian Stun", ParticleTypes.ENCHANT, 18, SoundEvents.ANVIL_LAND, 0);
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 255, true, false));
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 40, 2, true, false));
    }

    private static void knockbackTarget(ServerPlayer player, LivingEntity target, double strength) {
        Vec3 direction = target.position().subtract(player.position());
        if (direction.lengthSqr() < 0.0001D) {
            direction = player.getLookAngle();
        }
        direction = direction.normalize();
        target.push(direction.x * strength, 0.35D, direction.z * strength);
        target.hurtMarked = true;
    }

    private static void knockbackNearby(ServerPlayer player, double radius, double strength) {
        for (LivingEntity entity : player.serverLevel().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(radius), entity -> entity != player && entity.isAlive())) {
            knockbackTarget(player, entity, strength);
        }
    }

    private static void knockForwardEnemies(ServerPlayer player, double range, double strength) {
        Vec3 look = player.getLookAngle().normalize();
        Vec3 center = player.position().add(look.scale(range * 0.65D));
        AABB area = new AABB(center.x - 1.5D, player.getY() - 1.0D, center.z - 1.5D, center.x + 1.5D, player.getY() + 2.0D, center.z + 1.5D);
        for (LivingEntity entity : player.serverLevel().getEntitiesOfClass(LivingEntity.class, area, entity -> entity != player && entity.isAlive())) {
            Vec3 toEntity = entity.position().subtract(player.position()).normalize();
            if (look.dot(toEntity) > 0.15D) {
                knockbackTarget(player, entity, strength);
            }
        }
    }

    private static LivingEntity nearestEnemy(LivingEntity from, ServerPlayer player, double radius, Set<UUID> excluded) {
        LivingEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (LivingEntity entity : player.serverLevel().getEntitiesOfClass(LivingEntity.class, from.getBoundingBox().inflate(radius), entity -> entity != player && entity.isAlive() && !excluded.contains(entity.getUUID()) && !isDefenderRecruit(entity) && !entity.getPersistentData().getBoolean("CSTAfterimage") && !entity.getPersistentData().getBoolean("CSTShadowClone") && !entity.getPersistentData().getBoolean("CSTPirateSoul"))) {
            double dist = entity.distanceToSqr(from);
            if (dist < bestDist) {
                best = entity;
                bestDist = dist;
            }
        }
        return best;
    }

    private static void slashLine(ServerLevel level, Vec3 from, Vec3 to, ParticleOptions particle) {
        Vec3 diff = to.subtract(from);
        int steps = Math.max(4, (int) Math.ceil(diff.length() * 4.0D));
        for (int i = 0; i <= steps; i++) {
            Vec3 p = from.add(diff.scale(i / (double) steps));
            level.sendParticles(particle, p.x, p.y, p.z, 2, 0.03D, 0.03D, 0.03D, 0.0D);
        }
    }

    private static void sendRing(ServerLevel level, double x, double y, double z, double radius, ParticleOptions particle, int points) {
        for (int i = 0; i < points; i++) {
            double angle = Math.PI * 2.0D * i / points;
            level.sendParticles(particle, x + Math.cos(angle) * radius, y, z + Math.sin(angle) * radius, 2, 0.04D, 0.08D, 0.04D, 0.03D);
        }
    }

    private static void sendVerticalRing(ServerLevel level, Vec3 center, Vec3 normal, double radius, ParticleOptions particle, int points) {
        Vec3 n = normal.normalize();
        Vec3 up = Math.abs(n.y) > 0.92D ? new Vec3(1.0D, 0.0D, 0.0D) : new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 right = n.cross(up).normalize();
        Vec3 vertical = right.cross(n).normalize();
        for (int i = 0; i < points; i++) {
            double angle = Math.PI * 2.0D * i / points;
            Vec3 p = center.add(right.scale(Math.cos(angle) * radius)).add(vertical.scale(Math.sin(angle) * radius));
            level.sendParticles(particle, p.x, p.y, p.z, 2, 0.035D, 0.035D, 0.035D, 0.02D);
        }
    }

    private static UUID spawnMusouPike(ServerPlayer player) {
        ServerLevel level = player.serverLevel();
        ArmorStand pike = EntityType.ARMOR_STAND.create(level);
        if (pike == null) {
            return null;
        }
        Vec3 start = player.position().add(0.0D, 5.2D, 0.0D);
        pike.moveTo(start.x, start.y, start.z, player.getYRot(), 0.0F);
        pike.setInvisible(true);
        pike.setInvulnerable(true);
        pike.setNoGravity(true);
        pike.setSilent(true);
        pike.setShowArms(true);
        pike.setNoBasePlate(true);
        pike.getPersistentData().putBoolean("CSTMusouPike", true);
        pike.getPersistentData().putUUID("CSTMusouOwner", player.getUUID());
        ItemStack weapon = player.getMainHandItem().copy();
        if (weapon.isEmpty()) {
            weapon = new ItemStack(Items.TRIDENT);
        }
        pike.setItemSlot(EquipmentSlot.MAINHAND, weapon);
        pike.setRightArmPose(new net.minecraft.core.Rotations(-95.0F, 0.0F, 0.0F));
        level.addFreshEntity(pike);
        setPehkuiBaseScale(pike, 6.5F);
        return pike.getUUID();
    }

    private static void updateMusouPikeVisual(ServerLevel level, ActiveMusou musou, Vec3 tail, Vec3 tip, int age) {
        if (musou.pike == null || !(level.getEntity(musou.pike) instanceof ArmorStand pike)) {
            return;
        }
        Vec3 shaft = tip.subtract(tail);
        if (shaft.lengthSqr() < 0.001D) {
            return;
        }
        Vec3 dir = shaft.normalize();
        Vec3 center = tail.lerp(tip, 0.52D);
        float yaw = (float) (Math.toDegrees(Math.atan2(dir.z, dir.x)) - 90.0D);
        double horizontal = Math.sqrt(dir.x * dir.x + dir.z * dir.z);
        float pitch = (float) -Math.toDegrees(Math.atan2(dir.y, horizontal));
        pike.teleportTo(center.x, center.y, center.z);
        pike.setYRot(yaw + (float) Math.sin(age * 0.16D) * 18.0F);
        pike.setXRot(pitch);
        pike.setRightArmPose(new net.minecraft.core.Rotations(pitch - 90.0F, 0.0F, (float) Math.sin(age * 0.2D) * 24.0F));
        pike.hurtMarked = true;
    }

    private static void discardMusouPike(ServerLevel level, ActiveMusou musou) {
        if (musou.pike != null && level.getEntity(musou.pike) instanceof ArmorStand pike) {
            level.sendParticles(ParticleTypes.FLASH, pike.getX(), pike.getY() + 1.0D, pike.getZ(), 2, 0.08D, 0.08D, 0.08D, 0.0D);
            pike.discard();
        }
    }

    private static void drawMusouPike(ServerLevel level, Vec3 tail, Vec3 tip, int age) {
        Vec3 shaft = tip.subtract(tail);
        double length = Math.max(0.1D, shaft.length());
        Vec3 dir = shaft.normalize();
        Vec3 side = new Vec3(-dir.z, 0.0D, dir.x);
        if (side.lengthSqr() < 0.001D) {
            side = new Vec3(1.0D, 0.0D, 0.0D);
        }
        side = side.normalize();
        int steps = Math.max(12, (int) Math.ceil(length * 5.0D));
        for (int i = 0; i <= steps; i++) {
            double t = i / (double) steps;
            Vec3 p = tail.add(shaft.scale(t));
            double spin = age * 0.28D + t * Math.PI * 8.0D;
            Vec3 swirl = side.scale(Math.cos(spin) * 0.18D).add(new Vec3(0.0D, Math.sin(spin) * 0.18D, 0.0D));
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.x, p.y, p.z, 2, 0.035D, 0.035D, 0.035D, 0.01D);
            level.sendParticles(ParticleTypes.END_ROD, p.x + swirl.x, p.y + swirl.y, p.z + swirl.z, 1, 0.02D, 0.02D, 0.02D, 0.0D);
        }
        Vec3 left = tip.subtract(dir.scale(1.25D)).add(side.scale(0.82D));
        Vec3 right = tip.subtract(dir.scale(1.25D)).subtract(side.scale(0.82D));
        slashLine(level, left, tip, ParticleTypes.FLASH);
        slashLine(level, right, tip, ParticleTypes.FLASH);
        level.sendParticles(ParticleTypes.FLASH, tip.x, tip.y, tip.z, 1, 0.04D, 0.04D, 0.04D, 0.0D);
    }

    private static void pushMusouDuelField(ServerPlayer player, LivingEntity target) {
        ServerLevel level = player.serverLevel();
        Vec3 center = target.position();
        double radius = 4.0D;
        if (player.tickCount % 2 == 0) {
            sendRing(level, target.getX(), target.getY() + 0.08D, target.getZ(), radius, ParticleTypes.ELECTRIC_SPARK, 48);
            sendRing(level, target.getX(), target.getY() + 1.25D, target.getZ(), radius * 0.92D, ParticleTypes.END_ROD, 36);
        }
        AABB area = target.getBoundingBox().inflate(radius + 1.0D);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity.isAlive() && entity != player && entity != target && !isDefenderRecruit(entity))) {
            Vec3 away = entity.position().subtract(center);
            if (away.lengthSqr() < 0.001D) {
                away = player.getLookAngle();
            }
            if (away.horizontalDistanceSqr() < radius * radius) {
                Vec3 push = away.normalize().scale(1.05D);
                entity.push(push.x, 0.12D, push.z);
                entity.hurtMarked = true;
                entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 1, true, false));
                level.sendParticles(ParticleTypes.POOF, entity.getX(), entity.getY() + entity.getBbHeight() * 0.45D, entity.getZ(), 10, 0.22D, 0.2D, 0.22D, 0.04D);
            }
        }
    }

    private static boolean isDay(ServerLevel level) {
        long day = level.getDayTime() % 24000L;
        return day >= 0L && day < 12000L;
    }

    private static boolean has(ServerPlayer player, String id) {
        return CombatAbilities.hasEquipped(player, id) && CombatAbilities.available(player, id);
    }

    private static boolean hasAny(ServerPlayer player, String... ids) {
        for (String id : ids) {
            if (has(player, id)) {
                return true;
            }
        }
        return false;
    }

    private static boolean markTarget(ServerPlayer player, LivingEntity target) {
        String key = "CSTMark_" + player.getUUID();
        CompoundTag tag = target.getPersistentData();
        int now = target.tickCount;
        if (tag.getInt(key) > now) {
            return false;
        }
        tag.putInt(key, now + 360);
        return true;
    }

    private static boolean isMarked(ServerPlayer player, LivingEntity target) {
        return target.getPersistentData().getInt("CSTMark_" + player.getUUID()) > target.tickCount;
    }

    private static boolean markSaboteurTarget(ServerPlayer player, LivingEntity target) {
        if (!isSaboteurMarkTarget(target) || !cooldownReady(player, "CST_cd_saboteurs_mark")) {
            return false;
        }
        String key = "CSTSaboteurMark_" + player.getUUID();
        CompoundTag tag = target.getPersistentData();
        int now = target.tickCount;
        if (tag.getInt(key) > now) {
            return false;
        }
        int expire = now + 400;
        tag.putInt(key, expire);
        tag.putUUID("CSTSaboteurMarkOwner", player.getUUID());
        tag.putInt("CSTSaboteurMarkExpire", expire);
        return true;
    }

    private static boolean isSaboteurMarked(ServerPlayer player, LivingEntity target) {
        return isSaboteurMarkTarget(target) && target.getPersistentData().getInt("CSTSaboteurMark_" + player.getUUID()) > target.tickCount;
    }

    private static boolean isSaboteurMarkTarget(LivingEntity target) {
        return isPveEnemy(target) || isGateSiegeTarget(target);
    }

    private static boolean cooldown(ServerPlayer player, String key, int ticks) {
        CompoundTag tag = player.getPersistentData();
        int now = cooldownNow(player);
        int stored = tag.getInt(key);
        if (stored > now && stored - now > 12000) {
            tag.remove(key);
            stored = 0;
        }
        if (stored > now) {
            return false;
        }
        tag.putInt(key, now + CombatTreeRules.onCooldown(player, key, ticks));
        return true;
    }

    private static boolean cooldownReady(ServerPlayer player, String key) {
        int now = cooldownNow(player);
        int stored = player.getPersistentData().getInt(key);
        if (stored > now && stored - now > 12000) {
            player.getPersistentData().remove(key);
            return true;
        }
        return stored <= now;
    }

    private static void setFlag(ServerPlayer player, String key, int ticks) {
        player.getPersistentData().putInt(key, cooldownNow(player) + ticks);
    }

    private static boolean flag(ServerPlayer player, String key) {
        return player.getPersistentData().getInt(key) > cooldownNow(player);
    }

    private static void clearFlag(ServerPlayer player, String key) {
        player.getPersistentData().remove(key);
    }

    private static int cooldownNow(ServerPlayer player) {
        long time = player.serverLevel().getGameTime();
        return time > Integer.MAX_VALUE - 12000L ? Integer.MAX_VALUE - 12000 : (int) time;
    }

    private static boolean pulse(ServerPlayer player, String key, int every) {
        CompoundTag tag = player.getPersistentData();
        int value = tag.getInt(key) + 1;
        CombatTreeRules.onCounter(player, key, value, every);
        if (value >= every) {
            tag.putInt(key, 0);
            return true;
        }
        tag.putInt(key, value);
        return false;
    }

    static void reactionElement(ServerPlayer player, LivingEntity target, String element, float baseDamage, int durationTicks, float strength, String reason) {
        if (player == null || target == null || player.level().isClientSide || target instanceof Player || !target.isAlive()) {
            return;
        }
        try {
            if (!siegeReactionLookupDone) {
                siegeReactionLookupDone = true;
                Class<?> api = Class.forName("com.rabpitz.siegespellreaction.SiegeSpellReactionApi");
                siegeReactionApplyElement = api.getMethod("applyElement", LivingEntity.class, String.class, Entity.class, float.class, int.class, float.class, String.class);
            }
            if (siegeReactionApplyElement != null) {
                siegeReactionApplyElement.invoke(null, target, element, player, baseDamage, durationTicks, strength, reason);
            }
        } catch (ClassNotFoundException ignored) {
            siegeReactionApplyElement = null;
        } catch (Throwable ignored) {
            siegeReactionApplyElement = null;
        }
    }

    private static void trigger(ServerPlayer player, LivingEntity target, String text, ParticleOptions particle, int count, SoundEvent sound, int cooldown) {
        if (cooldown > 0 && !cooldown(player, "CST_indicator_" + text.replace(" ", "_").toLowerCase(Locale.ROOT), cooldown)) {
            return;
        }
        CombatTreeRules.onFeedback(player, text);
        player.displayClientMessage(Component.literal(text).withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), true);
        if (target.getCommandSenderWorld() instanceof ServerLevel level) {
            level.sendParticles(particle, target.getX(), target.getY() + target.getBbHeight() * 0.65, target.getZ(), count, 0.35, 0.45, 0.35, 0.08);
            level.playSound(null, target.blockPosition(), sound, SoundSource.PLAYERS, 1.25f, 0.92f + player.getRandom().nextFloat() * 0.18f);
        }
    }

    private static void selfTrigger(ServerPlayer player, String text, ParticleOptions particle, int count, SoundEvent sound, int cooldown) {
        if (cooldown > 0 && !cooldown(player, "CST_indicator_" + text.replace(" ", "_").toLowerCase(Locale.ROOT), cooldown)) {
            return;
        }
        CombatTreeRules.onFeedback(player, text);
        player.displayClientMessage(Component.literal(text).withStyle(ChatFormatting.AQUA, ChatFormatting.BOLD), true);
        ServerLevel level = player.serverLevel();
        level.sendParticles(particle, player.getX(), player.getY() + 1.0, player.getZ(), count, 0.35, 0.45, 0.35, 0.08);
        level.playSound(null, player.blockPosition(), sound, SoundSource.PLAYERS, 1.15f, 0.95f + player.getRandom().nextFloat() * 0.12f);
    }

    private static ServerPlayer attacker(Entity entity) {
        return entity instanceof ServerPlayer player ? player : null;
    }

    private static String signature(LivingHurtEvent event) {
        StringBuilder sig = new StringBuilder(event.getSource().getMsgId().toLowerCase(Locale.ROOT));
        Entity direct = event.getSource().getDirectEntity();
        Entity owner = event.getSource().getEntity();
        if (direct != null) {
            sig.append(' ').append(entityKey(direct));
        }
        if (owner != null) {
            sig.append(' ').append(entityKey(owner));
        }
        return sig.toString();
    }

    private static String signature(LivingDeathEvent event) {
        StringBuilder sig = new StringBuilder(event.getSource().getMsgId().toLowerCase(Locale.ROOT));
        Entity direct = event.getSource().getDirectEntity();
        Entity owner = event.getSource().getEntity();
        if (direct != null) {
            sig.append(' ').append(entityKey(direct));
        }
        if (owner != null) {
            sig.append(' ').append(entityKey(owner));
        }
        return sig.toString();
    }

    private static String entityKey(Entity entity) {
        ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        String registry = key == null ? "" : key.toString().toLowerCase(Locale.ROOT);
        String name = entity.getName().getString().toLowerCase(Locale.ROOT);
        return registry + " " + name;
    }

    private static boolean isPoison(String signature) {
        return signature.contains("poison") || signature.contains("plague") || signature.contains("venom") || signature.contains("toxic");
    }

    private static boolean elemental(String signature, String word) {
        return signature.contains(word);
    }

    static boolean isBossLike(LivingEntity entity) {
        String key = entityKey(entity);
        return key.contains("boss") || key.contains("dragon") || key.contains("king") || key.contains("warden") || key.contains("cyclops") || entity.getMaxHealth() >= 80.0f;
    }

    static boolean isGateSiegeTarget(LivingEntity entity) {
        String key = entityKey(entity);
        return key.contains("gate") || key.contains("lure") || key.contains("wall") || key.contains("siege") || key.contains("castle") || key.contains("barricade");
    }

    static boolean isCommander(LivingEntity entity) {
        String key = entityKey(entity);
        return key.contains("king") || key.contains("captain") || key.contains("commander") || key.contains("general") || key.contains("warden") || key.contains("boss");
    }

    private static boolean isKingLike(LivingEntity entity) {
        String key = entityKey(entity);
        String name = entity.getName().getString().toLowerCase(Locale.ROOT);
        return key.contains("king") || key.contains("commander") || key.contains("captain") || key.contains("general") || name.contains("king") || name.contains("commander") || name.contains("captain") || name.contains("general");
    }

    private static boolean isUndeadLike(LivingEntity entity) {
        String key = entityKey(entity);
        return key.contains("zombie") || key.contains("skeleton") || key.contains("undead") || key.contains("wight") || key.contains("lich") || key.contains("draugr") || key.contains("corpse") || key.contains("dead");
    }

    private static boolean isFast(ServerPlayer player) {
        return player.isSprinting() || player.getDeltaMovement().horizontalDistanceSqr() > 0.014 || player.hasEffect(MobEffects.MOVEMENT_SPEED);
    }

    private static boolean isNight(ServerLevel level) {
        long day = level.getDayTime() % 24000L;
        return day >= 13000L && day <= 23000L;
    }

    private static boolean isBehind(ServerPlayer player, LivingEntity target) {
        var look = target.getLookAngle().normalize();
        var direction = player.position().subtract(target.position()).normalize();
        return look.dot(direction) < -0.35;
    }

    private static void apply(ServerPlayer player, Attribute attribute, UUID id, String name, double amount, AttributeModifier.Operation operation) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        AttributeModifier old = instance.getModifier(id);
        if (old != null) {
            instance.removeModifier(old);
        }
        if (Math.abs(amount) > 0.0001) {
            instance.addTransientModifier(new AttributeModifier(id, name, amount, operation));
        }
    }

    private static void applyPercentOfCurrent(ServerPlayer player, Attribute attribute, UUID id, String name, double percent) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance == null) {
            return;
        }
        AttributeModifier old = instance.getModifier(id);
        if (old != null) {
            instance.removeModifier(old);
        }
        if (Math.abs(percent) > 0.0001D) {
            instance.addTransientModifier(new AttributeModifier(id, name, instance.getValue() * percent, AttributeModifier.Operation.ADDITION));
        }
    }

    private static void applyOptional(ServerPlayer player, String id, String modifierId, double amount, AttributeModifier.Operation operation) {
        Attribute attribute = ForgeRegistries.ATTRIBUTES.getValue(new ResourceLocation(id));
        if (attribute == null) {
            return;
        }
        apply(player, attribute, UUID.nameUUIDFromBytes(modifierId.getBytes(StandardCharsets.UTF_8)), "Class Skill Tree " + id, amount, operation);
    }

    private record TimePoint(int tick, double x, double y, double z, float health, float absorption, float yRot, float xRot, List<MobEffectInstance> effects) {}

    private record RewindTarget(TimePoint point, int endTick) {}

    private static final class ActiveQuake {
        final double x;
        final double y;
        final double z;
        final float damage;
        final int endTick;
        int nextDamageTick;

        ActiveQuake(double x, double y, double z, float damage, int endTick, int nextDamageTick) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.damage = damage;
            this.endTick = endTick;
            this.nextDamageTick = nextDamageTick;
        }
    }

    private static final class ActiveBarrage {
        final UUID target;
        final float damage;
        int shellsLeft;
        int nextShellTick;

        ActiveBarrage(UUID target, float damage, int shellsLeft, int nextShellTick) {
            this.target = target;
            this.damage = damage;
            this.shellsLeft = shellsLeft;
            this.nextShellTick = nextShellTick;
        }
    }

    private static final class ActiveMusou {
        final UUID target;
        final UUID pike;
        final int startTick;
        final int endTick;
        int nextTimeFlip;
        boolean locked;
        double holdX;
        double holdY;
        double holdZ;

        ActiveMusou(UUID target, UUID pike, int startTick, int endTick, int nextTimeFlip) {
            this.target = target;
            this.pike = pike;
            this.startTick = startTick;
            this.endTick = endTick;
            this.nextTimeFlip = nextTimeFlip;
        }
    }

    private static final class ActiveGolemVow {
        final UUID target;
        double x;
        double y;
        double z;
        final float damage;
        final boolean golemHeart;
        final int startTick;
        final int endTick;
        int nextBlinkTick;

        ActiveGolemVow(UUID target, double x, double y, double z, float damage, boolean golemHeart, int startTick, int endTick, int nextBlinkTick) {
            this.target = target;
            this.x = x;
            this.y = y;
            this.z = z;
            this.damage = damage;
            this.golemHeart = golemHeart;
            this.startTick = startTick;
            this.endTick = endTick;
            this.nextBlinkTick = nextBlinkTick;
        }
    }

    private static final class ActiveFireworkShow {
        final UUID target;
        final float damage;
        int shellsLeft;
        int nextShellTick;
        final int endTick;

        ActiveFireworkShow(UUID target, float damage, int shellsLeft, int nextShellTick, int endTick) {
            this.target = target;
            this.damage = damage;
            this.shellsLeft = shellsLeft;
            this.nextShellTick = nextShellTick;
            this.endTick = endTick;
        }
    }

    private static final class ActiveConstellation {
        final List<UUID> targets;
        int expireTick;
        boolean linked;

        ActiveConstellation(List<UUID> targets, int expireTick, boolean linked) {
            this.targets = targets;
            this.expireTick = expireTick;
            this.linked = linked;
        }
    }

    private static final class ActiveArrowDomain {
        final Vec3 center;
        final int endTick;

        ActiveArrowDomain(Vec3 center, int endTick) {
            this.center = center;
            this.endTick = endTick;
        }
    }

    private static final class ActiveArrowCloud {
        final double x;
        final double y;
        final double z;
        final double dx;
        final double dz;
        final int startTick;
        final int endTick;
        final List<CloudBlockOffset> offsets;
        final List<FakeFloorBlock> blocks = new ArrayList<>();
        int nextRenderTick;
        int nextRainTick;
        int nextSoundTick;
        boolean stormStarted;
        double lastX;
        double lastY;
        double lastZ;

        ActiveArrowCloud(double x, double y, double z, double dx, double dz, int startTick, int endTick, List<CloudBlockOffset> offsets) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.dx = dx;
            this.dz = dz;
            this.startTick = startTick;
            this.endTick = endTick;
            this.offsets = offsets;
            this.nextRenderTick = startTick;
            this.nextRainTick = startTick + 80;
            this.nextSoundTick = startTick + 20;
            this.lastX = x;
            this.lastY = y;
            this.lastZ = z;
        }
    }

    private record CloudBlockOffset(int dx, int dy, int dz, BlockState state) {}

    private static final class ActiveHeavenlyPin {
        final UUID target;
        final float damage;
        int nextStrikeTick;

        ActiveHeavenlyPin(UUID target, float damage, int startTick) {
            this.target = target;
            this.damage = damage;
            this.nextStrikeTick = startTick + 4;
        }
    }

    private static final class ActiveKingbreakerDuel {
        final UUID target;
        final double x;
        final double y;
        final double z;
        final int endTick;

        ActiveKingbreakerDuel(UUID target, double x, double y, double z, int endTick) {
            this.target = target;
            this.x = x;
            this.y = y;
            this.z = z;
            this.endTick = endTick;
        }
    }

    private static final class ActiveThornedRose {
        final Vec3 origin;
        final Vec3 left;
        final Vec3 apex;
        final Vec3 right;
        final float damage;
        final int endTick;
        int phase;
        int nextSlashTick;

        ActiveThornedRose(Vec3 origin, Vec3 left, Vec3 apex, Vec3 right, float damage, int endTick) {
            this.origin = origin;
            this.left = left;
            this.apex = apex;
            this.right = right;
            this.damage = damage;
            this.endTick = endTick;
            this.phase = 0;
            this.nextSlashTick = 0;
        }
    }

    private static final class ActiveShadowTheatre {
        final double x;
        final double y;
        final double z;
        final int endTick;
        final List<UUID> clones;

        ActiveShadowTheatre(double x, double y, double z, int endTick, List<UUID> clones) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.endTick = endTick;
            this.clones = clones;
        }
    }

    private static final class ActivePirateGraveyard {
        final double x;
        final double y;
        final double z;
        final double dx;
        final double dz;
        final int startTick;
        final int endTick;
        final List<FakeFloorBlock> blocks = new ArrayList<>();
        final List<PirateSoulData> souls = new ArrayList<>();
        int nextSummonTick;
        int nextCannonTick;
        int nextAmbienceTick;
        int nextRefreshTick;
        int nextFadeTick;
        int nextCurseTick;
        int captainsSpawned;
        int giantsSpawned;
        boolean shipBuilt;

        ActivePirateGraveyard(double x, double y, double z, double dx, double dz, int startTick, int endTick) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.dx = dx;
            this.dz = dz;
            this.startTick = startTick;
            this.endTick = endTick;
            this.nextSummonTick = startTick + 20;
            this.nextCannonTick = startTick + 220;
            this.nextAmbienceTick = startTick + 20;
            this.nextRefreshTick = startTick + 80;
            this.nextFadeTick = endTick - 60;
            this.nextCurseTick = startTick + 20;
        }
    }

    private static final class PirateSoulData {
        final UUID id;
        final boolean bow;
        final int role;
        final UUID leader;
        int nextAttackTick;
        int nextStompTick;

        PirateSoulData(UUID id, boolean bow, int nextAttackTick) {
            this(id, bow, bow ? 1 : 0, null, nextAttackTick);
        }

        PirateSoulData(UUID id, boolean bow, int role, UUID leader, int nextAttackTick) {
            this.id = id;
            this.bow = bow;
            this.role = role;
            this.leader = leader;
            this.nextAttackTick = nextAttackTick;
            this.nextStompTick = nextAttackTick + 10;
        }
    }

    private static final class ActiveFireTrail {
        final double x;
        final double y;
        final double z;
        final int endTick;
        int nextDamageTick;

        ActiveFireTrail(double x, double y, double z, int endTick, int nextDamageTick) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.endTick = endTick;
            this.nextDamageTick = nextDamageTick;
        }
    }

    private static final class ActiveTimeFreeze {
        final int endTick;
        final Set<UUID> affected = new HashSet<>();
        final Map<UUID, Float> damage = new HashMap<>();

        ActiveTimeFreeze(int endTick) {
            this.endTick = endTick;
        }
    }

    private static final class ActiveIceField {
        final double x;
        final double y;
        final double z;
        final int endTick;
        final Set<UUID> frozen = new HashSet<>();
        final List<BlockPos> fakeFloor = new ArrayList<>();
        int nextPulseTick;
        int nextFloorRefreshTick;

        ActiveIceField(double x, double y, double z, int endTick) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.endTick = endTick;
            this.nextPulseTick = 0;
            this.nextFloorRefreshTick = 0;
        }
    }

    private static final class ActiveHellField {
        final double x;
        final double y;
        final double z;
        final int endTick;
        final List<FakeFloorBlock> fakeFloor = new ArrayList<>();
        int nextEruptionTick;
        int nextFloorRefreshTick;

        ActiveHellField(double x, double y, double z, int endTick) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.endTick = endTick;
            this.nextEruptionTick = 0;
            this.nextFloorRefreshTick = 0;
        }
    }

    private static final class ActiveFrostMonarch {
        final int endTick;

        ActiveFrostMonarch(int endTick) {
            this.endTick = endTick;
        }
    }

    private static final class ActiveRoyalFormation {
        UUID target;
        final float arrowDamage;
        final int endTick;
        final List<UUID> archers = new ArrayList<>();
        int nextVolleyTick;

        ActiveRoyalFormation(UUID target, float arrowDamage, int endTick, int nextVolleyTick) {
            this.target = target;
            this.arrowDamage = arrowDamage;
            this.endTick = endTick;
            this.nextVolleyTick = nextVolleyTick;
        }
    }

    private static final class ActiveCastleRook {
        final double x;
        final double y;
        final double z;
        final double dx;
        final double dz;
        final boolean golemHeart;
        final boolean emperor;
        final int maxSteps;
        final float damage;
        final List<FakeFloorBlock> current = new ArrayList<>();
        final List<FakeFloorBlock> trail = new ArrayList<>();
        final Set<BlockPos> trailSeen = new HashSet<>();
        int step = 0;
        int nextMoveTick;

        ActiveCastleRook(double x, double y, double z, double dx, double dz, boolean golemHeart, boolean emperor, int maxSteps, float damage, int startTick) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.dx = dx;
            this.dz = dz;
            this.golemHeart = golemHeart;
            this.emperor = emperor;
            this.maxSteps = maxSteps;
            this.damage = damage;
            this.nextMoveTick = startTick;
        }
    }

    private static final class ActiveWarBanner {
        final double x;
        final double y;
        final double z;
        final int endTick;
        final boolean rallyLink;
        final List<FakeFloorBlock> blocks = new ArrayList<>();
        int nextPulseTick;
        int nextRefreshTick;
        int nextSoundTick;

        ActiveWarBanner(double x, double y, double z, int endTick, boolean rallyLink) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.endTick = endTick;
            this.rallyLink = rallyLink;
            this.nextPulseTick = 0;
            this.nextRefreshTick = 0;
            this.nextSoundTick = 0;
        }
    }

    private static final class ActivePhoenixMaster {
        UUID target;
        final Vec3 perch;
        final float damage;
        final int startTick;
        final int endTick;
        final List<CloudBlockOffset> offsets;
        final List<FakeFloorBlock> currentBlocks = new ArrayList<>();
        int nextRenderTick;
        int nextSoundTick;
        Vec3 lastCenter;

        ActivePhoenixMaster(UUID target, Vec3 perch, float damage, int startTick, int endTick, List<CloudBlockOffset> offsets) {
            this.target = target;
            this.perch = perch;
            this.damage = damage;
            this.startTick = startTick;
            this.endTick = endTick;
            this.offsets = offsets;
            this.nextRenderTick = startTick;
            this.nextSoundTick = startTick + 8;
        }
    }

    private static final class ActiveDireWolf {
        UUID target;
        final Vec3 perch;
        final float damage;
        final int startTick;
        final int endTick;
        final List<CloudBlockOffset> offsets;
        final List<FakeFloorBlock> currentBlocks = new ArrayList<>();
        int nextRenderTick;
        int nextSoundTick;
        Vec3 lastCenter;

        ActiveDireWolf(UUID target, Vec3 perch, float damage, int startTick, int endTick, List<CloudBlockOffset> offsets) {
            this.target = target;
            this.perch = perch;
            this.damage = damage;
            this.startTick = startTick;
            this.endTick = endTick;
            this.offsets = offsets;
            this.nextRenderTick = startTick;
            this.nextSoundTick = startTick + 8;
        }
    }

    private static final class ActiveElementalAvatar {
        UUID target;
        final String title;
        final String style;
        final Vec3 anchor;
        final Vec3 perch;
        final float damage;
        final int startTick;
        final int endTick;
        final List<CloudBlockOffset> offsets;
        final List<FakeFloorBlock> currentBlocks = new ArrayList<>();
        int nextRenderTick;
        int nextSoundTick;
        Vec3 lastCenter;

        ActiveElementalAvatar(UUID target, String title, String style, Vec3 anchor, Vec3 perch, float damage, int startTick, int endTick, List<CloudBlockOffset> offsets) {
            this.target = target;
            this.title = title;
            this.style = style;
            this.anchor = anchor;
            this.perch = perch;
            this.damage = damage;
            this.startTick = startTick;
            this.endTick = endTick;
            this.offsets = offsets;
            this.nextRenderTick = startTick;
            this.nextSoundTick = startTick + 8;
        }
    }

    private static final class ActiveGrimoireAegis {
        final int startTick;
        final int endTick;
        final List<FakeFloorBlock> currentBlocks = new ArrayList<>();
        int nextBlastTick;

        ActiveGrimoireAegis(int startTick, int endTick) {
            this.startTick = startTick;
            this.endTick = endTick;
            this.nextBlastTick = startTick + 10;
        }
    }

    private static final class ActiveGrandArchivum {
        final double x;
        final double y;
        final double z;
        final int endTick;
        final List<FakeFloorBlock> decorations;
        int nextRefreshTick;
        int nextSoundTick;

        ActiveGrandArchivum(double x, double y, double z, int endTick, List<FakeFloorBlock> decorations) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.endTick = endTick;
            this.decorations = decorations;
            this.nextRefreshTick = 0;
            this.nextSoundTick = 0;
        }
    }

    private static final class SummonedFighterData {
        final UUID id;
        final int role;
        final double originX;
        final double originY;
        final double originZ;
        final int endTick;
        int nextAttackTick;
        int nextStompTick;
        int nextBlinkTick;

        SummonedFighterData(UUID id, int role, double originX, double originY, double originZ, int endTick, int nextAttackTick) {
            this.id = id;
            this.role = role;
            this.originX = originX;
            this.originY = originY;
            this.originZ = originZ;
            this.endTick = endTick;
            this.nextAttackTick = nextAttackTick;
            this.nextStompTick = nextAttackTick + 8;
            this.nextBlinkTick = nextAttackTick + 8;
        }
    }

    private static final class ActiveFakeFloor {
        final double x;
        final double y;
        final double z;
        final int fadeStartTick;
        final int endTick;
        final List<FakeFloorBlock> blocks;
        int nextFadeTick;
        int nextRefreshTick;

        ActiveFakeFloor(double x, double y, double z, int fadeStartTick, int endTick, List<FakeFloorBlock> blocks) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.fadeStartTick = fadeStartTick;
            this.endTick = endTick;
            this.blocks = blocks;
            this.nextFadeTick = fadeStartTick;
            this.nextRefreshTick = 0;
        }
    }

    private record FakeFloorBlock(BlockPos pos, BlockState state) {}

    private static final class KillAllChain {
        UUID target;
        final float damage;
        final int maxTargets;
        final boolean timeStopStyle;
        final Set<UUID> hit = new HashSet<>();
        int phase;
        int phaseEnd;
        int count;

        KillAllChain(UUID target, float damage, int phaseEnd, int maxTargets, boolean timeStopStyle) {
            this.target = target;
            this.damage = damage;
            this.phaseEnd = phaseEnd;
            this.maxTargets = maxTargets;
            this.timeStopStyle = timeStopStyle;
        }
    }
}

