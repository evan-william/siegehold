package com.rabpitz.classskilltree.server;

import com.rabpitz.classskilltree.ClassSkillTree;
import com.talhanation.recruits.entities.AbstractRecruitEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

@Mod.EventBusSubscriber(modid = ClassSkillTree.MOD_ID)
public final class CombatEchoes {
    private static final String ECHO = "PveNecromancerEcho";
    private static final String SPEC = "necromancer";
    private static final int CORPSE_TICKS = 600;
    private static final int FULL_CORPSE_COUNT = 12;
    private static final int[] PASSIVE_MIN = {3, 5, 7, 9, 12};
    private static final int[] PASSIVE_MAX = {50, 65, 70, 80, 100};
    private static final int[] GRAVE_COUNT = {12, 14, 16, 20};
    private static final UUID REGISTER = UUID.fromString("9f525355-c91a-49a1-9144-49a285350ebf");
    private static final UUID MARCH = UUID.fromString("6dcac9c6-adb5-4402-9689-f3d07b05fc8f");
    private static final ResourceLocation SPELL_POWER = new ResourceLocation("irons_spellbooks", "spell_power");
    private static final EquipmentSlot[] GEAR = {EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET,
            EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND};

    private static final Map<ServerLevel, Arena> ARENAS = new HashMap<>();
    private static final Set<UUID> SPAWNING = new HashSet<>();
    private static final TargetingConditions ENEMIES = TargetingConditions.forCombat().range(24)
            .ignoreLineOfSight().selector(SiegeClassSkills::enemy);

    private CombatEchoes() {}

    static boolean isEcho(LivingEntity entity) { return entity.getTags().contains(ECHO); }

    private static boolean necromancer(ServerPlayer player) {
        return player.isAlive() && !player.isSpectator() && SPEC.equals(SiegeSpecializations.specialization(player))
                && SiegeSpecializations.rank(player) > 0;
    }

    static Vec3 gravePoint(ServerPlayer player, Vec3 aim) {
        Arena arena = ARENAS.get(player.serverLevel());
        if (arena == null) return null;
        Corpse best = null;
        double distance = 9;
        long now = player.serverLevel().getGameTime();
        for (Corpse corpse : arena.corpses) {
            if (corpse.expires <= now || !graveEligible(player, corpse)
                    || !player.serverLevel().hasChunkAt(BlockPos.containing(corpse.point))) continue;
            double next = corpse.point.distanceToSqr(aim);
            if (next > distance) continue;
            best = corpse;
            distance = next;
        }
        return best == null ? null : best.point;
    }

    private static boolean graveEligible(ServerPlayer player, Corpse body) {
        return !body.hostile && (player.getUUID().equals(body.owner)
                || body.owner == null && body.defender && !SiegeClassSkills.attackerTeam(player));
    }

    static boolean hasEchoes(ServerPlayer player) {
        Arena arena = ARENAS.get(player.serverLevel());
        return arena != null && arena.echoes.values().stream()
                .anyMatch(echo -> echo.owner.equals(player.getUUID()) && echo.recruit.isAlive());
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void death(LivingDeathEvent event) {
        if (isEcho(event.getEntity()) && event.getEntity().level() instanceof ServerLevel level) {
            event.setCanceled(true);
            Arena arena = ARENAS.get(level);
            Echo echo = arena == null ? null : arena.echoes.remove(event.getEntity().getUUID());
            if (echo != null) discard(echo);
            else {
                clearGear(event.getEntity());
                event.getEntity().discard();
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void rememberDeath(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof AbstractRecruitEntity recruit) || isEcho(recruit)
                || !(recruit.level() instanceof ServerLevel level)) return;
        if (level.players().stream().noneMatch(player -> necromancer(player) && player.distanceToSqr(recruit) <= 48 * 48))
            return;
        List<ItemStack> gear = new ArrayList<>(GEAR.length);
        for (EquipmentSlot slot : GEAR) {
            ItemStack original = recruit.getItemBySlot(slot);
            ItemStack copy = original.copy();
            if (!copy.isEmpty()) copy.setCount(1);
            gear.add(copy);
        }
        boolean defender = recruit.getTags().contains("PVEDefender")
                || recruit.getTeam() != null && "Defender".equals(recruit.getTeam().getName());
        var arena = ARENAS.computeIfAbsent(level, unused -> new Arena());
        if (recruit.getTags().contains(CreatureCombat.SUMMON)) return;
        arena.corpses.addLast(new Corpse(recruit.position(), level.getGameTime() + CORPSE_TICKS, recruit.getType(),
                recruit.getOwnerUUID(), defender, SiegeClassSkills.enemy(recruit), gear, recruit.getMaxHealth()));
    }

    static void grave(ServerPlayer player, Vec3 point, int cast, long end, int upgrade) {
        raise(player, point, cast, end, GRAVE_COUNT[upgrade], false);
    }

    static void march(ServerPlayer player, Vec3 point, int cast, long end, int upgrade) {
        Arena arena = ARENAS.computeIfAbsent(player.serverLevel(), unused -> new Arena());
        March march = new March(player.getUUID(), point, cast, end, .1F * (upgrade + 1));
        arena.marches.put(cast, march);
        pulseMarch(player, march, true);
        NecromancerAtmosphere.update(player.getServer(), ARENAS);
    }

    private static void pulseMarch(ServerPlayer owner, March march, boolean thunder) {
        raise(owner, march.point, march.cast, march.end, Integer.MAX_VALUE, true);
        ServerLevel level = owner.serverLevel();
        if (thunder) {
            level.playSound(null, BlockPos.containing(march.point), SoundEvents.LIGHTNING_BOLT_THUNDER,
                    SoundSource.WEATHER, .65F, .92F);
            CombatAbilities.evolutionCue(level, march.point, owner.getYRot(), 6,
                    com.rabpitz.classskilltree.data.CombatChoreography.Motif.JUDGMENT_BOLT,
                    com.rabpitz.classskilltree.data.CombatAbilityCatalog.Tone.SILVER, 12,
                    com.rabpitz.classskilltree.network.CombatPackets.Motion.FALL, 0);
        }
        for (LivingEntity enemy : level.getEntitiesOfClass(LivingEntity.class, area(march.point, 15),
                entity -> entity.isAlive() && SiegeClassSkills.enemy(entity) && SiegeClassSkills.undead(entity))) {
            enemy.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 20, 1, true, true), owner);
            enemy.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 20, 0, true, true), owner);
        }
    }

    private static void raise(ServerPlayer owner, Vec3 point, int cast, long end, int limit, boolean march) {
        ServerLevel level = owner.serverLevel();
        Arena arena = ARENAS.get(level);
        if (arena == null) return;
        AABB area = area(point, march ? 15 : 1.5);
        long now = level.getGameTime();
        var iterator = arena.corpses.descendingIterator();
        int raised = 0;
        while (iterator.hasNext() && raised < limit) {
            Corpse body = iterator.next();
            if (body.expires <= now || !area.contains(body.point) || !march && !graveEligible(owner, body)
                    || !level.hasChunkAt(BlockPos.containing(body.point))) continue;
            if (!(body.type.create(level) instanceof AbstractRecruitEntity recruit)) continue;
            recruit.moveTo(body.point.x, body.point.y, body.point.z, owner.getYRot(), 0);
            if (level.getBlockCollisions(recruit, recruit.getBoundingBox()).iterator().hasNext()) {
                recruit.moveTo(body.point.x, body.point.y + 1, body.point.z, owner.getYRot(), 0);
                if (level.getBlockCollisions(recruit, recruit.getBoundingBox()).iterator().hasNext()) continue;
            }
            recruit.addTag(ECHO);
            recruit.setIsOwned(true);
            recruit.setOwnerUUID(Optional.of(owner.getUUID()));
            recruit.setAggroState(1);
            recruit.setFollowState(0);
            recruit.setListen(false);
            recruit.setHunger(100F);
            recruit.setCanPickUpLoot(false);
            recruit.getInventory().clearContent();
            for (int i = 0; i < GEAR.length; i++) recruit.setItemSlot(GEAR[i], body.gear.get(i));
            recruit.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
            recruit.addTag("creature_necropuppet");
            boolean ranged = recruit.getMainHandItem().getItem() instanceof net.minecraft.world.item.ProjectileWeaponItem;
            recruit.setShouldRanged(ranged);
            if (ranged) recruit.getInventory().addItem(new ItemStack(Items.ARROW, 32));
            var health = recruit.getAttribute(Attributes.MAX_HEALTH);
            if (health != null) health.setBaseValue(body.health);
            recruit.setHealth(recruit.getMaxHealth());
            PlayerTeam team = owner.getTeam() instanceof PlayerTeam owned
                    ? owned : level.getScoreboard().getPlayerTeam("Defender");
            UUID id = recruit.getUUID();
            SPAWNING.add(id);
            try {
                if (!level.addFreshEntity(recruit)) continue;
                CreatureCombat.display(recruit, 17, false);
            } finally {
                SPAWNING.remove(id);
            }
            if (team != null) level.getScoreboard().addPlayerToTeam(recruit.getScoreboardName(), team);
            arena.echoes.put(id, new Echo(owner.getUUID(), recruit, cast, end, point));
            iterator.remove();
            aura(level, recruit.position());
            raised++;
        }
        if (raised > 0) owner.displayClientMessage(Component.literal("Recruit echoes raised: " + raised), true);
    }

    static void order(ServerPlayer owner, Vec3 point, long end) {
        Arena arena = ARENAS.get(owner.serverLevel());
        if (arena == null) return;
        int index = 0;
        for (Echo echo : arena.echoes.values()) {
            if (!echo.owner.equals(owner.getUUID())) continue;
            int ring = index / 8 + 1;
            double angle = index++ * Math.PI * .764;
            echo.command = point.add(Math.cos(angle) * 1.5 * ring, 0, Math.sin(angle) * 1.5 * ring);
            echo.orderEnds = end;
            echo.recruit.setTarget(null);
            echo.recruit.getNavigation().stop();
        }
        aura(owner.serverLevel(), point);
    }

    @SubscribeEvent
    public static void joined(EntityJoinLevelEvent event) {
        if (event.getLevel() instanceof ServerLevel && event.getEntity() instanceof LivingEntity entity
                && isEcho(entity) && !SPAWNING.contains(entity.getUUID())) {
            clearGear(entity);
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public static void unloaded(EntityLeaveLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !(event.getEntity() instanceof AbstractRecruitEntity recruit)
                || !isEcho(recruit)) return;
        Arena arena = ARENAS.get(level);
        if (arena != null) arena.echoes.remove(recruit.getUUID());
        clearGear(recruit);
        if (recruit.getTeam() instanceof PlayerTeam team)
            level.getScoreboard().removePlayerFromTeam(recruit.getScoreboardName(), team);
    }

    @SubscribeEvent
    public static void interact(PlayerInteractEvent.EntityInteract event) {
        if (event.getTarget() instanceof AbstractRecruitEntity recruit && isEcho(recruit)) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void interactSpecific(PlayerInteractEvent.EntityInteractSpecific event) {
        if (event.getTarget() instanceof AbstractRecruitEntity recruit && isEcho(recruit)) event.setCanceled(true);
    }

    @SubscribeEvent
    public static void target(LivingChangeTargetEvent event) {
        if (isEcho(event.getEntity()) && event.getNewTarget() != null && !SiegeClassSkills.enemy(event.getNewTarget()))
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void hurt(LivingHurtEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)) return;
        if (event.getSource().getEntity() instanceof AbstractRecruitEntity recruit && isEcho(recruit)) {
            if (!SiegeClassSkills.enemy(event.getEntity())) {
                event.setCanceled(true);
                return;
            }
            Echo source = echo(level, recruit);
            if (source != null && event.getSource().is(net.minecraft.tags.DamageTypeTags.IS_PROJECTILE))
                event.setAmount(event.getAmount() * (1 + source.empowered));
        }
        if (isEcho(event.getEntity())) {
            Echo target = echo(level, event.getEntity());
            if (target != null) event.setAmount(event.getAmount() * (1 - target.empowered));
        }
    }

    private static Echo echo(ServerLevel level, LivingEntity recruit) {
        Arena arena = ARENAS.get(level);
        return arena == null ? null : arena.echoes.get(recruit.getUUID());
    }

    @SubscribeEvent
    public static void tick(TickEvent.LevelTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.level instanceof ServerLevel level)) return;
        long now = level.getGameTime();
        if (now % 10 != 0) return;
        Arena arena = ARENAS.get(level);
        if (arena != null) {
            while (!arena.corpses.isEmpty() && arena.corpses.peekFirst().expires <= now) arena.corpses.removeFirst();
            if (now % 20 == 0) {
                for (March march : arena.marches.values()) {
                    ServerPlayer owner = owner(level, march.owner);
                    if (owner != null && now < march.end) pulseMarch(owner, march, now % 100 == 0);
                }
            }
            var iterator = arena.echoes.values().iterator();
            List<Echo> expired = new ArrayList<>();
            while (iterator.hasNext()) {
                Echo echo = iterator.next();
                ServerPlayer owner = owner(level, echo.owner);
                if (owner == null || !echo.recruit.isAlive() || now >= echo.end) {
                    iterator.remove();
                    expired.add(echo);
                } else {
                    drive(level, arena, echo, now);
                }
            }
            expired.forEach(CombatEchoes::discard);
        }
        if (now % 20 == 0) {
            for (ServerPlayer player : level.players()) refreshPassive(player, arena, now);
        }
        if (arena != null && arena.corpses.isEmpty() && arena.echoes.isEmpty() && arena.marches.isEmpty()) ARENAS.remove(level);
    }

    private static ServerPlayer owner(ServerLevel level, UUID id) {
        ServerPlayer player = level.getServer().getPlayerList().getPlayer(id);
        return player != null && player.serverLevel() == level && necromancer(player) ? player : null;
    }

    private static void drive(ServerLevel level, Arena arena, Echo echo, long now) {
        var recruit = echo.recruit;
        Vec3 center = now < echo.orderEnds ? echo.command : echo.anchor;
        float power = 0;
        for (March march : arena.marches.values()) {
            if (march.owner.equals(echo.owner) && now < march.end
                    && (echo.cast == march.cast || area(march.point, 15).contains(recruit.position())))
                power = Math.max(power, march.power);
        }
        if (power != echo.empowered) {
            echo.empowered = power;
            modifier(recruit, Attributes.ATTACK_DAMAGE, MARCH, "March of the Unquiet", power);
            modifier(recruit, Attributes.MOVEMENT_SPEED, MARCH, "March of the Unquiet", power);
        }
        LivingEntity enemy = recruit.getTarget();
        AABB bounds = area(center, 10);
        if (enemy == null || !enemy.isAlive() || !bounds.contains(enemy.position()) || !SiegeClassSkills.enemy(enemy)) {
            enemy = level.getNearestEntity(LivingEntity.class, ENEMIES, recruit, recruit.getX(), recruit.getY(),
                    recruit.getZ(), bounds);
            recruit.setTarget(enemy);
        }
        if (enemy == null && recruit.distanceToSqr(center) > 4)
            recruit.getNavigation().moveTo(center.x, center.y, center.z, 1.05);
    }

    private static void refreshPassive(ServerPlayer player, Arena arena, long now) {
        int count = 0;
        boolean eligible = necromancer(player);
        if (eligible && arena != null) {
            AABB bounds = area(player.position(), 15);
            for (Corpse corpse : arena.corpses) {
                if (corpse.expires > now && bounds.contains(corpse.point) && ++count >= FULL_CORPSE_COUNT) break;
            }
        }
        int stage = eligible ? SiegeSpecializations.necromancerPassiveUpgrade(player) : 0;
        int percent = passiveBonus(stage, count);
        var armor = player.getAttribute(Attributes.ARMOR);
        var current = armor == null ? null : armor.getModifier(REGISTER);
        double bonus = percent / 100.0;
        if (current == null && percent == 0 || current != null && current.getAmount() == bonus) return;
        modifier(player, Attributes.ARMOR, REGISTER, "Funeral Register", bonus);
        modifier(player, Attributes.ARMOR_TOUGHNESS, REGISTER, "Funeral Register", bonus);
        modifier(player, Attributes.ATTACK_DAMAGE, REGISTER, "Funeral Register", bonus);
        modifier(player, Attributes.MOVEMENT_SPEED, REGISTER, "Funeral Register", bonus);
        modifier(player, ForgeRegistries.ATTRIBUTES.getValue(SPELL_POWER), REGISTER, "Funeral Register", bonus);
        if (eligible) player.displayClientMessage(Component.literal("Funeral Register | " + count + " fallen | +" + percent + "%"), true);
    }

    private static int passiveBonus(int stage, int count) {
        if (count == 0) return 0;
        return PASSIVE_MIN[stage] + (PASSIVE_MAX[stage] - PASSIVE_MIN[stage])
                * (Math.min(count, FULL_CORPSE_COUNT) - 1) / (FULL_CORPSE_COUNT - 1);
    }

    private static void modifier(LivingEntity entity, Attribute attribute, UUID id, String name, double value) {
        if (attribute == null) return;
        var instance = entity.getAttribute(attribute);
        if (instance == null) return;
        instance.removeModifier(id);
        if (value > 0) instance.addTransientModifier(new AttributeModifier(id, name, value,
                AttributeModifier.Operation.MULTIPLY_TOTAL));
    }

    static void finish(int cast, ServerLevel level) {
        Arena arena = ARENAS.get(level);
        if (arena == null) return;
        if (arena.marches.remove(cast) != null) NecromancerAtmosphere.update(level.getServer(), ARENAS);
        List<Echo> expired = new ArrayList<>();
        arena.echoes.values().removeIf(echo -> {
            if (echo.cast != cast) return false;
            expired.add(echo);
            return true;
        });
        expired.forEach(CombatEchoes::discard);
    }

    @SubscribeEvent
    public static void enter(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) NecromancerAtmosphere.send(player, ARENAS);
    }

    @SubscribeEvent
    public static void dimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) NecromancerAtmosphere.send(player, ARENAS);
    }

    @SubscribeEvent
    public static void onServerStop(ServerStoppedEvent event) {
        ARENAS.clear();
        SPAWNING.clear();
    }

    private static void discard(Echo echo) {
        var recruit = echo.recruit;
        if (recruit.level() instanceof ServerLevel level) aura(level, recruit.position());
        clearGear(recruit);
        recruit.discard();
    }

    private static void clearGear(LivingEntity entity) {
        for (EquipmentSlot slot : EquipmentSlot.values()) entity.setItemSlot(slot, ItemStack.EMPTY);
        if (entity instanceof AbstractRecruitEntity recruit) recruit.getInventory().clearContent();
    }

    private static void aura(ServerLevel level, Vec3 point) {
        level.sendParticles(ParticleTypes.ASH, point.x, point.y + .8, point.z, 8, .25, .5, .25, .015);
        Arena arena=ARENAS.get(level);
        if (arena==null || level.players().isEmpty()) return;
        long now=level.getGameTime();
        if (arena.dustTick!=now) {
            arena.dustTick=now;
            arena.dustCount=0;
        }
        if (arena.dustCount++<4) CombatAbilities.evolutionCue(level,point,0,1.65F,
                com.rabpitz.classskilltree.data.CombatChoreography.Motif.GRAVE_DUST,
                com.rabpitz.classskilltree.data.CombatAbilityCatalog.Tone.SILVER,22,
                com.rabpitz.classskilltree.network.CombatPackets.Motion.WAVE,0);
    }

    private static AABB area(Vec3 point, double half) {
        return new AABB(point, point).inflate(half, 12, half);
    }

    static int audit(net.minecraft.commands.CommandSourceStack source) {
        var level = source.getServer().overworld();
        var type = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("recruits", "recruit"));
        if (type == null || ARENAS.containsKey(level)) {
            source.sendFailure(Component.literal("Necromancer audit requires the Recruit type and an idle arena."));
            return 0;
        }
        var profile = new com.mojang.authlib.GameProfile(UUID.randomUUID(), "PveNecroAudit");
        var owner = net.minecraftforge.common.util.FakePlayerFactory.get(level, profile);
        BlockPos spawn = level.getSharedSpawnPos();
        level.getChunkAt(spawn);
        BlockPos surface = level.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spawn);
        Vec3 point = Vec3.atBottomCenterOf(surface).add(0, 1, 0);
        var arena = new Arena();
        ARENAS.put(level, arena);
        var gear = List.of(ItemStack.EMPTY, ItemStack.EMPTY, ItemStack.EMPTY, new ItemStack(Items.IRON_SWORD), ItemStack.EMPTY);
        long now = level.getGameTime();
        for (int i = 0; i < 21; i++) arena.corpses.add(new Corpse(point, now + CORPSE_TICKS, type, owner.getUUID(), false, false, gear, 20));
        arena.corpses.add(new Corpse(point, now + CORPSE_TICKS, type, UUID.randomUUID(), false, true, gear, 20));
        long originalDay = level.getDayTime();
        boolean originalRain = level.getServer().getWorldData().overworldData().isRaining();
        try {
            for (int stage = 0; stage < PASSIVE_MIN.length; stage++) {
                if (passiveBonus(stage, 0) != 0 || passiveBonus(stage, 1) != PASSIVE_MIN[stage]
                        || passiveBonus(stage, FULL_CORPSE_COUNT) != PASSIVE_MAX[stage]
                        || passiveBonus(stage, 70) != PASSIVE_MAX[stage])
                    throw new IllegalStateException("Passive milestone failed: " + stage);
            }
            grave(owner, point, -100, now + 500, 3);
            if (arena.echoes.size() != 20 || arena.corpses.size() != 2
                    || arena.echoes.values().stream().anyMatch(echo ->
                    !owner.getUUID().equals(echo.recruit.getOwnerUUID())
                            || !echo.recruit.getItemBySlot(EquipmentSlot.HEAD).isEmpty()
                            || !echo.recruit.getTags().contains("creature_necropuppet")
                            || !echo.recruit.getMainHandItem().is(Items.IRON_SWORD) || echo.recruit.getState() == 3))
                throw new IllegalStateException("Grave ownership, cap, or equipment failed: " + arena.echoes.size());
            var retired = List.copyOf(arena.echoes.values());
            retired.get(0).recruit.kill();
            if (arena.echoes.size() != 19 || !retired.get(0).recruit.getInventory().isEmpty())
                throw new IllegalStateException("Lethal damage did not clean up the revive.");
            finish(-100, level);
            if (!arena.echoes.isEmpty() || retired.stream().anyMatch(echo ->
                    !echo.recruit.isRemoved() || !echo.recruit.getInventory().isEmpty()))
                throw new IllegalStateException("Grave timeout did not clear equipment and entities.");

            march(owner, point, -101, now + 500, 3);
            if (arena.echoes.size() != 2 || !arena.corpses.isEmpty()
                    || arena.echoes.values().stream().anyMatch(echo ->
                    !owner.getUUID().equals(echo.recruit.getOwnerUUID())
                            || !echo.recruit.getItemBySlot(EquipmentSlot.HEAD).isEmpty()
                            || !echo.recruit.getTags().contains("creature_necropuppet")))
                throw new IllegalStateException("March failed to raise both factions.");
            if (Math.floorMod(level.getDayTime(), 24000L) != 18000
                    || !level.getServer().getWorldData().overworldData().isThundering())
                throw new IllegalStateException("March did not set night and thunder.");
            arena.corpses.add(new Corpse(point, now + CORPSE_TICKS, type, null, false, true, gear, 20));
            pulseMarch(owner, arena.marches.get(-101), false);
            order(owner, point.add(2, 0, 0), now + 140);
            for (Echo echo : arena.echoes.values()) drive(level, arena, echo, now);
            if (arena.echoes.size() != 3 || arena.echoes.values().stream()
                    .anyMatch(echo -> echo.command == null || Math.abs(echo.empowered - .4F) > .001F))
                throw new IllegalStateException("March reinforcement, orders, or empowerment failed.");
            finish(-101, level);
            if (!arena.echoes.isEmpty() || level.getDayTime() != originalDay
                    || level.getServer().getWorldData().overworldData().isRaining() != originalRain)
                throw new IllegalStateException("March cleanup did not restore the world.");
            source.sendSuccess(() -> Component.literal("Necromancer audit passed: 5 passive levels, 20 Native Recruit echoes, lethal/expiry cleanup, enemy revives, orders, empowerment, and weather restoration."), false);
            return 1;
        } catch (RuntimeException problem) {
            source.sendFailure(Component.literal("Necromancer audit failed: " + problem.getMessage()));
            return 0;
        } finally {
            finish(-100, level);
            finish(-101, level);
            ARENAS.remove(level);
        }
    }

    static final class Arena {
        long dustTick;
        int dustCount;
        final ArrayDeque<Corpse> corpses = new ArrayDeque<>();
        final Map<UUID, Echo> echoes = new HashMap<>();
        final Map<Integer, March> marches = new HashMap<>();
    }

    record March(UUID owner, Vec3 point, int cast, long end, float power) {}

    private record Corpse(Vec3 point, long expires, EntityType<?> type, UUID owner, boolean defender,
                          boolean hostile, List<ItemStack> gear, float health) {}

    private static final class Echo {
        final UUID owner;
        final AbstractRecruitEntity recruit;
        final int cast;
        final long end;
        final Vec3 anchor;
        Vec3 command;
        long orderEnds;
        float empowered;

        Echo(UUID owner, AbstractRecruitEntity recruit, int cast, long end, Vec3 anchor) {
            this.owner = owner;
            this.recruit = recruit;
            this.cast = cast;
            this.end = end;
            this.anchor = anchor;
        }
    }
}
