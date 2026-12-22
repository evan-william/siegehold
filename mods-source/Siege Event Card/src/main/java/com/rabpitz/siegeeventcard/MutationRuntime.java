package com.rabpitz.siegeeventcard;

import io.redspace.ironsspellbooks.api.magic.MagicData;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.SmallFireball;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.registries.ForgeRegistries;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.UUID;

final class MutationRuntime {
    private static final String MUTATION_KEY = "SEC_Mutation";
    private static final String LEVEL_KEY = "SEC_MutationLevel";
    private static final String CHECKED_KEY = "SEC_MutationChecked";
    private static final Random RANDOM = new Random();
    private static final ThreadLocal<Boolean> REACTIVE_DAMAGE = ThreadLocal.withInitial(() -> false);
    private static final String[] MUTATIONS = {
            "Bulwark", "Berserker", "Blinkstalker", "Vampiric", "Stormborn",
            "Pyreblood", "Frostbound", "Nullmage", "Juggernaut", "War Herald",
            "Thornhide", "Executioner", "Plaguebearer", "Soulbinder", "Shieldbearer",
            "Necrotic", "Revenant", "Manabane", "Spellbreaker", "Gravityborn",
            "Artillerist", "Frostheart", "Elemental Shell", "Pack Alpha", "Doomclock",
            "Hexweaver", "Aegisborn", "Splitter", "Predator", "Counterblade"
    };
    private static final String[] SHELL_ELEMENTS = {
            "Fire", "Cryo", "Lightning", "Aqua", "Holy", "Ender",
            "Nature", "Blood", "Eldritch", "Abyssal", "Technomancy"
    };

    private MutationRuntime() {
    }

    static boolean isReactiveDamage() {
        return REACTIVE_DAMAGE.get();
    }

    static void apply(ServerLevel level, LivingEntity entity, int index, int wave) {
        String mutation = MUTATIONS[Math.floorMod(index * 7 + entity.getId(), MUTATIONS.length)];
        if (isCommander(entity) && ("Revenant".equals(mutation) || "Splitter".equals(mutation))) {
            mutation = index % 2 == 0 ? "Bulwark" : "War Herald";
        }
        int mutationLevel = rollLevel(wave);
        CompoundTag tag = entity.getPersistentData();
        tag.putString(MUTATION_KEY, mutation);
        tag.putInt(LEVEL_KEY, mutationLevel);
        tag.putLong("SEC_MutationBorn", level.getGameTime());
        applyBaseAttributes(entity, mutation, mutationLevel);
        if ("Aegisborn".equals(mutation)) tag.putInt("SEC_AegisCharges", value(mutationLevel, 2, 4, 7));
        if ("Revenant".equals(mutation)) tag.putInt("SEC_RevenantLives", mutationLevel == 3 ? 2 : 1);
        entity.setHealth(entity.getMaxHealth());
        Component oldName = entity.hasCustomName() ? entity.getCustomName() : entity.getType().getDescription();
        entity.setCustomName(Component.literal("[" + mutation + " " + roman(mutationLevel) + "] ")
                .withStyle(mutationLevel == 3 ? ChatFormatting.RED : mutationLevel == 2 ? ChatFormatting.LIGHT_PURPLE : ChatFormatting.AQUA)
                .append(oldName));
        entity.setCustomNameVisible(true);
        level.sendParticles(mutationLevel == 3 ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.ENCHANT,
                entity.getX(), entity.getY() + 1.0D, entity.getZ(), 45 + mutationLevel * 25,
                0.8D, 1.1D, 0.8D, 0.06D);
        level.playSound(null, entity.blockPosition(), SoundEvents.BEACON_POWER_SELECT,
                SoundSource.HOSTILE, 1.1F + mutationLevel * 0.2F, 0.8F - mutationLevel * 0.12F);
    }

    static void tick(ServerLevel level, LivingEntity entity) {
        String mutation = mutation(entity);
        if (mutation.isBlank()) return;
        int mutationLevel = level(entity);
        switch (mutation) {
            case "Bulwark" -> tickBulwark(entity, mutationLevel);
            case "Berserker" -> tickBerserker(entity, mutationLevel);
            case "Blinkstalker" -> tickBlinkstalker(level, entity, mutationLevel);
            case "Stormborn" -> tickStormborn(level, entity, mutationLevel);
            case "Frostbound" -> tickFrostbound(level, entity, mutationLevel);
            case "Juggernaut" -> tickJuggernaut(level, entity, mutationLevel);
            case "War Herald" -> tickWarHerald(level, entity, mutationLevel);
            case "Plaguebearer" -> tickPlaguebearer(level, entity, mutationLevel);
            case "Gravityborn" -> tickGravityborn(level, entity, mutationLevel);
            case "Artillerist" -> tickArtillerist(level, entity, mutationLevel);
            case "Elemental Shell" -> tickElementalShell(level, entity, mutationLevel);
            case "Pack Alpha" -> tickPackAlpha(level, entity, mutationLevel);
            case "Doomclock" -> tickDoomclock(level, entity, mutationLevel);
            case "Predator" -> tickPredator(level, entity, mutationLevel);
            default -> {
            }
        }
    }

    static float modifyDamage(ServerLevel level, LivingEntity target, DamageSource source, float amount) {
        if (amount <= 0.0F || REACTIVE_DAMAGE.get() || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return amount;
        LivingEntity attacker = source.getEntity() instanceof LivingEntity living ? living : null;
        if (attacker != null && !mutation(attacker).isBlank()) {
            amount = modifyOutgoing(level, attacker, target, amount);
        }
        String mutation = mutation(target);
        if (mutation.isBlank()) return amount;
        int mutationLevel = level(target);
        switch (mutation) {
            case "Thornhide" -> reflectMelee(target, attacker, source, amount, fraction(mutationLevel, 0.08F, 0.15F, 0.25F));
            case "Soulbinder" -> amount = shareWithLinkedAlly(level, target, amount, fraction(mutationLevel, 0.20F, 0.35F, 0.50F));
            case "Shieldbearer" -> amount = reduceFrontalDamage(target, source, amount, fraction(mutationLevel, 0.35F, 0.60F, 0.80F));
            case "Frostheart" -> triggerFrostheart(level, target, amount, mutationLevel);
            case "Elemental Shell" -> amount = applyElementalShell(target, CardEvents.damageSignature(source), amount, mutationLevel);
            case "Aegisborn" -> amount = absorbAegis(level, target, amount);
            case "Counterblade" -> amount = counterblade(level, target, attacker, source, amount, mutationLevel);
            case "Nullmage" -> {
                if (mutationLevel == 3 && attacker != null && CardEvents.isMagic(CardEvents.damageSignature(source))) {
                    reactiveHit(target, attacker, amount * 0.20F);
                }
            }
            default -> {
            }
        }
        return Math.max(0.0F, amount);
    }

    static boolean onDeath(LivingDeathEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)) return false;
        if (event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return false;
        LivingEntity dead = event.getEntity();
        String mutation = mutation(dead);
        int mutationLevel = level(dead);
        if ("Revenant".equals(mutation)) {
            int lives = dead.getPersistentData().getInt("SEC_RevenantLives");
            if (lives > 0) {
                dead.getPersistentData().putInt("SEC_RevenantLives", lives - 1);
                event.setCanceled(true);
                dead.setHealth(dead.getMaxHealth() * fraction(mutationLevel, 0.30F, 0.65F, 0.75F));
                dead.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 50, mutationLevel - 1, true, true));
                level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, dead.getX(), dead.getY() + 1.0D, dead.getZ(), 90, 0.9D, 1.2D, 0.9D, 0.08D);
                level.playSound(null, dead.blockPosition(), SoundEvents.TOTEM_USE, SoundSource.HOSTILE, 1.5F, 0.65F);
                return true;
            }
        }
        if ("Pyreblood".equals(mutation)) {
            float power = fraction(mutationLevel, 1.5F, 2.4F, 4.0F);
            level.sendParticles(ParticleTypes.FLAME, dead.getX(), dead.getY() + 1.0D, dead.getZ(), 45 + mutationLevel * 35, 1.4D, 0.9D, 1.4D, 0.08D);
            level.explode(dead, dead.getX(), dead.getY(), dead.getZ(), power, Level.ExplosionInteraction.NONE);
            if (mutationLevel == 3) level.getEntitiesOfClass(ServerPlayer.class, dead.getBoundingBox().inflate(5.0D), ServerPlayer::isAlive).forEach(player -> player.setSecondsOnFire(5));
        }
        nourishNecrotic(level, dead);
        if ("Splitter".equals(mutation) && !isCommander(dead)) split(level, dead, mutationLevel);
        return false;
    }

    static int magicResistance(LivingEntity entity, String signature) {
        if (!CardEvents.isMagic(signature)) return 0;
        if ("Nullmage".equals(mutation(entity))) return value(level(entity), 25, 50, 75);
        return 0;
    }

    static void onEnemyDamageDealt(LivingEntity attacker, float amount) {
        if ("Vampiric".equals(mutation(attacker)) && attacker.isAlive()) {
            attacker.heal(Math.max(0.0F, amount) * fraction(level(attacker), 0.10F, 0.20F, 0.35F));
        }
    }

    static void resetEntity(LivingEntity entity) {
        for (String key : List.of(
                "bulwark_health", "bulwark_armor", "berserker_damage", "berserker_speed",
                "vampiric_damage", "storm_speed", "frost_armor", "nullmage_health",
                "juggernaut_health", "juggernaut_knockback", "herald_armor", "pack_damage",
                "doom_damage", "doom_speed", "necrotic_health", "split_child_health")) {
            removeMutationAttribute(entity, key);
        }
        CompoundTag tag = entity.getPersistentData();
        tag.remove(MUTATION_KEY);
        tag.remove(LEVEL_KEY);
        tag.remove(CHECKED_KEY);
        tag.remove("SEC_MutationBorn");
        tag.remove("SEC_AegisCharges");
        tag.remove("SEC_RevenantLives");
        tag.remove("SEC_NecroticStacks");
        tag.remove("SEC_FrostheartStage");
        tag.remove("SEC_CounterHits");
        tag.remove("SEC_BlinkEmpoweredUntil");
        tag.remove("SEC_PredatorTarget");
        tag.remove("SEC_DoomStacks");
        tag.remove("SEC_ShellPhase");
    }

    static String mutation(LivingEntity entity) {
        return entity.getPersistentData().getString(MUTATION_KEY);
    }

    static int level(LivingEntity entity) {
        return Math.max(1, Math.min(3, entity.getPersistentData().getInt(LEVEL_KEY)));
    }

    private static int rollLevel(int wave) {
        int roll = RANDOM.nextInt(100);
        if (wave < 10) return 1;
        if (wave < 25) return roll < 75 ? 1 : 2;
        if (wave < 50) return roll < 55 ? 1 : roll < 90 ? 2 : 3;
        return roll < 35 ? 1 : roll < 80 ? 2 : 3;
    }

    private static void applyBaseAttributes(LivingEntity entity, String mutation, int mutationLevel) {
        switch (mutation) {
            case "Bulwark" -> {
                addMutationAttribute(entity, Attributes.MAX_HEALTH, "bulwark_health", fraction(mutationLevel, 0.40D, 0.80D, 1.60D));
                addMutationAttribute(entity, Attributes.ARMOR, "bulwark_armor", fraction(mutationLevel, 0.20D, 0.40D, 0.80D));
            }
            case "Berserker" -> {
                addMutationAttribute(entity, Attributes.ATTACK_DAMAGE, "berserker_damage", fraction(mutationLevel, 0.25D, 0.45D, 0.80D));
                addMutationAttribute(entity, Attributes.MOVEMENT_SPEED, "berserker_speed", fraction(mutationLevel, 0.15D, 0.25D, 0.40D));
            }
            case "Vampiric" -> addMutationAttribute(entity, Attributes.ATTACK_DAMAGE, "vampiric_damage", fraction(mutationLevel, 0.10D, 0.20D, 0.40D));
            case "Stormborn" -> addMutationAttribute(entity, Attributes.MOVEMENT_SPEED, "storm_speed", fraction(mutationLevel, 0.10D, 0.18D, 0.30D));
            case "Frostbound" -> addMutationAttribute(entity, Attributes.ARMOR, "frost_armor", fraction(mutationLevel, 0.15D, 0.25D, 0.45D));
            case "Nullmage" -> addMutationAttribute(entity, Attributes.MAX_HEALTH, "nullmage_health", fraction(mutationLevel, 0.20D, 0.35D, 0.60D));
            case "Juggernaut" -> {
                addMutationAttribute(entity, Attributes.MAX_HEALTH, "juggernaut_health", fraction(mutationLevel, 0.50D, 1.0D, 1.80D));
                addMutationAttribute(entity, Attributes.KNOCKBACK_RESISTANCE, "juggernaut_knockback", fraction(mutationLevel, 0.50D, 1.0D, 1.0D));
            }
            case "War Herald" -> addMutationAttribute(entity, Attributes.ARMOR, "herald_armor", fraction(mutationLevel, 0.15D, 0.25D, 0.50D));
            default -> {
            }
        }
    }

    private static float modifyOutgoing(ServerLevel level, LivingEntity attacker, LivingEntity target, float amount) {
        String mutation = mutation(attacker);
        int mutationLevel = level(attacker);
        if ("Executioner".equals(mutation)) {
            float threshold = fraction(mutationLevel, 0.20F, 0.30F, 0.40F);
            if (target.getHealth() <= target.getMaxHealth() * threshold) {
                amount *= 1.0F + fraction(mutationLevel, 0.30F, 0.60F, 1.20F);
            }
        } else if ("Predator".equals(mutation) && target.getUUID().toString().equals(attacker.getPersistentData().getString("SEC_PredatorTarget"))) {
            amount *= 1.0F + fraction(mutationLevel, 0.25F, 0.50F, 1.0F);
        }
        if ("Blinkstalker".equals(mutation)
                && attacker.getPersistentData().getInt("SEC_BlinkEmpoweredUntil") >= attacker.tickCount) {
            amount *= 1.0F + fraction(mutationLevel, 0.15F, 0.30F, 0.50F);
            attacker.getPersistentData().remove("SEC_BlinkEmpoweredUntil");
        }
        if (target instanceof ServerPlayer player) {
            if ("Manabane".equals(mutation)) drainMana(level, attacker, player, mutationLevel);
            if ("Spellbreaker".equals(mutation)) interruptSpell(level, attacker, player, mutationLevel);
            if ("Hexweaver".equals(mutation)) applyHex(level, attacker, player, mutationLevel);
        }
        return amount;
    }

    private static void tickBulwark(LivingEntity entity, int mutationLevel) {
        if (mutationLevel == 3 && entity.tickCount % 40 == 0) {
            entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, 0, true, true));
        }
    }

    private static void tickBerserker(LivingEntity entity, int mutationLevel) {
        float threshold = fraction(mutationLevel, 0.25F, 0.35F, 0.50F);
        if (entity.getHealth() <= entity.getMaxHealth() * threshold) {
            entity.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 60, mutationLevel - 1, true, true));
        }
    }

    private static void tickBlinkstalker(ServerLevel level, LivingEntity entity, int mutationLevel) {
        int interval = value(mutationLevel, 240, 160, 80);
        if (entity.tickCount % interval != 0) return;
        ServerPlayer target = nearestPlayer(level, entity, 22.0D);
        if (target == null) return;
        Vec3 destination = target.position().subtract(target.getLookAngle().scale(2.0D));
        entity.teleportTo(destination.x, destination.y, destination.z);
        if (mutationLevel == 3) entity.getPersistentData().putInt("SEC_BlinkEmpoweredUntil", entity.tickCount + 60);
        level.sendParticles(ParticleTypes.PORTAL, destination.x, destination.y + 1.0D, destination.z, 35 + mutationLevel * 15, 0.6D, 1.0D, 0.6D, 0.12D);
        level.playSound(null, BlockPos.containing(destination), SoundEvents.ENDERMAN_TELEPORT, SoundSource.HOSTILE, 1.2F, 1.2F);
    }

    private static void tickStormborn(ServerLevel level, LivingEntity entity, int mutationLevel) {
        int interval = value(mutationLevel, 240, 160, 80);
        if (entity.tickCount % interval != 0) return;
        ServerPlayer target = nearestPlayer(level, entity, 24.0D);
        if (target == null) return;
        strikeLightning(level, target.position());
        if (mutationLevel == 3) {
            level.getEntitiesOfClass(ServerPlayer.class, target.getBoundingBox().inflate(6.0D), p -> p != target && p.isAlive())
                    .stream().limit(2).forEach(player -> strikeLightning(level, player.position()));
        }
    }

    private static void tickFrostbound(ServerLevel level, LivingEntity entity, int mutationLevel) {
        if (entity.tickCount % 40 != 0) return;
        double radius = fraction(mutationLevel, 3.0D, 4.5D, 7.0D);
        level.getEntitiesOfClass(ServerPlayer.class, entity.getBoundingBox().inflate(radius), ServerPlayer::isAlive).forEach(player -> {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, mutationLevel - 1, true, true));
            if (mutationLevel == 3) player.setTicksFrozen(Math.min(player.getTicksRequiredToFreeze() + 40, player.getTicksFrozen() + 40));
        });
        if (mutationLevel == 3 && entity.tickCount % 160 == 0) frostNova(level, entity, 7.0D, 6.0F, 2);
    }

    private static void tickJuggernaut(ServerLevel level, LivingEntity entity, int mutationLevel) {
        int interval = value(mutationLevel, 240, 200, 100);
        if (entity.tickCount % interval != 0) return;
        double radius = fraction(mutationLevel, 3.0D, 4.0D, 6.0D);
        double strength = fraction(mutationLevel, 0.8D, 1.4D, 2.2D);
        level.getEntitiesOfClass(ServerPlayer.class, entity.getBoundingBox().inflate(radius), ServerPlayer::isAlive).forEach(player -> {
            Vec3 push = player.position().subtract(entity.position()).normalize().scale(strength);
            player.push(push.x, 0.45D + mutationLevel * 0.20D, push.z);
        });
        level.sendParticles(ParticleTypes.POOF, entity.getX(), entity.getY() + 0.2D, entity.getZ(), 30 + mutationLevel * 15, radius * 0.45D, 0.2D, radius * 0.45D, 0.05D);
        level.playSound(null, entity.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.HOSTILE, 1.2F + mutationLevel * 0.25F, 0.6F);
    }

    private static void tickWarHerald(ServerLevel level, LivingEntity entity, int mutationLevel) {
        if (entity.tickCount % 40 != 0) return;
        double radius = value(mutationLevel, 5, 6, 10);
        level.getEntitiesOfClass(LivingEntity.class, entity.getBoundingBox().inflate(radius), other -> other != entity && SpecialCardRuntime.isEnemy(other)).forEach(other -> {
            other.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 60, mutationLevel == 3 ? 1 : 0, true, true));
            if (mutationLevel >= 2) other.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, mutationLevel == 3 ? 1 : 0, true, true));
            if (mutationLevel == 3) other.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 0, true, true));
        });
    }

    private static void tickPlaguebearer(ServerLevel level, LivingEntity entity, int mutationLevel) {
        if (entity.tickCount % 40 != 0) return;
        double radius = value(mutationLevel, 3, 5, 8);
        level.getEntitiesOfClass(ServerPlayer.class, entity.getBoundingBox().inflate(radius), ServerPlayer::isAlive).forEach(player -> {
            player.addEffect(new MobEffectInstance(MobEffects.POISON, 70, mutationLevel == 1 ? 0 : 1, true, true));
            if (mutationLevel == 3) player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 70, 1, true, true));
        });
        level.sendParticles(ParticleTypes.ENTITY_EFFECT, entity.getX(), entity.getY() + 0.8D, entity.getZ(), 8 + mutationLevel * 5, radius * 0.25D, 0.5D, radius * 0.25D, 0.02D);
    }

    private static void tickGravityborn(ServerLevel level, LivingEntity entity, int mutationLevel) {
        int interval = value(mutationLevel, 200, 140, 80);
        if (entity.tickCount % interval != 0) return;
        double radius = value(mutationLevel, 4, 6, 9);
        level.getEntitiesOfClass(ServerPlayer.class, entity.getBoundingBox().inflate(radius), ServerPlayer::isAlive).forEach(player -> {
            Vec3 pull = entity.position().subtract(player.position()).normalize().scale(0.55D + mutationLevel * 0.25D);
            player.push(pull.x, mutationLevel == 3 ? 0.35D : 0.12D, pull.z);
        });
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, entity.getX(), entity.getY() + 1.0D, entity.getZ(), 35 + mutationLevel * 20, radius * 0.35D, 0.8D, radius * 0.35D, 0.08D);
    }

    private static void tickArtillerist(ServerLevel level, LivingEntity entity, int mutationLevel) {
        int interval = value(mutationLevel, 240, 180, 140);
        if (entity.tickCount % interval != 0) return;
        ServerPlayer target = nearestPlayer(level, entity, 30.0D);
        if (target == null) return;
        int shots = value(mutationLevel, 1, 2, 5);
        for (int i = 0; i < shots; i++) {
            Vec3 origin = entity.getEyePosition().add(0.0D, 0.35D + i * 0.08D, 0.0D);
            Vec3 aim = target.getEyePosition().subtract(origin).normalize().add((RANDOM.nextDouble() - 0.5D) * 0.05D, 0.0D, (RANDOM.nextDouble() - 0.5D) * 0.05D);
            SmallFireball projectile = new SmallFireball(level, entity, aim.x, aim.y, aim.z);
            projectile.setPos(origin.x, origin.y, origin.z);
            level.addFreshEntity(projectile);
        }
        level.playSound(null, entity.blockPosition(), SoundEvents.FIRECHARGE_USE, SoundSource.HOSTILE, 1.3F, 0.8F);
    }

    private static void tickElementalShell(ServerLevel level, LivingEntity entity, int mutationLevel) {
        if (entity.tickCount % 100 != 0) return;
        int phase = Math.floorMod(entity.tickCount / 100 + entity.getId(), SHELL_ELEMENTS.length);
        entity.getPersistentData().putInt("SEC_ShellPhase", phase);
        level.sendParticles(ParticleTypes.WITCH, entity.getX(), entity.getY() + 1.0D, entity.getZ(), 25 + mutationLevel * 10, 0.7D, 0.9D, 0.7D, 0.05D);
    }

    private static void tickPackAlpha(ServerLevel level, LivingEntity entity, int mutationLevel) {
        if (entity.tickCount % 40 != 0) return;
        int cap = value(mutationLevel, 6, 7, 8);
        int allies = Math.min(cap, level.getEntitiesOfClass(LivingEntity.class, entity.getBoundingBox().inflate(8.0D), other -> other != entity && SpecialCardRuntime.isEnemy(other)).size());
        addMutationAttribute(entity, Attributes.ATTACK_DAMAGE, "pack_damage", allies * fraction(mutationLevel, 0.05D, 0.08D, 0.12D));
    }

    private static void tickDoomclock(ServerLevel level, LivingEntity entity, int mutationLevel) {
        if (entity.tickCount % 40 != 0) return;
        long born = entity.getPersistentData().getLong("SEC_MutationBorn");
        long elapsed = Math.max(0L, level.getGameTime() - born);
        int threshold = value(mutationLevel, 600, 400, 240);
        if (elapsed < threshold) return;
        int stacks = Math.min(10, 1 + (int) ((elapsed - threshold) / 200L));
        addMutationAttribute(entity, Attributes.ATTACK_DAMAGE, "doom_damage", stacks * 0.08D * mutationLevel);
        addMutationAttribute(entity, Attributes.MOVEMENT_SPEED, "doom_speed", stacks * 0.04D * mutationLevel);
        if (stacks != entity.getPersistentData().getInt("SEC_DoomStacks")) {
            entity.getPersistentData().putInt("SEC_DoomStacks", stacks);
            level.playSound(null, entity.blockPosition(), SoundEvents.WARDEN_HEARTBEAT, SoundSource.HOSTILE, 1.2F, 0.7F + stacks * 0.03F);
        }
    }

    private static void tickPredator(ServerLevel level, LivingEntity entity, int mutationLevel) {
        if (entity.tickCount % 40 != 0 || !(entity instanceof Mob mob)) return;
        ServerPlayer target = level.getEntitiesOfClass(ServerPlayer.class, entity.getBoundingBox().inflate(32.0D), ServerPlayer::isAlive).stream()
                .min(Comparator.comparingDouble(player -> player.getHealth() / Math.max(1.0F, player.getMaxHealth()))).orElse(null);
        if (target == null) return;
        entity.getPersistentData().putString("SEC_PredatorTarget", target.getUUID().toString());
        mob.setTarget(target);
        if (mutationLevel == 3) entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 1, true, true));
    }

    private static void drainMana(ServerLevel level, LivingEntity attacker, ServerPlayer player, int mutationLevel) {
        long now = level.getGameTime();
        if (attacker.getPersistentData().getLong("SEC_ManabaneNext") > now) return;
        attacker.getPersistentData().putLong("SEC_ManabaneNext", now + 20L);
        try {
            MagicData magicData = MagicData.getPlayerMagicData(player);
            double maxMana = optionalAttribute(player, "irons_spellbooks:max_mana", Math.max(100.0D, magicData.getMana()));
            float drain = (float) (maxMana * fraction(mutationLevel, 0.03D, 0.07D, 0.12D));
            magicData.setMana(Math.max(0.0F, magicData.getMana() - drain));
            player.displayClientMessage(Component.literal("MANABANE -" + Math.round(drain) + " mana").withStyle(ChatFormatting.DARK_AQUA), true);
            level.sendParticles(ParticleTypes.ENCHANTED_HIT, player.getX(), player.getY() + 1.0D, player.getZ(), 24, 0.5D, 0.8D, 0.5D, 0.08D);
        } catch (Throwable ignored) {
        }
    }

    private static void interruptSpell(ServerLevel level, LivingEntity attacker, ServerPlayer player, int mutationLevel) {
        long now = level.getGameTime();
        long cooldown = value(mutationLevel, 240, 160, 100);
        if (attacker.getPersistentData().getLong("SEC_SpellbreakerNext") > now) return;
        attacker.getPersistentData().putLong("SEC_SpellbreakerNext", now + cooldown);
        try {
            MagicData magicData = MagicData.getPlayerMagicData(player);
            magicData.resetCastingState();
            magicData.resetAdditionalCastData();
            player.displayClientMessage(Component.literal("SPELL BROKEN").withStyle(ChatFormatting.RED, ChatFormatting.BOLD), true);
            level.playSound(null, player.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1.4F, 0.65F);
        } catch (Throwable ignored) {
        }
    }

    private static void applyHex(ServerLevel level, LivingEntity attacker, ServerPlayer player, int mutationLevel) {
        long now = level.getGameTime();
        if (attacker.getPersistentData().getLong("SEC_HexNext") > now) return;
        attacker.getPersistentData().putLong("SEC_HexNext", now + value(mutationLevel, 120, 80, 50));
        MobEffect[] effects = {MobEffects.WEAKNESS, MobEffects.MOVEMENT_SLOWDOWN, MobEffects.BLINDNESS, MobEffects.DIG_SLOWDOWN, MobEffects.CONFUSION};
        ArrayList<MobEffect> pool = new ArrayList<>(List.of(effects));
        java.util.Collections.shuffle(pool, RANDOM);
        for (int i = 0; i < mutationLevel; i++) player.addEffect(new MobEffectInstance(pool.get(i), 80 + mutationLevel * 40, mutationLevel - 1, true, true));
        level.sendParticles(ParticleTypes.WITCH, player.getX(), player.getY() + 1.0D, player.getZ(), 30, 0.7D, 0.9D, 0.7D, 0.05D);
    }

    private static void reflectMelee(LivingEntity target, LivingEntity attacker, DamageSource source, float amount, float fraction) {
        if (attacker == null || source.getDirectEntity() != source.getEntity()) return;
        reactiveHit(target, attacker, amount * fraction);
    }

    private static float shareWithLinkedAlly(ServerLevel level, LivingEntity target, float amount, float fraction) {
        LivingEntity ally = level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(8.0D), other -> other != target && other.isAlive() && SpecialCardRuntime.isEnemy(other)).stream()
                .min(Comparator.comparingDouble(target::distanceToSqr)).orElse(null);
        if (ally == null) return amount;
        float shared = amount * fraction;
        REACTIVE_DAMAGE.set(true);
        try {
            ally.hurt(level.damageSources().magic(), shared);
        } finally {
            REACTIVE_DAMAGE.set(false);
        }
        level.sendParticles(ParticleTypes.SOUL, (target.getX() + ally.getX()) * 0.5D, (target.getY() + ally.getY()) * 0.5D + 1.0D, (target.getZ() + ally.getZ()) * 0.5D, 18, 0.4D, 0.4D, 0.4D, 0.02D);
        return amount - shared;
    }

    private static float reduceFrontalDamage(LivingEntity target, DamageSource source, float amount, float reduction) {
        Vec3 sourcePos = source.getSourcePosition();
        if (sourcePos == null) return amount;
        Vec3 towardSource = sourcePos.subtract(target.position()).normalize();
        if (target.getLookAngle().dot(towardSource) > 0.15D) return amount * (1.0F - reduction);
        return amount;
    }

    private static void triggerFrostheart(ServerLevel level, LivingEntity target, float amount, int mutationLevel) {
        float[] thresholds = mutationLevel == 1 ? new float[]{0.50F} : mutationLevel == 2 ? new float[]{0.70F, 0.35F} : new float[]{0.75F, 0.50F, 0.25F};
        int stage = target.getPersistentData().getInt("SEC_FrostheartStage");
        if (stage >= thresholds.length) return;
        float projected = Math.max(0.0F, target.getHealth() - amount) / Math.max(1.0F, target.getMaxHealth());
        if (projected <= thresholds[stage]) {
            target.getPersistentData().putInt("SEC_FrostheartStage", stage + 1);
            frostNova(level, target, 3.0D + mutationLevel * 1.5D, 2.0F + mutationLevel * 2.0F, mutationLevel - 1);
        }
    }

    private static float applyElementalShell(LivingEntity target, String signature, float amount, int mutationLevel) {
        String element = element(signature);
        if (element.isBlank()) return amount;
        int phase = Math.floorMod(target.getPersistentData().getInt("SEC_ShellPhase"), SHELL_ELEMENTS.length);
        String protectedElement = SHELL_ELEMENTS[phase];
        if (protectedElement.equals(element)) return amount * (1.0F - fraction(mutationLevel, 0.35F, 0.55F, 0.80F));
        if (opposite(protectedElement).equals(element)) return amount * (1.0F + fraction(mutationLevel, 0.20F, 0.30F, 0.45F));
        return amount;
    }

    private static float absorbAegis(ServerLevel level, LivingEntity target, float amount) {
        int charges = target.getPersistentData().getInt("SEC_AegisCharges");
        if (charges <= 0) return amount;
        target.getPersistentData().putInt("SEC_AegisCharges", charges - 1);
        level.sendParticles(ParticleTypes.END_ROD, target.getX(), target.getY() + 1.0D, target.getZ(), 35, 0.8D, 1.0D, 0.8D, 0.05D);
        level.playSound(null, target.blockPosition(), SoundEvents.SHIELD_BLOCK, SoundSource.HOSTILE, 1.4F, 1.2F);
        return 0.0F;
    }

    private static float counterblade(ServerLevel level, LivingEntity target, LivingEntity attacker, DamageSource source, float amount, int mutationLevel) {
        if (attacker == null || source.getDirectEntity() != source.getEntity()) return amount;
        int hits = target.getPersistentData().getInt("SEC_CounterHits") + 1;
        int interval = value(mutationLevel, 6, 4, 3);
        if (hits < interval) {
            target.getPersistentData().putInt("SEC_CounterHits", hits);
            return amount;
        }
        target.getPersistentData().putInt("SEC_CounterHits", 0);
        reactiveHit(target, attacker, amount * fraction(mutationLevel, 0.75F, 1.25F, 2.0F));
        level.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY() + 1.0D, target.getZ(), 12, 0.7D, 0.4D, 0.7D, 0.0D);
        level.playSound(null, target.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 1.4F, 0.65F);
        return 0.0F;
    }

    private static void nourishNecrotic(ServerLevel level, LivingEntity dead) {
        level.getEntitiesOfClass(LivingEntity.class, dead.getBoundingBox().inflate(10.0D), other -> other.isAlive() && "Necrotic".equals(mutation(other))).forEach(necrotic -> {
            int mutationLevel = level(necrotic);
            necrotic.heal(necrotic.getMaxHealth() * fraction(mutationLevel, 0.05F, 0.10F, 0.15F));
            if (mutationLevel >= 2) {
                int stacks = Math.min(10, necrotic.getPersistentData().getInt("SEC_NecroticStacks") + 1);
                necrotic.getPersistentData().putInt("SEC_NecroticStacks", stacks);
                addMutationAttribute(necrotic, Attributes.MAX_HEALTH, "necrotic_health", stacks * (mutationLevel == 2 ? 0.03D : 0.06D));
                necrotic.setHealth(Math.min(necrotic.getMaxHealth(), necrotic.getHealth() + necrotic.getMaxHealth() * 0.06F));
            }
            level.sendParticles(ParticleTypes.SOUL, necrotic.getX(), necrotic.getY() + 1.0D, necrotic.getZ(), 20, 0.5D, 0.8D, 0.5D, 0.04D);
        });
    }

    private static void split(ServerLevel level, LivingEntity dead, int mutationLevel) {
        int count = value(mutationLevel, 2, 3, 4);
        for (int i = 0; i < count; i++) {
            Entity created = dead.getType().create(level);
            if (!(created instanceof LivingEntity child)) continue;
            double angle = Math.PI * 2.0D * i / count;
            child.moveTo(dead.getX() + Math.cos(angle) * 1.2D, dead.getY(), dead.getZ() + Math.sin(angle) * 1.2D, dead.getYRot(), dead.getXRot());
            for (EquipmentSlot slot : EquipmentSlot.values()) child.setItemSlot(slot, dead.getItemBySlot(slot).copy());
            child.addTag("PVEEnemy");
            child.addTag("PVERecruitEnemy");
            child.getPersistentData().putBoolean(CHECKED_KEY, true);
            addMutationAttribute(child, Attributes.MAX_HEALTH, "split_child_health", -0.65D);
            child.setHealth(child.getMaxHealth());
            child.setCustomName(Component.literal("Splitter Spawn").withStyle(ChatFormatting.DARK_PURPLE));
            net.minecraft.world.scores.PlayerTeam team = level.getScoreboard().getPlayerTeam("Attacker");
            if (team != null) level.getScoreboard().addPlayerToTeam(child.getScoreboardName(), team);
            level.addFreshEntity(child);
        }
        level.sendParticles(ParticleTypes.POOF, dead.getX(), dead.getY() + 1.0D, dead.getZ(), 70, 1.1D, 0.8D, 1.1D, 0.08D);
    }

    private static void frostNova(ServerLevel level, LivingEntity source, double radius, float damage, int slowAmplifier) {
        level.getEntitiesOfClass(ServerPlayer.class, source.getBoundingBox().inflate(radius), ServerPlayer::isAlive).forEach(player -> {
            REACTIVE_DAMAGE.set(true);
            try {
                player.hurt(level.damageSources().freeze(), damage);
            } finally {
                REACTIVE_DAMAGE.set(false);
            }
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, slowAmplifier, true, true));
            player.setTicksFrozen(Math.min(player.getTicksRequiredToFreeze() + 60, player.getTicksFrozen() + 80));
        });
        level.sendParticles(ParticleTypes.SNOWFLAKE, source.getX(), source.getY() + 0.8D, source.getZ(), 60, radius * 0.45D, 0.8D, radius * 0.45D, 0.08D);
        level.playSound(null, source.blockPosition(), SoundEvents.GLASS_BREAK, SoundSource.HOSTILE, 1.4F, 0.6F);
    }

    private static void strikeLightning(ServerLevel level, Vec3 position) {
        net.minecraft.world.entity.LightningBolt bolt = net.minecraft.world.entity.EntityType.LIGHTNING_BOLT.create(level);
        if (bolt == null) return;
        bolt.moveTo(position);
        level.addFreshEntity(bolt);
    }

    private static void reactiveHit(LivingEntity source, LivingEntity target, float amount) {
        if (amount <= 0.0F || REACTIVE_DAMAGE.get() || !target.isAlive()) return;
        REACTIVE_DAMAGE.set(true);
        try {
            target.hurt(source.damageSources().thorns(source), amount);
        } finally {
            REACTIVE_DAMAGE.set(false);
        }
    }

    private static ServerPlayer nearestPlayer(ServerLevel level, LivingEntity entity, double radius) {
        return level.getEntitiesOfClass(ServerPlayer.class, entity.getBoundingBox().inflate(radius), player -> player.isAlive() && !player.isSpectator()).stream()
                .min(Comparator.comparingDouble(entity::distanceToSqr)).orElse(null);
    }

    private static String element(String signature) {
        if (has(signature, "fire", "flame", "pyro", "magma")) return "Fire";
        if (has(signature, "ice", "frost", "cryo", "snow")) return "Cryo";
        if (has(signature, "lightning", "thunder", "storm", "shock")) return "Lightning";
        if (has(signature, "water", "aqua", "ocean", "tidal")) return "Aqua";
        if (has(signature, "holy", "radiant", "divine")) return "Holy";
        if (has(signature, "ender", "void", "rift")) return "Ender";
        if (has(signature, "nature", "earth", "poison", "root", "vine")) return "Nature";
        if (has(signature, "blood", "hemomancy", "vamp")) return "Blood";
        if (has(signature, "eldritch", "sculk", "sonic")) return "Eldritch";
        if (has(signature, "abyss", "deep", "kraken")) return "Abyssal";
        if (has(signature, "techno", "laser", "orbital", "circuit")) return "Technomancy";
        return "";
    }

    private static String opposite(String element) {
        return switch (element) {
            case "Fire" -> "Cryo";
            case "Cryo" -> "Fire";
            case "Lightning" -> "Aqua";
            case "Aqua" -> "Lightning";
            case "Holy" -> "Ender";
            case "Ender" -> "Holy";
            case "Nature" -> "Blood";
            case "Blood" -> "Nature";
            case "Eldritch" -> "Abyssal";
            case "Abyssal" -> "Eldritch";
            case "Technomancy" -> "Lightning";
            default -> "";
        };
    }

    private static boolean has(String signature, String... needles) {
        for (String needle : needles) if (signature.contains(needle)) return true;
        return false;
    }

    private static boolean isCommander(LivingEntity entity) {
        return entity.getTags().contains("PVEWarbrandCommander")
                || entity.getTags().contains("PVEDynastyCommander")
                || entity.getTags().contains("PVEPirateCaptain")
                || entity.getTags().contains("PVEHexboundArchon")
                || entity.getTags().contains("PVEDragonMarshal");
    }

    private static void addMutationAttribute(LivingEntity entity, Attribute attribute, String key, double amount) {
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance == null) return;
        UUID id = mutationId(key);
        instance.removeModifier(id);
        if (amount != 0.0D) instance.addPermanentModifier(new AttributeModifier(id, "sec_mutation_" + key, amount, AttributeModifier.Operation.MULTIPLY_TOTAL));
        if (entity.getHealth() > entity.getMaxHealth()) entity.setHealth(entity.getMaxHealth());
    }

    private static void removeMutationAttribute(LivingEntity entity, String key) {
        UUID id = mutationId(key);
        for (Attribute attribute : List.of(Attributes.MAX_HEALTH, Attributes.ARMOR, Attributes.ATTACK_DAMAGE, Attributes.MOVEMENT_SPEED, Attributes.KNOCKBACK_RESISTANCE)) {
            AttributeInstance instance = entity.getAttribute(attribute);
            if (instance != null) instance.removeModifier(id);
        }
    }

    private static UUID mutationId(String key) {
        return UUID.nameUUIDFromBytes(("siege_event_card:mutation:" + key).getBytes(StandardCharsets.UTF_8));
    }

    private static double optionalAttribute(LivingEntity entity, String id, double fallback) {
        ResourceLocation key = ResourceLocation.tryParse(id);
        if (key == null) return fallback;
        Attribute attribute = ForgeRegistries.ATTRIBUTES.getValue(key);
        return attribute == null ? fallback : entity.getAttributeValue(attribute);
    }

    private static int value(int mutationLevel, int first, int second, int third) {
        return mutationLevel == 1 ? first : mutationLevel == 2 ? second : third;
    }

    private static float fraction(int mutationLevel, float first, float second, float third) {
        return mutationLevel == 1 ? first : mutationLevel == 2 ? second : third;
    }

    private static double fraction(int mutationLevel, double first, double second, double third) {
        return mutationLevel == 1 ? first : mutationLevel == 2 ? second : third;
    }

    private static String roman(int mutationLevel) {
        return mutationLevel == 1 ? "I" : mutationLevel == 2 ? "II" : "III";
    }
}
