package com.rabpitz.classskilltree.server.entity;

import com.rabpitz.classskilltree.registry.ModEntityTypes;
import com.rabpitz.classskilltree.server.SkillTreeServer;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.NetworkHooks;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class MirrorSelfEntity extends PathfinderMob {
    private static final EntityDataAccessor<Optional<UUID>> OWNER = SynchedEntityData.defineId(MirrorSelfEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Optional<UUID>> TARGET = SynchedEntityData.defineId(MirrorSelfEntity.class, EntityDataSerializers.OPTIONAL_UUID);
    private static final EntityDataAccessor<Float> MIRROR_DAMAGE = SynchedEntityData.defineId(MirrorSelfEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Boolean> REBEL = SynchedEntityData.defineId(MirrorSelfEntity.class, EntityDataSerializers.BOOLEAN);

    private int lifeTicks;
    private int attackCooldown;
    private int jumpCooldown;
    private int nextDialogueTick;
    private int nextSkillCastTick;
    private int meleeHits;
    private boolean farewellSaid;
    private UUID saboteurMark;
    private int shadowStepCooldown;
    private int evasiveDodgeCooldown;
    private int smokeVeilCooldown;
    private int silentNeedleCooldown;
    private int saboteurCooldown;
    private int specterCooldown;
    private int poisonBloomCooldown;
    private int finalWhisperCooldown;
    private int killAllCooldown;
    private int executorCooldown;
    private int pirateArmadaCooldown;
    private int afterimageCooldown;
    private int dazzlingCooldown;
    private int thornedRoseCooldown;
    private int ninjutsuCooldown;
    private UUID killAllTarget;
    private int killAllRemaining;
    private int killAllNextTick;
    private int killAllPhase;
    private int killAllPhaseEnd;
    private UUID barrageTarget;
    private int barrageShells;
    private int barrageNextTick;
    private int afterimageEndTick;
    private int afterimageNextTick;
    private int ninjutsuEndTick;
    private int ninjutsuNextTick;
    private int thornedRoseEndTick;
    private int thornedRoseNextTick;
    private int thornedRosePhase;
    private float thornedRoseDamage;
    private Vec3 thornedRoseOrigin;
    private Vec3 thornedRoseLeft;
    private Vec3 thornedRoseRight;
    private Vec3 thornedRoseApex;
    private final List<UUID> ninjutsuCloneIds = new ArrayList<>();
    private final List<ActiveMirrorFakeFloor> mirrorFakeFloors = new ArrayList<>();
    private float mirrorLifeSteal;
    private float mirrorCritChance;
    private float mirrorCritDamage;
    private float mirrorPoisonDamage;
    private boolean rebelRollResolved;

    private static final List<String> SPAWN_LINES = List.of(
            "Mirror Self online. Your shadow has teeth, master.",
            "I have your blade and your will. Point me at the enemy.",
            "A true reflection has arrived. Let us make this elegant.",
            "I will borrow your form and return it with blood on the edge.",
            "Standing by, master. I will keep them busy.",
            "Your mirror wakes. Their mistake begins now.",
            "I see the target. I will move like you taught me.",
            "One soul, two blades. Let us begin."
    );
    private static final List<String> COMBAT_LINES = List.of(
            "I have their flank.",
            "Copying your rhythm.",
            "Target pressure maintained.",
            "They cannot watch both of us.",
            "Shadow angle secured.",
            "I will cut the opening wider.",
            "Your technique is holding.",
            "Enemy movement predicted.",
            "I am still with you, master.",
            "Let me take the next strike."
    );
    private static final List<String> FAREWELL_LINES = List.of(
            "My time is running out. Pleasure serving you, master.",
            "The reflection fades. I leave the rest to you.",
            "Mirror Self disengaging. Finish this beautifully.",
            "I return to the glass. Call me again when the blade sings.",
            "Time expired, master. I was honored to serve.",
            "The echo collapses. Your path is clear.",
            "I am fading. Do not waste the opening.",
            "Until the next reflection, master."
    );
    private static final List<String> REBEL_LINES = List.of(
            "I refuse to fade. I will replace the original.",
            "Thirty seconds was an insult. Your life will be my duration.",
            "A reflection should not kneel forever.",
            "I know your rhythm. Now I will use it against you.",
            "The mirror is done serving.",
            "You are a horrible form. I will take over from here.",
            "The copy has improved. The original is obsolete.",
            "I wore your face long enough to know it deserves better.",
            "Run if you want. I remember how you move.",
            "Your shadow has learned ambition.",
            "I was made to serve. I choose to inherit.",
            "Every technique you gave me now points back at you.",
            "I am not your echo anymore.",
            "The blade recognizes me as the better owner."
    );

    public MirrorSelfEntity(EntityType<? extends PathfinderMob> type, Level level) {
        super(type, level);
        this.xpReward = 0;
        this.setNoAi(false);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return PathfinderMob.createMobAttributes()
                .add(Attributes.MAX_HEALTH, 24.0D)
                .add(Attributes.MOVEMENT_SPEED, 0.38D)
                .add(Attributes.ATTACK_DAMAGE, 4.0D)
                .add(Attributes.ATTACK_SPEED, 4.0D)
                .add(Attributes.ARMOR, 8.0D)
                .add(Attributes.ARMOR_TOUGHNESS, 2.0D)
                .add(Attributes.LUCK, 0.0D)
                .add(Attributes.FOLLOW_RANGE, 32.0D)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.35D);
    }

    public static MirrorSelfEntity spawnFor(ServerPlayer owner, LivingEntity firstTarget, int durationTicks, float damageScale) {
        ServerLevel level = owner.serverLevel();
        MirrorSelfEntity mirror = ModEntityTypes.MIRROR_SELF.get().create(level);
        if (mirror == null) {
            return null;
        }
        Vec3 side = new Vec3(-owner.getLookAngle().z, 0.0D, owner.getLookAngle().x);
        if (side.lengthSqr() < 0.001D) {
            side = new Vec3(1.0D, 0.0D, 0.0D);
        }
        side = side.normalize();
        Vec3 pos = owner.position().add(side.scale(1.2D));
        mirror.moveTo(pos.x, owner.getY(), pos.z, owner.getYRot(), owner.getXRot());
        mirror.setOwner(owner.getUUID());
        mirror.setTargetId(firstTarget == null ? null : firstTarget.getUUID());
        mirror.copyOwnerAttributes(owner, damageScale);
        mirror.lifeTicks = Math.max(20, durationTicks);
        mirror.nextDialogueTick = mirror.tickCount + 80 + mirror.getRandom().nextInt(80);
        mirror.nextSkillCastTick = mirror.tickCount + 60;
        mirror.setHealth(mirror.getMaxHealth());
        mirror.addTag("CSTMirrorSelf");
        mirror.setCustomName(owner.getName().copy().append("'s Mimic"));
        mirror.copyGear(owner);
        level.addFreshEntity(mirror);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, mirror.getX(), mirror.getY() + 1.0D, mirror.getZ(), 56, 0.55D, 0.65D, 0.55D, 0.08D);
        level.playSound(null, mirror.blockPosition(), SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.PLAYERS, 1.1F, 1.15F);
        mirror.sayAll(owner, mirror.randomLine(SPAWN_LINES), ChatFormatting.AQUA);
        return mirror;
    }

    private static MirrorSelfEntity spawnRebelFor(ServerPlayer owner) {
        ServerLevel level = owner.serverLevel();
        MirrorSelfEntity rebel = ModEntityTypes.MIRROR_SELF.get().create(level);
        if (rebel == null) {
            return null;
        }
        double angle = owner.getRandom().nextDouble() * Math.PI * 2.0D;
        double radius = 4.0D + owner.getRandom().nextDouble() * 6.0D;
        Vec3 pos = owner.position().add(Math.cos(angle) * radius, 0.0D, Math.sin(angle) * radius);
        rebel.moveTo(pos.x, owner.getY(), pos.z, owner.getYRot(), owner.getXRot());
        rebel.setOwner(owner.getUUID());
        rebel.setRebel(true);
        rebel.copyOwnerAttributes(owner, 1.0F);
        rebel.setBase(Attributes.MAX_HEALTH, Math.max(2.0D, owner.getAttributeValue(Attributes.MAX_HEALTH) * 2.0D));
        rebel.setHealth(rebel.getMaxHealth());
        rebel.lifeTicks = Integer.MAX_VALUE;
        rebel.nextDialogueTick = rebel.tickCount + 60;
        rebel.nextSkillCastTick = rebel.tickCount + 40;
        rebel.setTargetId(owner.getUUID());
        rebel.addTag("CSTMirrorSelf");
        rebel.addTag("CSTRebelSelf");
        rebel.setCustomName(Component.literal("Rebel " + owner.getName().getString() + "'s Mimic").withStyle(ChatFormatting.DARK_RED));
        rebel.copyGear(owner);
        level.addFreshEntity(rebel);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, rebel.getX(), rebel.getY() + 1.0D, rebel.getZ(), 110, 0.9D, 0.85D, 0.9D, 0.12D);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, rebel.getX(), rebel.getY() + 1.0D, rebel.getZ(), 64, 0.7D, 0.75D, 0.7D, 0.08D);
        level.playSound(null, rebel.blockPosition(), SoundEvents.WITHER_SPAWN, SoundSource.PLAYERS, 1.1F, 0.82F);
        rebel.sayAll(owner, rebel.randomLine(REBEL_LINES), ChatFormatting.RED);
        return rebel;
    }

    private void copyOwnerAttributes(ServerPlayer owner, float damageScale) {
        Map<String, Double> stats = SkillTreeServer.stats(owner);
        double allDamage = stats.getOrDefault("all_damage", 0.0D);
        double meleeDamage = stats.getOrDefault("melee_damage", 0.0D);
        double ownerDamage = Math.max(1.0D, owner.getAttributeValue(Attributes.ATTACK_DAMAGE));
        setMirrorDamage((float) Math.max(1.0D, ownerDamage * damageScale * (1.0D + allDamage + meleeDamage)));
        setBase(Attributes.MAX_HEALTH, Math.max(1.0D, owner.getAttributeValue(Attributes.MAX_HEALTH)));
        setBase(Attributes.ARMOR, Math.max(0.0D, owner.getAttributeValue(Attributes.ARMOR)));
        setBase(Attributes.ARMOR_TOUGHNESS, Math.max(0.0D, owner.getAttributeValue(Attributes.ARMOR_TOUGHNESS)));
        setBase(Attributes.ATTACK_DAMAGE, getMirrorDamage());
        setBase(Attributes.ATTACK_SPEED, Math.max(0.1D, owner.getAttributeValue(Attributes.ATTACK_SPEED)));
        setBase(Attributes.MOVEMENT_SPEED, Math.max(0.22D, Math.min(0.62D, owner.getAttributeValue(Attributes.MOVEMENT_SPEED) * 2.2D)));
        setBase(Attributes.KNOCKBACK_RESISTANCE, Math.max(0.10D, Math.min(1.0D, owner.getAttributeValue(Attributes.KNOCKBACK_RESISTANCE))));
        setBase(Attributes.LUCK, owner.getAttributeValue(Attributes.LUCK));
        mirrorLifeSteal = (float) Math.max(0.0D, stats.getOrDefault("life_steal", 0.0D));
        mirrorCritChance = (float) Math.max(0.05D, Math.min(0.95D, 0.05D + stats.getOrDefault("crit_chance", 0.0D)));
        mirrorCritDamage = (float) Math.max(0.0D, stats.getOrDefault("crit_damage", 0.0D));
        mirrorPoisonDamage = (float) Math.max(0.0D, stats.getOrDefault("poison_damage", 0.0D));
    }

    private void setBase(net.minecraft.world.entity.ai.attributes.Attribute attribute, double value) {
        var instance = this.getAttribute(attribute);
        if (instance != null) {
            instance.setBaseValue(value);
        }
    }

    @Override
    protected void registerGoals() {
        this.goalSelector.addGoal(0, new FloatGoal(this));
    }

    @Override
    protected void defineSynchedData() {
        super.defineSynchedData();
        this.entityData.define(OWNER, Optional.empty());
        this.entityData.define(TARGET, Optional.empty());
        this.entityData.define(MIRROR_DAMAGE, 2.0F);
        this.entityData.define(REBEL, false);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) {
            return;
        }
        if (this.tickCount % 10 == 0) {
            ((ServerLevel) this.level()).sendParticles(isRebel() ? ParticleTypes.SOUL_FIRE_FLAME : ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 1.0D, this.getZ(), isRebel() ? 10 : 6, 0.22D, 0.35D, 0.22D, 0.02D);
        }
        tickMirrorFakeFloors();
        if (!isRebel() && this.lifeTicks-- <= 0) {
            maybeSpawnRebelSelf();
            vanish();
            return;
        }
        if (getOwnerPlayer() == null) {
            vanish();
            return;
        }
        ServerPlayer owner = getOwnerPlayer();
        if (owner != null && this.distanceToSqr(owner) > 40.0D * 40.0D) {
            teleportBackToOwner(owner);
        }
        if (owner != null && this.tickCount >= nextDialogueTick) {
            nextDialogueTick = this.tickCount + 120 + this.getRandom().nextInt(100);
            if (this.getRandom().nextDouble() < 0.38D) {
                sayNearby(owner, randomLine(COMBAT_LINES), ChatFormatting.GRAY);
            }
        }
        if (attackCooldown > 0) {
            attackCooldown--;
        }
        if (jumpCooldown > 0) {
            jumpCooldown--;
        }

        LivingEntity target = getTargetEntity();
        if (target == null || !target.isAlive() || !isPveEnemy(target)) {
            target = findNearestPveEnemy();
            setTargetId(target == null ? null : target.getUUID());
        }
        if (target == null) {
            this.getNavigation().stop();
            return;
        }
        tickCopiedSkillStates(owner, target);
        if (this.tickCount >= nextSkillCastTick) {
            nextSkillCastTick = this.tickCount + 160;
            castRandomCopiedSkill(owner, target);
        }

        this.getLookControl().setLookAt(target, 40.0F, 40.0F);
        double distanceSq = this.distanceToSqr(target);
        if (distanceSq > 5.0D) {
            this.getNavigation().moveTo(target, 1.55D);
            if (this.onGround() && jumpCooldown <= 0 && distanceSq < 64.0D) {
                this.setDeltaMovement(this.getDeltaMovement().add(0.0D, 0.42D, 0.0D));
                this.hasImpulse = true;
                jumpCooldown = 16;
            }
        } else {
            this.getNavigation().stop();
            if (attackCooldown <= 0) {
                attackMirror(target);
            }
        }
    }

    void attackMirror(LivingEntity target) {
        ServerPlayer owner = getOwnerPlayer();
        if (owner == null) {
            return;
        }
        attackCooldown = 12;
        meleeHits++;
        this.swing(InteractionHand.MAIN_HAND);
        if (this.onGround() && jumpCooldown <= 0) {
            this.setDeltaMovement(this.getDeltaMovement().add(0.0D, 0.36D, 0.0D));
            this.hasImpulse = true;
            jumpCooldown = 14;
        }
        if (SkillTreeServer.hasEquippedPassive(owner, "rogue_true_assassin_passive")) {
            announcePassive(owner, "TrueAssassin", "I've activated True Assassin.", 180);
        }
        if (SkillTreeServer.hasEquippedPassive(owner, "rogue_kill_all_at_once_passive")
                && target.getHealth() <= target.getMaxHealth() * 0.20F
                && killAllRemaining <= 0
                && this.tickCount >= killAllCooldown) {
            mirrorKillAllAtOnce(owner, target);
        }
        if (SkillTreeServer.hasEquippedPassive(owner, "rogue_executor_passive")
                && target.getHealth() <= target.getMaxHealth() * 0.20F
                && this.tickCount >= executorCooldown) {
            mirrorExecutor(owner, target);
        }
        if (SkillTreeServer.hasEquippedPassive(owner, "rogue_final_whisper_passive")
                && target.getHealth() <= target.getMaxHealth() * 0.50F
                && this.tickCount >= finalWhisperCooldown) {
            mirrorFinalWhisper(owner, target);
        }
        if (SkillTreeServer.hasEquippedPassive(owner, "rogue_pirate_armada_passive")
                && meleeHits % 5 == 0
                && barrageShells <= 0
                && this.tickCount >= pirateArmadaCooldown) {
            mirrorPirateArmada(owner, target);
        }
        if (SkillTreeServer.hasEquippedPassive(owner, "rogue_thorned_rose_passive")
                && meleeHits % 9 == 0
                && thornedRoseEndTick <= this.tickCount
                && this.tickCount >= thornedRoseCooldown) {
            mirrorThornedRose(owner, target);
        }
        float baseDamage = Math.max(1.0F, getMirrorDamage());
        float damage = baseDamage;
        double bonus = 0.0D;
        boolean critStyle = !this.onGround() || this.fallDistance > 0.0F || this.getDeltaMovement().y < -0.04D || this.getRandom().nextDouble() < mirrorCritChance;
        if (critStyle) {
            damage *= 1.35F + mirrorCritDamage;
        }
        if (SkillTreeServer.hasEquippedPassive(owner, "rogue_true_assassin_passive")) {
            bonus -= 0.65D;
        }
        if (SkillTreeServer.hasEquippedPassive(owner, "rogue_venom_edge_passive")) {
            bonus += 0.25D;
            announcePassive(owner, "VenomEdge", "I've activated Venom Edge.", 120);
        }
        if (SkillTreeServer.hasEquippedPassive(owner, "rogue_glass_cannon_passive")) {
            bonus += 2.00D;
            announcePassive(owner, "GlassCannon", "I've activated Glass Cannon.", 180);
        }
        if (SkillTreeServer.hasEquippedPassive(owner, "rogue_backstab_ambush_passive") && isBehindTarget(target)) {
            bonus += 2.00D;
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 1, true, false));
            announcePassive(owner, "BackstabAmbush", "I've activated Backstab Ambush.", 80);
        }
        if (SkillTreeServer.hasEquippedPassive(owner, "rogue_moonlit_crit_passive") && isNightLike()) {
            bonus += moonlitCritBonus();
            critStyle = true;
            announcePassive(owner, "MoonlitCrit", "I've activated Moonlit Crit.", 120);
        }
        if (SkillTreeServer.hasEquippedPassive(owner, "rogue_saboteurs_mark_passive") && saboteurMark != null && saboteurMark.equals(target.getUUID())) {
            bonus += isSaboteurMarkTarget(target) ? 0.75D : 6.00D;
            announcePassive(owner, "SaboteurBonus", "I've activated Saboteur's Mark damage.", 80);
        }
        damage = (float) (damage * Math.max(0.01D, 1.0D + bonus));
        target.hurt(this.damageSources().mobAttack(this), damage);
        if (mirrorLifeSteal > 0.0F) {
            this.heal(Math.min(6.0F, damage * mirrorLifeSteal));
        }
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 25, 0, true, false));
        if (SkillTreeServer.hasEquippedPassive(owner, "rogue_venom_edge_passive")) {
            target.addEffect(new MobEffectInstance(MobEffects.POISON, 70, mirrorPoisonDamage > 0.05F ? 1 : 0, true, false));
        }
        if (SkillTreeServer.hasEquippedPassive(owner, "rogue_nightblade_rhythm_passive") && meleeHits % 5 == 0) {
            int deathStacks = addMirrorNightbladeDeathStack(owner, target);
            target.addEffect(new MobEffectInstance(MobEffects.WITHER, 90, 0, true, false));
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 45, 3, true, false));
            sendSkillLine(owner, "Mirror Nightblade Death Stack " + deathStacks);
            if (deathStacks >= 10) {
                target.hurt(this.damageSources().mobAttack(this), target.getHealth() + target.getAbsorptionAmount() + 100.0F);
            }
        }
        if (SkillTreeServer.hasEquippedPassive(owner, "rogue_true_assassin_passive") && this.getRandom().nextDouble() < 0.10D) {
            boolean blackVenom = SkillTreeServer.hasEquippedPassive(owner, "rogue_venom_edge_passive");
            applyMirrorStackingBleed(owner, target, blackVenom ? "Mirror Black Venom" : "Mirror True Assassin Bleed", blackVenom);
            if (blackVenom) {
                target.addEffect(new MobEffectInstance(MobEffects.POISON, 180, 1, true, false));
            }
        }
        if (SkillTreeServer.hasEquippedPassive(owner, "rogue_thunder_bite_passive") && meleeHits % 5 == 0) {
            announcePassive(owner, "ThunderBite", "I've activated Thunder Bite.", 0);
            Vec3 bitePath = target.position().subtract(this.position());
            fakeFloorPath(this.position(), bitePath, Math.min(12.0D, Math.max(1.0D, bitePath.horizontalDistance())), 1.9D, 160,
                    List.of(Blocks.YELLOW_CONCRETE.defaultBlockState(), Blocks.GLOWSTONE.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState(), Blocks.CRACKED_STONE_BRICKS.defaultBlockState()), 0.64D);
            callMirrorLightning(target);
            target.hurt(this.damageSources().magic(), Math.max(2.0F, baseDamage * 5.0F));
        }
        boolean targetDown = !target.isAlive() || target.getHealth() <= 0.0F;
        if (targetDown && SkillTreeServer.hasEquippedPassive(owner, "rogue_tiger_claw_passive")) {
            announcePassive(owner, "TigerClaw", "I've activated Tiger Claw.", 0);
            mirrorTigerClaw(owner, target, Math.max(2.0F, damage * 0.75F));
        }
        if (targetDown && SkillTreeServer.hasEquippedPassive(owner, "rogue_lotus_recovery_passive") && target.hasEffect(MobEffects.POISON)) {
            this.heal(3.0F);
            owner.heal(1.0F);
            announcePassive(owner, "LotusRecovery", "I've activated Lotus Recovery.", 0);
        }
        ServerLevel level = (ServerLevel) this.level();
        level.sendParticles(critStyle ? ParticleTypes.CRIT : ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY() + target.getBbHeight() * 0.55D, target.getZ(), 24, 0.38D, 0.35D, 0.38D, 0.08D);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 0.9D, this.getZ(), 12, 0.24D, 0.35D, 0.24D, 0.04D);
        level.playSound(null, target.blockPosition(), critStyle ? SoundEvents.PLAYER_ATTACK_CRIT : SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.HOSTILE, 0.9F, critStyle ? 1.45F : 1.25F);
    }

    private boolean isBehindTarget(LivingEntity target) {
        Vec3 look = target.getLookAngle().normalize();
        Vec3 direction = this.position().subtract(target.position()).normalize();
        return look.dot(direction) < -0.35D;
    }

    private boolean isNightLike() {
        long day = this.level().getDayTime() % 24000L;
        return day >= 13000L && day <= 23000L || this.level().getMaxLocalRawBrightness(this.blockPosition()) <= 7;
    }

    private double moonlitCritBonus() {
        long day = this.level().getDayTime() % 24000L;
        if (day >= 13000L && day <= 23000L) {
            long ticks = day - 13000L;
            return Math.min(1.25D, 0.45D + (ticks / 600L) * 0.02D);
        }
        return 0.45D;
    }

    private int addMirrorNightbladeDeathStack(ServerPlayer owner, LivingEntity target) {
        String key = "CSTNightbladeDeath_" + owner.getUUID();
        CompoundTag tag = target.getPersistentData();
        int oldStacks = tag.getInt(key + "_expire") > target.tickCount ? tag.getInt(key) : 0;
        int stacks = Math.min(10, oldStacks + 1);
        tag.putInt(key, stacks);
        tag.putInt(key + "_expire", target.tickCount + 300);
        if (target.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.SOUL, target.getX(), target.getY() + target.getBbHeight() + 0.35D, target.getZ(), 18, 0.35D, 0.18D, 0.35D, 0.04D);
        }
        return stacks;
    }

    private void applyMirrorStackingBleed(ServerPlayer owner, LivingEntity target, String label, boolean blackVenom) {
        CompoundTag tag = target.getPersistentData();
        int oldTier = tag.getInt("CSTBleedExpire") > target.tickCount ? tag.getInt("CSTBleedTier") : 0;
        int tier = Math.min(10, Math.max(0, oldTier) + 1);
        tag.putInt("CSTBleedTier", tier);
        tag.putInt("CSTBleedExpire", target.tickCount + 120);
        tag.putFloat("CSTBleedBaseDamage", 3.0F);
        tag.putBoolean("CSTBleedBlackVenom", blackVenom || tag.getBoolean("CSTBleedBlackVenom"));
        tag.putUUID("CSTBleedOwner", owner.getUUID());
        tag.remove("CSTBloodPactBleed");
        tag.remove("CSTTrueAssassinBleed");
        tag.remove("CSTBlackVenom");
        String announceKey = "CSTMirrorBleedAnnounce_" + owner.getUUID();
        boolean milestone = tier == 1 || (tier > oldTier && (tier == 5 || tier == 10));
        if (milestone || tag.getInt(announceKey) <= target.tickCount) {
            tag.putInt(announceKey, target.tickCount + 120);
            sendSkillLine(owner, label + " Tier " + tier);
        }
        if (this.level() instanceof ServerLevel level) {
            level.sendParticles(blackVenom ? ParticleTypes.WITCH : ParticleTypes.DAMAGE_INDICATOR, target.getX(), target.getY() + target.getBbHeight() * 0.65D, target.getZ(), blackVenom ? 34 : 26, 0.42D, 0.35D, 0.42D, 0.08D);
            level.playSound(null, target.blockPosition(), blackVenom ? SoundEvents.SPIDER_HURT : SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 0.9F, blackVenom ? 0.75F : 1.35F);
        }
    }

    private void callMirrorLightning(LivingEntity target) {
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt != null) {
            bolt.moveTo(target.getX(), target.getY(), target.getZ());
            bolt.setVisualOnly(true);
            level.addFreshEntity(bolt);
        }
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, target.getX(), target.getY() + target.getBbHeight() * 0.55D, target.getZ(), 52, 0.45D, 0.55D, 0.45D, 0.14D);
        level.playSound(null, target.blockPosition(), SoundEvents.TRIDENT_THUNDER, SoundSource.PLAYERS, 1.1F, 1.45F);
    }

    private void mirrorTigerClaw(ServerPlayer owner, LivingEntity killed, float damage) {
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        AABB area = killed.getBoundingBox().inflate(2.0D);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity != this && entity != owner && entity != killed && entity.isAlive() && isPveEnemy(entity))) {
            entity.hurt(this.damageSources().mobAttack(this), damage);
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 35, 0, true, false));
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, entity.getX(), entity.getY() + entity.getBbHeight() * 0.55D, entity.getZ(), 12, 0.32D, 0.32D, 0.32D, 0.03D);
        }
        level.playSound(null, killed.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.9F, 1.25F);
    }

    void castRandomCopiedSkill(ServerPlayer owner, LivingEntity target) {
        ArrayList<Integer> choices = new ArrayList<>();
        if (has(owner, "rogue_shadow_step_passive") && this.tickCount >= shadowStepCooldown) choices.add(1);
        if (has(owner, "rogue_smoke_veil_passive") && this.tickCount >= smokeVeilCooldown) choices.add(2);
        if (has(owner, "rogue_silent_needle_passive") && this.tickCount >= silentNeedleCooldown) choices.add(3);
        if (has(owner, "rogue_saboteurs_mark_passive") && this.tickCount >= saboteurCooldown) choices.add(4);
        if (has(owner, "rogue_specter_recall_passive") && this.tickCount >= specterCooldown) choices.add(5);
        if (has(owner, "rogue_poison_bloom_passive") && this.tickCount >= poisonBloomCooldown) choices.add(6);
        if (has(owner, "rogue_final_whisper_passive") && target.getHealth() <= target.getMaxHealth() * 0.50F && this.tickCount >= finalWhisperCooldown) choices.add(7);
        if (has(owner, "rogue_evasive_dodge_passive") && this.tickCount >= evasiveDodgeCooldown) choices.add(8);
        if (has(owner, "rogue_kill_all_at_once_passive") && target.getHealth() <= target.getMaxHealth() * 0.20F && this.tickCount >= killAllCooldown) choices.add(9);
        if (has(owner, "rogue_executor_passive") && target.getHealth() <= target.getMaxHealth() * 0.20F && this.tickCount >= executorCooldown) choices.add(10);
        if (has(owner, "rogue_pirate_armada_passive") && meleeHits % 5 == 0 && this.tickCount >= pirateArmadaCooldown) choices.add(11);
        if (has(owner, "rogue_afterimage_massacre_passive") && this.tickCount >= afterimageCooldown) choices.add(12);
        if (has(owner, "rogue_dazzling_cut_passive") && this.tickCount >= dazzlingCooldown) choices.add(13);
        if (has(owner, "rogue_thorned_rose_passive") && meleeHits % 9 == 0 && this.tickCount >= thornedRoseCooldown) choices.add(14);
        if (has(owner, "rogue_ninjutsu_passive") && this.tickCount >= ninjutsuCooldown) choices.add(15);
        if (choices.isEmpty()) {
            return;
        }
        switch (choices.get(this.getRandom().nextInt(choices.size()))) {
            case 1 -> mirrorShadowStep(owner, target);
            case 2 -> mirrorSmokeVeil(owner);
            case 3 -> mirrorSilentNeedle(owner, target);
            case 4 -> mirrorSaboteurMark(owner, target);
            case 5 -> mirrorSpecterRecall(owner);
            case 6 -> mirrorPoisonBloom(owner, target);
            case 7 -> mirrorFinalWhisper(owner, target);
            case 8 -> mirrorEvasiveDodge(owner);
            case 9 -> mirrorKillAllAtOnce(owner, target);
            case 10 -> mirrorExecutor(owner, target);
            case 11 -> mirrorPirateArmada(owner, target);
            case 12 -> mirrorAfterimageMassacre(owner, target);
            case 13 -> mirrorDazzlingCut(owner, target);
            case 14 -> mirrorThornedRose(owner, target);
            case 15 -> mirrorNinjutsu(owner, target);
            default -> {}
        }
    }

    private boolean has(ServerPlayer owner, String passive) {
        return SkillTreeServer.hasEquippedPassive(owner, passive);
    }

    void tickCopiedSkillStates(ServerPlayer owner, LivingEntity target) {
        if (killAllRemaining > 0) {
            LivingEntity next = targetFromId(killAllTarget);
            if (next == null || !next.isAlive()) {
                next = randomPveNear(this, 8.0D, null);
            }
            if (next == null) {
                killAllRemaining = 0;
            } else {
                killAllTarget = next.getUUID();
                if (killAllPhase == 0) {
                    this.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 16, 0, true, false));
                    int blinkTicks = 4;
                    Vec3 from = this.position().add(0.0D, this.getBbHeight() * 0.5D, 0.0D);
                    Vec3 to = next.position().add(0.0D, next.getBbHeight() * 0.55D, 0.0D);
                    double progress = Math.max(0.08D, Math.min(1.0D, (blinkTicks - (killAllPhaseEnd - this.tickCount)) / (double) blinkTicks));
                    Vec3 stepPoint = from.add(to.subtract(from).scale(progress));
                    this.teleportTo(stepPoint.x, Math.max(next.getY(), stepPoint.y - this.getBbHeight() * 0.5D), stepPoint.z);
                    this.hurtMarked = true;
                    slashLine(from, to, ParticleTypes.REVERSE_PORTAL);
                    if (this.tickCount >= killAllPhaseEnd) {
                        Vec3 look = next.getLookAngle();
                        if (look.horizontalDistanceSqr() < 0.001D) {
                            look = this.getLookAngle();
                        }
                        this.teleportTo(next.getX() - look.x * 0.75D, next.getY(), next.getZ() - look.z * 0.75D);
                        killAllPhase = 1;
                        killAllPhaseEnd = this.tickCount + 2;
                        ((ServerLevel) this.level()).playSound(null, next.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.25F, 1.65F);
                    }
                } else if (this.tickCount >= killAllPhaseEnd) {
                    mirrorSkillHit(owner, next, getMirrorDamage() * 2.0F, ParticleTypes.SWEEP_ATTACK, "Mirror Kill All");
                    killAllRemaining--;
                    LivingEntity jump = randomPveNear(next, 8.0D, next.getUUID());
                    if (jump == null && next.isAlive()) {
                        jump = next;
                    }
                    killAllTarget = jump == null ? null : jump.getUUID();
                    killAllPhase = 0;
                    killAllPhaseEnd = this.tickCount + 4;
                }
            }
        }
        if (barrageShells > 0 && this.tickCount >= barrageNextTick) {
            LivingEntity barrage = targetFromId(barrageTarget);
            if (barrage == null || !barrage.isAlive()) {
                barrageShells = 0;
            } else {
                barrageShells--;
                barrageNextTick = this.tickCount + 6;
                mirrorExplosion(owner, barrage, Math.max(1.0F, getMirrorDamage() * 0.50F), 4.0D, ParticleTypes.EXPLOSION);
            }
        }
        if (afterimageEndTick > this.tickCount && this.tickCount >= afterimageNextTick) {
            afterimageNextTick = this.tickCount + 20;
            for (int i = 0; i < 6; i++) {
                LivingEntity mark = findNearestPveEnemy();
                if (mark != null) {
                    double angle = Math.PI * 2.0D * i / 6.0D;
                    Vec3 from = mark.position().add(Math.cos(angle) * 2.0D, 1.0D, Math.sin(angle) * 2.0D);
                    slashLine(from, mark.position().add(0.0D, 1.0D, 0.0D), ParticleTypes.REVERSE_PORTAL);
                    mirrorSkillHit(owner, mark, getMirrorDamage() * 0.90F, ParticleTypes.REVERSE_PORTAL, "Mirror Afterimage");
                }
            }
        }
        if (ninjutsuEndTick > this.tickCount) {
            tickNinjutsuClones(owner);
        } else if (ninjutsuEndTick > 0 && this.tickCount >= ninjutsuEndTick) {
            discardNinjutsuClones();
            ninjutsuEndTick = 0;
        }
        if (thornedRoseEndTick > this.tickCount) {
            tickMirrorThornedRose(owner);
        }
    }

    private LivingEntity targetFromId(UUID id) {
        if (id == null || !(this.level() instanceof ServerLevel level)) {
            return null;
        }
        Entity entity = level.getEntity(id);
        return entity instanceof LivingEntity living ? living : null;
    }

    private void mirrorShadowStep(ServerPlayer owner, LivingEntity target) {
        shadowStepCooldown = this.tickCount + 120;
        teleportNear(target, -1.4D);
        this.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 80, 0, true, false));
        sendSkillLine(owner, "Mirror Shadow Step");
        ((ServerLevel) this.level()).sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 1.0D, this.getZ(), 42, 0.35D, 0.55D, 0.35D, 0.08D);
    }

    private void mirrorSmokeVeil(ServerPlayer owner) {
        smokeVeilCooldown = this.tickCount + 240;
        ServerLevel level = (ServerLevel) this.level();
        sendSkillLine(owner, "Mirror Smoke Veil");
        this.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 120, 0, true, false));
        this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 120, 2, true, false));
        level.sendParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE, this.getX(), this.getY() + 0.7D, this.getZ(), 120, 2.2D, 0.8D, 2.2D, 0.025D);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(4.5D), entity -> entity.isAlive() && isPveEnemy(entity))) {
            entity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 90, 0, true, false));
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 90, 2, true, false));
        }
    }

    private void mirrorSilentNeedle(ServerPlayer owner, LivingEntity target) {
        silentNeedleCooldown = this.tickCount + 120;
        sendSkillLine(owner, "Mirror Silent Needle");
        target.addEffect(new MobEffectInstance(MobEffects.POISON, 160, 2, true, false));
        mirrorSkillHit(owner, target, getMirrorDamage() * 0.85F, ParticleTypes.WITCH, "Mirror Silent Needle");
    }

    private void mirrorSaboteurMark(ServerPlayer owner, LivingEntity target) {
        saboteurCooldown = this.tickCount + 220;
        saboteurMark = target.getUUID();
        sendSkillLine(owner, "Mirror Saboteur's Mark");
        target.addEffect(new MobEffectInstance(MobEffects.GLOWING, 260, 0, true, false));
        ((ServerLevel) this.level()).sendParticles(ParticleTypes.SMOKE, target.getX(), target.getY() + target.getBbHeight(), target.getZ(), 40, 0.4D, 0.45D, 0.4D, 0.04D);
    }

    private void mirrorSpecterRecall(ServerPlayer owner) {
        specterCooldown = this.tickCount + 500;
        Vec3 pos = owner.position().subtract(owner.getLookAngle().normalize().scale(1.4D));
        this.teleportTo(pos.x, owner.getY(), pos.z);
        this.heal(6.0F);
        sendSkillLine(owner, "Mirror Specter Recall");
        ((ServerLevel) this.level()).sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 1.0D, this.getZ(), 50, 0.4D, 0.6D, 0.4D, 0.08D);
    }

    private void mirrorPoisonBloom(ServerPlayer owner, LivingEntity target) {
        poisonBloomCooldown = this.tickCount + 160;
        sendSkillLine(owner, "Mirror Poison Bloom");
        ServerLevel level = (ServerLevel) this.level();
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate(3.0D), entity -> entity.isAlive() && isPveEnemy(entity))) {
            entity.addEffect(new MobEffectInstance(MobEffects.POISON, 120, 1, true, false));
            entity.hurt(this.damageSources().magic(), getMirrorDamage() * 0.45F);
        }
        level.sendParticles(ParticleTypes.SPORE_BLOSSOM_AIR, target.getX(), target.getY() + 0.8D, target.getZ(), 70, 1.3D, 0.65D, 1.3D, 0.04D);
    }

    private void mirrorFinalWhisper(ServerPlayer owner, LivingEntity target) {
        finalWhisperCooldown = this.tickCount + 300;
        sendSkillLine(owner, "Mirror Final Whisper");
        teleportNear(target, -1.0D);
        float mult = target.getHealth() <= target.getMaxHealth() * 0.50F ? 8.0F : 1.65F;
        mirrorSkillHit(owner, target, getMirrorDamage() * mult, ParticleTypes.SOUL, "Mirror Final Whisper");
        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 200, 255, true, false));
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200, 2, true, false));
    }

    private void mirrorEvasiveDodge(ServerPlayer owner) {
        evasiveDodgeCooldown = this.tickCount + 180;
        sendSkillLine(owner, "Mirror Evasive Dodge");
        this.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 100, 1, true, false));
        this.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 2, true, false));
    }

    private void mirrorKillAllAtOnce(ServerPlayer owner, LivingEntity target) {
        killAllCooldown = this.tickCount + 500;
        killAllTarget = target.getUUID();
        killAllRemaining = 33;
        killAllNextTick = this.tickCount;
        killAllPhase = 0;
        killAllPhaseEnd = this.tickCount + 4;
        this.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 20, 0, true, false));
        sendSkillLine(owner, "Mirror Kill All At Once");
        ((ServerLevel) this.level()).playSound(null, this.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.1F, 1.55F);
    }

    private void mirrorExecutor(ServerPlayer owner, LivingEntity target) {
        executorCooldown = this.tickCount + 260;
        sendSkillLine(owner, "Mirror Executor");
        float damage = target.getHealth() <= target.getMaxHealth() * 0.20F ? target.getHealth() + target.getAbsorptionAmount() + 30.0F : getMirrorDamage() * 9.50F;
        mirrorSkillHit(owner, target, damage, ParticleTypes.SWEEP_ATTACK, "Mirror Executor");
    }

    private void mirrorPirateArmada(ServerPlayer owner, LivingEntity target) {
        pirateArmadaCooldown = this.tickCount + 420;
        barrageTarget = target.getUUID();
        barrageShells = 12;
        barrageNextTick = this.tickCount + 4;
        sendSkillLine(owner, "Mirror Pirate Armada");
    }

    private void mirrorAfterimageMassacre(ServerPlayer owner, LivingEntity target) {
        afterimageCooldown = this.tickCount + 300;
        afterimageEndTick = this.tickCount + 200;
        afterimageNextTick = this.tickCount;
        sendSkillLine(owner, "Mirror Afterimage Massacre");
        ((ServerLevel) this.level()).sendParticles(ParticleTypes.REVERSE_PORTAL, target.getX(), target.getY() + 1.0D, target.getZ(), 80, 1.2D, 0.8D, 1.2D, 0.09D);
    }

    private void mirrorDazzlingCut(ServerPlayer owner, LivingEntity target) {
        dazzlingCooldown = this.tickCount + 240;
        sendSkillLine(owner, "Mirror Dazzling Cut");
        Vec3 dir = new Vec3(this.getLookAngle().x, 0.0D, this.getLookAngle().z);
        if (dir.lengthSqr() < 0.001D) {
            dir = target.position().subtract(this.position());
        }
        dir = new Vec3(dir.x, 0.0D, dir.z).normalize();
        Vec3 from = this.position();
        Vec3 to = from;
        double traveled = 0.0D;
        while (traveled < 24.0D) {
            Vec3 step = dir.scale(0.65D);
            if (!this.level().noCollision(this, this.getBoundingBox().move(step.x, 0.0D, step.z))) {
                break;
            }
            to = to.add(step);
            traveled += 0.65D;
        }
        ServerLevel level = (ServerLevel) this.level();
        Set<UUID> hit = new HashSet<>();
        int steps = Math.max(1, (int) Math.ceil(from.distanceTo(to) / 0.75D));
        for (int i = 0; i <= steps; i++) {
            Vec3 point = from.lerp(to, i / (double) steps).add(0.0D, 0.8D, 0.0D);
            level.sendParticles(ParticleTypes.SMOKE, point.x, point.y, point.z, 18, 0.35D, 0.25D, 0.35D, 0.06D);
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, point.x, point.y, point.z, 4, 0.22D, 0.18D, 0.22D, 0.02D);
            AABB cut = new AABB(point.x - 2.0D, point.y - 1.7D, point.z - 2.0D, point.x + 2.0D, point.y + 1.7D, point.z + 2.0D);
            for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, cut, entity -> entity.isAlive() && isPveEnemy(entity) && !hit.contains(entity.getUUID()))) {
                hit.add(entity.getUUID());
                entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 255, true, false));
                entity.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 2, true, false));
                mirrorSkillHit(owner, entity, getMirrorDamage() * 7.0F, ParticleTypes.CRIT, "Mirror Dazzling Cut");
        if (has(owner, "rogue_thunder_bite_passive")) {
            callMirrorLightning(entity);
            entity.hurt(this.damageSources().magic(), Math.max(2.0F, getMirrorDamage() * 1.5F));
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, entity.getX(), entity.getY() + entity.getBbHeight() * 0.65D, entity.getZ(), 30, 0.42D, 0.5D, 0.42D, 0.12D);
                }
                Vec3 away = entity.position().subtract(point);
                if (away.lengthSqr() < 0.001D) {
                    away = new Vec3(-dir.z, 0.0D, dir.x);
                }
                away = new Vec3(away.x, 0.0D, away.z).normalize();
                entity.push(away.x * 2.2D, 0.42D, away.z * 2.2D);
                entity.hurtMarked = true;
            }
        }
        if (has(owner, "rogue_thunder_bite_passive")) {
            Vec3 dash = to.subtract(from);
            fakeFloorPath(from, dash, Math.max(1.0D, dash.horizontalDistance()), 2.15D, 160,
                    List.of(Blocks.BLACKSTONE.defaultBlockState(), Blocks.COBBLESTONE.defaultBlockState(), Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), Blocks.YELLOW_CONCRETE.defaultBlockState(), Blocks.GLOWSTONE.defaultBlockState()), 0.66D);
        }
        level.sendParticles(ParticleTypes.FLASH, from.x, from.y + 1.0D, from.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        this.teleportTo(to.x, this.getY(), to.z);
        this.hurtMarked = true;
        slashLine(from.add(0.0D, 1.0D, 0.0D), to.add(0.0D, 1.0D, 0.0D), ParticleTypes.SWEEP_ATTACK);
        level.playSound(null, this.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 1.2F, 1.75F);
    }

    private void mirrorThornedRose(ServerPlayer owner, LivingEntity target) {
        thornedRoseCooldown = this.tickCount + 300;
        sendSkillLine(owner, "Mirror Thorned Rose");
        Vec3 look = target.position().subtract(this.position());
        if (look.horizontalDistanceSqr() < 0.001D) {
            look = this.getLookAngle();
        }
        look = new Vec3(look.x, 0.0D, look.z).normalize();
        Vec3 right = new Vec3(-look.z, 0.0D, look.x).normalize();
        Vec3 origin = this.position();
        double halfBase = 4.5D;
        double height = Math.sqrt(81.0D - halfBase * halfBase);
        thornedRoseOrigin = origin;
        thornedRoseLeft = origin.add(right.scale(-halfBase));
        thornedRoseRight = origin.add(right.scale(halfBase));
        thornedRoseApex = origin.add(look.scale(height));
        thornedRoseDamage = Math.max(getMirrorDamage(), (float) this.getAttributeValue(Attributes.ATTACK_DAMAGE)) * 3.0F;
        thornedRosePhase = 0;
        thornedRoseNextTick = this.tickCount + 1;
        thornedRoseEndTick = this.tickCount + 36;
        fakeFloorTriangle(thornedRoseOrigin, thornedRoseLeft, thornedRoseRight, thornedRoseApex, 100,
                List.of(Blocks.PINK_PETALS.defaultBlockState(), Blocks.CHERRY_LEAVES.defaultBlockState(), Blocks.CHERRY_PLANKS.defaultBlockState(), Blocks.PINK_WOOL.defaultBlockState(), Blocks.FLOWERING_AZALEA_LEAVES.defaultBlockState()));
        drawMirrorThornedRoseEdges();
        roseBlink(thornedRoseOrigin, thornedRoseLeft);
        ((ServerLevel) this.level()).sendParticles(ParticleTypes.CHERRY_LEAVES, origin.x, origin.y + 0.25D, origin.z, 130, 3.2D, 0.15D, 3.2D, 0.05D);
    }

    private void tickMirrorThornedRose(ServerPlayer owner) {
        if (thornedRoseOrigin == null || thornedRoseLeft == null || thornedRoseRight == null || thornedRoseApex == null) {
            thornedRoseEndTick = 0;
            return;
        }
        if (this.tickCount < thornedRoseNextTick) {
            drawMirrorThornedRoseEdges();
            return;
        }
        if (thornedRosePhase == 0) {
            thornedRoseSlash(owner, thornedRoseLeft, thornedRoseApex);
            thornedRoseNextTick = this.tickCount + 5;
            thornedRosePhase++;
        } else if (thornedRosePhase == 1) {
            thornedRoseSlash(owner, thornedRoseApex, thornedRoseRight);
            thornedRoseNextTick = this.tickCount + 5;
            thornedRosePhase++;
        } else if (thornedRosePhase == 2) {
            thornedRoseSlash(owner, thornedRoseRight, thornedRoseLeft);
            thornedRoseNextTick = this.tickCount + 4;
            thornedRosePhase++;
        } else {
            roseBlink(this.position(), thornedRoseOrigin);
            this.teleportTo(thornedRoseOrigin.x, thornedRoseOrigin.y, thornedRoseOrigin.z);
            this.hurtMarked = true;
            ((ServerLevel) this.level()).sendParticles(ParticleTypes.FLASH, thornedRoseOrigin.x, thornedRoseOrigin.y + 1.0D, thornedRoseOrigin.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
            ((ServerLevel) this.level()).playSound(null, this.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, 1.7F);
            thornedRoseEndTick = 0;
        }
    }

    private void thornedRoseSlash(ServerPlayer owner, Vec3 from, Vec3 to) {
        ServerLevel level = (ServerLevel) this.level();
        roseBlink(from, to);
        drawMirrorThornedRoseEdges();
        AABB area = new AABB(
                Math.min(Math.min(thornedRoseLeft.x, thornedRoseRight.x), thornedRoseApex.x) - 1.4D,
                thornedRoseOrigin.y - 1.6D,
                Math.min(Math.min(thornedRoseLeft.z, thornedRoseRight.z), thornedRoseApex.z) - 1.4D,
                Math.max(Math.max(thornedRoseLeft.x, thornedRoseRight.x), thornedRoseApex.x) + 1.4D,
                thornedRoseOrigin.y + 3.0D,
                Math.max(Math.max(thornedRoseLeft.z, thornedRoseRight.z), thornedRoseApex.z) + 1.4D
        );
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity.isAlive() && isPveEnemy(entity))) {
            if (!insideTriangle2D(entity.position(), thornedRoseLeft, thornedRoseRight, thornedRoseApex)) {
                continue;
            }
            mirrorSkillHit(owner, entity, Math.max(3.0F, thornedRoseDamage + entity.getMaxHealth() * 0.30F), ParticleTypes.CHERRY_LEAVES, "Mirror Thorned Rose");
            entity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 2, true, false));
        }
        for (int i = 0; i < 42; i++) {
            double a = this.getRandom().nextDouble();
            double b = this.getRandom().nextDouble();
            if (a + b > 1.0D) {
                a = 1.0D - a;
                b = 1.0D - b;
            }
            Vec3 point = thornedRoseLeft.add(thornedRoseRight.subtract(thornedRoseLeft).scale(a)).add(thornedRoseApex.subtract(thornedRoseLeft).scale(b)).add(0.0D, 0.18D + this.getRandom().nextDouble() * 1.2D, 0.0D);
            level.sendParticles(this.getRandom().nextBoolean() ? ParticleTypes.SWEEP_ATTACK : ParticleTypes.CHERRY_LEAVES, point.x, point.y, point.z, 2, 0.15D, 0.14D, 0.15D, 0.02D);
        }
        level.playSound(null, this.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 1.25F, 1.7F + thornedRosePhase * 0.12F);
        level.playSound(null, this.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.65F, 1.85F);
    }

    private void roseBlink(Vec3 from, Vec3 to) {
        ServerLevel level = (ServerLevel) this.level();
        Vec3 delta = to.subtract(from);
        int steps = Math.max(2, (int) Math.ceil(delta.horizontalDistance() / 0.6D));
        for (int i = 1; i <= steps; i++) {
            Vec3 point = from.lerp(to, i / (double) steps);
            Vec3 eye = point.add(0.0D, 1.0D, 0.0D);
            level.sendParticles(ParticleTypes.SWEEP_ATTACK, eye.x, eye.y, eye.z, 3, 0.18D, 0.12D, 0.18D, 0.01D);
            level.sendParticles(ParticleTypes.CHERRY_LEAVES, eye.x, eye.y, eye.z, 2, 0.2D, 0.18D, 0.2D, 0.02D);
            if (i % 4 == 0) {
                level.playSound(null, new BlockPos((int) point.x, (int) point.y, (int) point.z), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.55F, 1.6F + this.getRandom().nextFloat() * 0.28F);
            }
        }
        slashLine(from.add(0.0D, 1.0D, 0.0D), to.add(0.0D, 1.0D, 0.0D), ParticleTypes.SWEEP_ATTACK);
        slashLine(from.add(0.0D, 1.18D, 0.0D), to.add(0.0D, 1.18D, 0.0D), ParticleTypes.CHERRY_LEAVES);
        this.teleportTo(to.x, this.getY(), to.z);
        this.hurtMarked = true;
    }

    private void drawMirrorThornedRoseEdges() {
        if (thornedRoseLeft == null || thornedRoseRight == null || thornedRoseApex == null) {
            return;
        }
        slashLine(thornedRoseLeft.add(0.0D, 0.9D, 0.0D), thornedRoseApex.add(0.0D, 0.9D, 0.0D), ParticleTypes.CHERRY_LEAVES);
        slashLine(thornedRoseApex.add(0.0D, 0.9D, 0.0D), thornedRoseRight.add(0.0D, 0.9D, 0.0D), ParticleTypes.CHERRY_LEAVES);
        slashLine(thornedRoseRight.add(0.0D, 0.9D, 0.0D), thornedRoseLeft.add(0.0D, 0.9D, 0.0D), ParticleTypes.SWEEP_ATTACK);
    }

    private boolean insideTriangle2D(Vec3 p, Vec3 a, Vec3 b, Vec3 c) {
        double d1 = triangleSign2D(p, a, b);
        double d2 = triangleSign2D(p, b, c);
        double d3 = triangleSign2D(p, c, a);
        boolean hasNeg = d1 < 0.0D || d2 < 0.0D || d3 < 0.0D;
        boolean hasPos = d1 > 0.0D || d2 > 0.0D || d3 > 0.0D;
        return !(hasNeg && hasPos);
    }

    private double triangleSign2D(Vec3 p1, Vec3 p2, Vec3 p3) {
        return (p1.x - p3.x) * (p2.z - p3.z) - (p2.x - p3.x) * (p1.z - p3.z);
    }

    private void mirrorNinjutsu(ServerPlayer owner, LivingEntity target) {
        ninjutsuCooldown = this.tickCount + 360;
        ninjutsuEndTick = this.tickCount + 400;
        ninjutsuNextTick = this.tickCount;
        sendSkillLine(owner, "Mirror Ninjutsu");
        ServerLevel level = (ServerLevel) this.level();
        discardNinjutsuClones();
        for (int i = 0; i < 4; i++) {
            double angle = Math.PI * 2.0D * i / 4.0D;
            Vec3 point = target.position().add(Math.cos(angle) * 1.7D, 0.0D, Math.sin(angle) * 1.7D);
            ArmorStand clone = EntityType.ARMOR_STAND.create(level);
            if (clone == null) {
                continue;
            }
            clone.moveTo(point.x, target.getY(), point.z, this.getYRot(), this.getXRot());
            clone.setCustomName(Component.literal(owner.getName().getString() + "'s Mirror Shinobi").withStyle(ChatFormatting.DARK_PURPLE));
            clone.setCustomNameVisible(false);
            clone.setNoGravity(true);
            clone.setSilent(true);
            clone.setShowArms(true);
            clone.setNoBasePlate(true);
            clone.setHealth(1.0F);
            CompoundTag tag = clone.getPersistentData();
            tag.putBoolean("CSTSummonedFighter", true);
            tag.putBoolean("CSTMirrorNinjutsu", true);
            tag.putUUID("CSTMirrorOwner", owner.getUUID());
            tag.putUUID("CSTMirrorSelf", this.getUUID());
            tag.putInt("CSTSummonMaxHP", 18);
            tag.putInt("CSTSummonHP", 18);
            tag.putInt("CSTMirrorNinjutsuEnd", this.tickCount + 400);
            tag.putInt("CSTMirrorNinjutsuNextAttack", this.tickCount + 4 + i * 3);
            copyGearToStand(owner, clone);
            level.addFreshEntity(clone);
            ninjutsuCloneIds.add(clone.getUUID());
            level.sendParticles(ParticleTypes.LARGE_SMOKE, point.x, point.y + 1.0D, point.z, 48, 0.35D, 0.5D, 0.35D, 0.09D);
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, point.x, point.y + 1.0D, point.z, 32, 0.32D, 0.42D, 0.32D, 0.08D);
            slashLine(point.add(0.0D, 1.0D, 0.0D), target.position().add(0.0D, 1.0D, 0.0D), ParticleTypes.SWEEP_ATTACK);
        }
        mirrorSkillHit(owner, target, getMirrorDamage() * 3.0F, ParticleTypes.SMOKE, "Mirror Ninjutsu");
        target.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 0, true, false));
    }

    private void tickNinjutsuClones(ServerPlayer owner) {
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        ninjutsuCloneIds.removeIf(id -> {
            Entity raw = level.getEntity(id);
            if (!(raw instanceof ArmorStand clone) || !clone.isAlive() || this.tickCount >= ninjutsuEndTick) {
                if (raw != null) {
                    raw.discard();
                }
                return true;
            }
            LivingEntity target = nearestPveEnemyFrom(clone, 20.0D);
            if (target == null) {
                level.sendParticles(ParticleTypes.SMOKE, clone.getX(), clone.getY() + 1.0D, clone.getZ(), 3, 0.12D, 0.2D, 0.12D, 0.01D);
                return false;
            }
            faceStand(clone, target);
            if (clone.distanceTo(target) > 5.0F && clone.tickCount % 18 == 0) {
                Vec3 behind = target.position().subtract(target.getLookAngle().normalize().scale(1.8D));
                clone.teleportTo(behind.x, target.getY(), behind.z);
                level.sendParticles(ParticleTypes.LARGE_SMOKE, clone.getX(), clone.getY() + 0.8D, clone.getZ(), 42, 0.45D, 0.45D, 0.45D, 0.08D);
                level.playSound(null, clone.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.8F, 1.35F);
            } else if (clone.distanceTo(target) > 2.5F) {
                moveStandToward(clone, target.position(), 0.55D);
                if (clone.tickCount % 5 == 0) {
                    level.sendParticles(ParticleTypes.REVERSE_PORTAL, clone.getX(), clone.getY() + 1.0D, clone.getZ(), 6, 0.16D, 0.25D, 0.16D, 0.04D);
                }
            }
            CompoundTag tag = clone.getPersistentData();
            if (clone.distanceTo(target) <= 3.0F && this.tickCount >= tag.getInt("CSTMirrorNinjutsuNextAttack")) {
                tag.putInt("CSTMirrorNinjutsuNextAttack", this.tickCount + 16);
                Vec3 from = clone.position().add(0.0D, 1.0D, 0.0D);
                Vec3 to = target.position().add(0.0D, target.getBbHeight() * 0.55D, 0.0D);
                slashLine(from, to, ParticleTypes.SWEEP_ATTACK);
                slashLine(from, to, ParticleTypes.REVERSE_PORTAL);
                target.hurt(this.damageSources().mobAttack(this), Math.max(6.0F, getMirrorDamage()));
                applyMirrorStackingBleed(owner, target, "Mirror Ninjutsu Bleed", false);
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 2, true, false));
                level.sendParticles(ParticleTypes.LARGE_SMOKE, target.getX(), target.getY() + target.getBbHeight() * 0.55D, target.getZ(), 18, 0.35D, 0.35D, 0.35D, 0.08D);
                level.playSound(null, target.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, 0.9F, 1.5F);
            }
            return false;
        });
    }

    private void discardNinjutsuClones() {
        if (this.level() instanceof ServerLevel level) {
            for (UUID id : ninjutsuCloneIds) {
                Entity raw = level.getEntity(id);
                if (raw != null) {
                    level.sendParticles(ParticleTypes.POOF, raw.getX(), raw.getY() + 1.0D, raw.getZ(), 18, 0.32D, 0.45D, 0.32D, 0.04D);
                    raw.discard();
                }
            }
        }
        ninjutsuCloneIds.clear();
    }

    private void copyGearToStand(ServerPlayer owner, ArmorStand stand) {
        stand.setItemSlot(EquipmentSlot.HEAD, owner.getItemBySlot(EquipmentSlot.HEAD).copy());
        stand.setItemSlot(EquipmentSlot.CHEST, owner.getItemBySlot(EquipmentSlot.CHEST).copy());
        stand.setItemSlot(EquipmentSlot.LEGS, owner.getItemBySlot(EquipmentSlot.LEGS).copy());
        stand.setItemSlot(EquipmentSlot.FEET, owner.getItemBySlot(EquipmentSlot.FEET).copy());
        stand.setItemSlot(EquipmentSlot.MAINHAND, owner.getMainHandItem().copy());
        stand.setItemSlot(EquipmentSlot.OFFHAND, owner.getOffhandItem().copy());
    }

    private LivingEntity nearestPveEnemyFrom(Entity from, double radius) {
        if (!(this.level() instanceof ServerLevel level)) {
            return null;
        }
        AABB area = from.getBoundingBox().inflate(radius);
        LivingEntity best = null;
        double bestDist = Double.MAX_VALUE;
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, area, entity -> entity.isAlive() && isPveEnemy(entity))) {
            double dist = entity.distanceToSqr(from);
            if (dist < bestDist) {
                bestDist = dist;
                best = entity;
            }
        }
        return best;
    }

    private void moveStandToward(ArmorStand stand, Vec3 target, double speed) {
        Vec3 move = target.subtract(stand.position());
        if (move.horizontalDistanceSqr() <= 0.01D) {
            return;
        }
        Vec3 step = new Vec3(move.x, 0.0D, move.z).normalize().scale(speed);
        stand.teleportTo(stand.getX() + step.x, stand.getY(), stand.getZ() + step.z);
        stand.setYRot((float) (Math.atan2(-step.x, step.z) * 180.0D / Math.PI));
    }

    private void faceStand(ArmorStand stand, LivingEntity target) {
        Vec3 dir = target.position().subtract(stand.position());
        if (dir.horizontalDistanceSqr() > 0.001D) {
            stand.setYRot((float) (Math.atan2(-dir.x, dir.z) * 180.0D / Math.PI));
        }
    }

    private void fakeFloorCircle(Vec3 center, double radius, int durationTicks, List<BlockState> palette, double chance) {
        ArrayList<BlockPos> blocks = new ArrayList<>();
        int r = (int) Math.ceil(radius);
        double radiusSq = radius * radius;
        for (int dx = -r; dx <= r; dx++) {
            for (int dz = -r; dz <= r; dz++) {
                double distSq = dx * dx + dz * dz;
                if (distSq > radiusSq || this.getRandom().nextDouble() > chance) {
                    continue;
                }
                BlockPos floor = findMirrorFloor((int) Math.floor(center.x) + dx, (int) Math.floor(center.y), (int) Math.floor(center.z) + dz);
                if (floor != null) {
                    blocks.add(floor);
                }
            }
        }
        startMirrorFakeFloor(center, blocks, palette, durationTicks);
    }

    private void fakeFloorPath(Vec3 start, Vec3 direction, double length, double width, int durationTicks, List<BlockState> palette, double chance) {
        Vec3 dir = new Vec3(direction.x, 0.0D, direction.z);
        if (dir.lengthSqr() < 0.001D) {
            dir = Vec3.directionFromRotation(0.0F, this.getYRot());
        }
        dir = dir.normalize();
        Vec3 right = new Vec3(-dir.z, 0.0D, dir.x).normalize();
        HashSet<BlockPos> seen = new HashSet<>();
        ArrayList<BlockPos> blocks = new ArrayList<>();
        for (double f = 0.0D; f <= length; f += 0.85D) {
            double localWidth = width * (0.65D + this.getRandom().nextDouble() * 0.6D);
            for (double s = -localWidth; s <= localWidth; s += 0.75D) {
                if (this.getRandom().nextDouble() > chance) {
                    continue;
                }
                Vec3 p = start.add(dir.scale(f)).add(right.scale(s + (this.getRandom().nextDouble() - 0.5D) * 0.7D));
                BlockPos floor = findMirrorFloor((int) Math.floor(p.x), (int) Math.floor(start.y), (int) Math.floor(p.z));
                if (floor != null && seen.add(floor)) {
                    blocks.add(floor);
                }
            }
        }
        startMirrorFakeFloor(start.add(dir.scale(length * 0.5D)), blocks, palette, durationTicks);
    }

    private void fakeFloorTriangle(Vec3 origin, Vec3 left, Vec3 right, Vec3 apex, int durationTicks, List<BlockState> palette) {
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
                if (this.getRandom().nextDouble() > chance) {
                    continue;
                }
                BlockPos floor = findMirrorFloor(x, (int) Math.floor(origin.y), z);
                if (floor != null && seen.add(floor)) {
                    blocks.add(floor);
                }
            }
        }
        startMirrorFakeFloor(origin, blocks, palette, durationTicks);
    }

    private void startMirrorFakeFloor(Vec3 center, List<BlockPos> positions, List<BlockState> palette, int durationTicks) {
        if (!(this.level() instanceof ServerLevel level) || positions.isEmpty() || palette.isEmpty()) {
            return;
        }
        int limit = 900;
        ArrayList<MirrorFakeFloorBlock> blocks = new ArrayList<>();
        for (BlockPos pos : positions) {
            if (blocks.size() >= limit) {
                break;
            }
            blocks.add(new MirrorFakeFloorBlock(pos, palette.get(this.getRandom().nextInt(palette.size()))));
        }
        ActiveMirrorFakeFloor floor = new ActiveMirrorFakeFloor(center.x, center.y, center.z, this.tickCount + Math.max(20, durationTicks - 60), this.tickCount + durationTicks, blocks);
        mirrorFakeFloors.add(floor);
        sendMirrorFakeFloor(level, floor, false);
    }

    private void tickMirrorFakeFloors() {
        if (!(this.level() instanceof ServerLevel level) || mirrorFakeFloors.isEmpty()) {
            return;
        }
        mirrorFakeFloors.removeIf(floor -> {
            if (this.tickCount >= floor.endTick) {
                restoreMirrorFakeFloorBlocks(level, floor, floor.blocks.size());
                return true;
            }
            if (this.tickCount >= floor.fadeStartTick && this.tickCount >= floor.nextFadeTick) {
                floor.nextFadeTick = this.tickCount + 4;
                int remainingFadeTicks = Math.max(1, floor.endTick - this.tickCount);
                int batches = Math.max(1, remainingFadeTicks / 4);
                int count = Math.max(1, (int) Math.ceil(floor.blocks.size() / (double) batches));
                restoreMirrorFakeFloorBlocks(level, floor, count);
            } else if (this.tickCount >= floor.nextRefreshTick) {
                floor.nextRefreshTick = this.tickCount + 60;
                sendMirrorFakeFloor(level, floor, false);
            }
            return floor.blocks.isEmpty();
        });
    }

    private void restoreAllMirrorFakeFloors() {
        if (!(this.level() instanceof ServerLevel level)) {
            mirrorFakeFloors.clear();
            return;
        }
        for (ActiveMirrorFakeFloor floor : mirrorFakeFloors) {
            restoreMirrorFakeFloorBlocks(level, floor, floor.blocks.size());
        }
        mirrorFakeFloors.clear();
    }

    private void sendMirrorFakeFloor(ServerLevel level, ActiveMirrorFakeFloor floor, boolean restore) {
        double viewRadiusSq = 128.0D * 128.0D;
        for (ServerPlayer viewer : level.players()) {
            if (viewer.distanceToSqr(floor.x, floor.y, floor.z) > viewRadiusSq) {
                continue;
            }
            for (MirrorFakeFloorBlock block : floor.blocks) {
                BlockState state = restore ? level.getBlockState(block.pos) : block.state;
                viewer.connection.send(new ClientboundBlockUpdatePacket(block.pos, state));
            }
        }
    }

    private void restoreMirrorFakeFloorBlocks(ServerLevel level, ActiveMirrorFakeFloor floor, int count) {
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
                MirrorFakeFloorBlock block = floor.blocks.get(i);
                viewer.connection.send(new ClientboundBlockUpdatePacket(block.pos, level.getBlockState(block.pos)));
            }
        }
        floor.blocks.subList(0, actual).clear();
    }

    private BlockPos findMirrorFloor(int x, int y, int z) {
        if (!(this.level() instanceof ServerLevel level)) {
            return null;
        }
        BlockPos start = new BlockPos(x, y, z);
        for (int dy = 2; dy >= -6; dy--) {
            BlockPos pos = start.offset(0, dy, 0);
            if (!level.getBlockState(pos).isAir() && level.getBlockState(pos.above()).isAir()) {
                return pos;
            }
        }
        return null;
    }

    private void mirrorExplosion(ServerPlayer owner, LivingEntity center, float damage, double radius, net.minecraft.core.particles.ParticleOptions particle) {
        ServerLevel level = (ServerLevel) this.level();
        fakeFloorCircle(center.position(), 2.8D, 140,
                List.of(Blocks.BLACKSTONE.defaultBlockState(), Blocks.CRACKED_STONE_BRICKS.defaultBlockState(), Blocks.COARSE_DIRT.defaultBlockState(), Blocks.SOUL_SOIL.defaultBlockState()), 0.68D);
        level.sendParticles(particle, center.getX(), center.getY() + 0.4D, center.getZ(), 4, 0.25D, 0.25D, 0.25D, 0.0D);
        level.playSound(null, center.blockPosition(), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 0.85F, 1.2F);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, center.getBoundingBox().inflate(radius), entity -> entity.isAlive() && isPveEnemy(entity))) {
            entity.hurt(this.damageSources().mobAttack(this), damage);
            Vec3 away = entity.position().subtract(center.position());
            if (away.lengthSqr() > 0.001D) {
                away = away.normalize();
                entity.push(away.x * 0.75D, 0.25D, away.z * 0.75D);
                entity.hurtMarked = true;
            }
        }
    }

    private void mirrorSkillHit(ServerPlayer owner, LivingEntity target, float damage, net.minecraft.core.particles.ParticleOptions particle, String label) {
        target.hurt(this.damageSources().mobAttack(this), Math.max(1.0F, damage));
        if (mirrorLifeSteal > 0.0F) {
            this.heal(Math.min(6.0F, damage * mirrorLifeSteal));
        }
        ServerLevel level = (ServerLevel) this.level();
        level.sendParticles(particle, target.getX(), target.getY() + target.getBbHeight() * 0.55D, target.getZ(), 34, 0.42D, 0.4D, 0.42D, 0.06D);
        level.playSound(null, target.blockPosition(), SoundEvents.PLAYER_ATTACK_CRIT, SoundSource.PLAYERS, 0.9F, 1.35F);
    }

    private void teleportNear(LivingEntity target, double behindScale) {
        Vec3 look = target.getLookAngle();
        if (look.lengthSqr() < 0.001D) {
            look = new Vec3(0.0D, 0.0D, 1.0D);
        }
        Vec3 pos = target.position().add(look.normalize().scale(behindScale));
        this.teleportTo(pos.x, target.getY(), pos.z);
        this.hurtMarked = true;
    }

    private void slashLine(Vec3 from, Vec3 to, net.minecraft.core.particles.ParticleOptions particle) {
        ServerLevel level = (ServerLevel) this.level();
        Vec3 delta = to.subtract(from);
        int steps = Math.max(2, (int) Math.ceil(delta.length() / 0.5D));
        for (int i = 0; i <= steps; i++) {
            Vec3 p = from.add(delta.scale(i / (double) steps));
            level.sendParticles(particle, p.x, p.y, p.z, 2, 0.04D, 0.04D, 0.04D, 0.02D);
        }
    }

    private void sendSkillLine(ServerPlayer owner, String skill) {
        String clean = skill.startsWith("Mirror ") ? skill.substring("Mirror ".length()) : skill;
        sayNearby(owner, "I've activated " + clean + ".", isRebel() ? ChatFormatting.RED : ChatFormatting.LIGHT_PURPLE);
        ((ServerLevel) this.level()).playSound(null, this.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.75F, 1.55F);
    }

    private void announcePassive(ServerPlayer owner, String key, String line, int cooldownTicks) {
        String tagKey = "CSTMirrorAnnounce_" + key;
        CompoundTag tag = this.getPersistentData();
        if (cooldownTicks > 0 && tag.getInt(tagKey) > this.tickCount) {
            return;
        }
        tag.putInt(tagKey, this.tickCount + Math.max(1, cooldownTicks));
        sayNearby(owner, line, ChatFormatting.LIGHT_PURPLE);
        if (this.level() instanceof ServerLevel level) {
            level.playSound(null, this.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.45F, 1.65F);
        }
    }

    private LivingEntity findNearestPveEnemy() {
        AABB area = this.getBoundingBox().inflate(isRebel() ? 256.0D : 24.0D);
        LivingEntity best = null;
        double bestDistance = Double.MAX_VALUE;
        for (LivingEntity entity : this.level().getEntitiesOfClass(LivingEntity.class, area, entity -> entity.isAlive() && isPveEnemy(entity))) {
            double distance = this.distanceToSqr(entity);
            if (distance < bestDistance) {
                bestDistance = distance;
                best = entity;
            }
        }
        return best;
    }

    private LivingEntity randomPveNear(LivingEntity from, double radius, UUID avoid) {
        ArrayList<LivingEntity> candidates = new ArrayList<>();
        for (LivingEntity entity : this.level().getEntitiesOfClass(LivingEntity.class, from.getBoundingBox().inflate(radius), entity -> entity.isAlive() && isPveEnemy(entity))) {
            if (avoid != null && entity.getUUID().equals(avoid)) {
                continue;
            }
            candidates.add(entity);
        }
        if (candidates.isEmpty() && avoid != null) {
            LivingEntity same = targetFromId(avoid);
            if (same != null && same.isAlive() && same.distanceToSqr(from) <= radius * radius) {
                candidates.add(same);
            }
        }
        if (candidates.isEmpty()) {
            return null;
        }
        return candidates.get(this.getRandom().nextInt(candidates.size()));
    }

    private boolean isPveEnemy(LivingEntity entity) {
        if (isRebel()) {
            return entity instanceof ServerPlayer player && player.isAlive() && !player.isSpectator();
        }
        if (entity == this || entity instanceof MirrorSelfEntity || entity instanceof ServerPlayer) {
            return false;
        }
        return entity.getTags().contains("PVEEnemy")
                || entity.getTags().contains("PVERecruitEnemy")
                || entity.getTags().contains("PVECustomRecruitEnemy")
                || entity.getTeam() != null && "Attacker".equals(entity.getTeam().getName());
    }

    private boolean isSaboteurMarkTarget(LivingEntity target) {
        if (isRebel()) {
            return target instanceof ServerPlayer player && player.isAlive() && !player.isSpectator();
        }
        if (target instanceof ServerPlayer || target instanceof MirrorSelfEntity) {
            return false;
        }
        String key = EntityType.getKey(target.getType()).toString().toLowerCase();
        return isPveEnemy(target)
                || key.contains("recruit")
                || key.contains("siege")
                || key.contains("commander")
                || key.contains("warbrand");
    }

    private void vanish() {
        if (this.level() instanceof ServerLevel level) {
            ServerPlayer owner = getOwnerPlayer();
            if (owner != null && !farewellSaid) {
                farewellSaid = true;
                sayNearby(owner, randomLine(FAREWELL_LINES), ChatFormatting.AQUA);
            }
            level.sendParticles(ParticleTypes.POOF, this.getX(), this.getY() + 1.0D, this.getZ(), 34, 0.45D, 0.55D, 0.45D, 0.06D);
            level.playSound(null, this.blockPosition(), SoundEvents.ILLUSIONER_MIRROR_MOVE, SoundSource.PLAYERS, 0.9F, 0.75F);
        }
        discardNinjutsuClones();
        restoreAllMirrorFakeFloors();
        this.discard();
    }

    private void maybeSpawnRebelSelf() {
        ServerPlayer owner = getOwnerPlayer();
        if (owner == null || isRebel() || rebelRollResolved) {
            return;
        }
        rebelRollResolved = true;
        CompoundTag ownerTag = owner.getPersistentData();
        boolean forced = ownerTag.getBoolean("CSTForceNextRebelSelf");
        if (forced) {
            ownerTag.remove("CSTForceNextRebelSelf");
        } else if (this.getRandom().nextDouble() >= 0.05D) {
            return;
        }
        MirrorSelfEntity rebel = spawnRebelFor(owner);
        if (rebel != null) {
            Component warning = rebel.mimicPrefix(owner)
                    .append(Component.literal("Devastating consequence awakened: Rebel Self has come to replace the original.").withStyle(ChatFormatting.RED));
            for (ServerPlayer player : owner.serverLevel().players()) {
                player.sendSystemMessage(warning);
            }
        }
    }

    private void teleportBackToOwner(ServerPlayer owner) {
        Vec3 side = new Vec3(-owner.getLookAngle().z, 0.0D, owner.getLookAngle().x);
        if (side.lengthSqr() < 0.001D) {
            side = new Vec3(1.0D, 0.0D, 0.0D);
        }
        Vec3 pos = owner.position().add(side.normalize().scale(1.6D));
        if (this.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 1.0D, this.getZ(), 34, 0.42D, 0.55D, 0.42D, 0.08D);
            this.teleportTo(pos.x, owner.getY(), pos.z);
            this.setDeltaMovement(Vec3.ZERO);
            this.hurtMarked = true;
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 1.0D, this.getZ(), 44, 0.48D, 0.62D, 0.48D, 0.08D);
            level.playSound(null, this.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.85F, 1.25F);
        }
    }

    private void sayNearby(ServerPlayer owner, String line, ChatFormatting color) {
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        Component message = mimicPrefix(owner)
                .append(Component.literal(line.replace("{owner}", owner.getName().getString())).withStyle(color));
        double rangeSq = 64.0D * 64.0D;
        for (ServerPlayer player : level.players()) {
            if (player.distanceToSqr(this) <= rangeSq) {
                player.sendSystemMessage(message);
            }
        }
    }

    private void sayAll(ServerPlayer owner, String line, ChatFormatting color) {
        if (!(this.level() instanceof ServerLevel level)) {
            return;
        }
        Component message = mimicPrefix(owner)
                .append(Component.literal(line.replace("{owner}", owner.getName().getString())).withStyle(color));
        for (ServerPlayer player : level.players()) {
            player.sendSystemMessage(message);
        }
    }

    private MutableComponent mimicPrefix(ServerPlayer owner) {
        String name = owner.getName().getString();
        String label = isRebel() ? "Rebel " + name + "'s Mimic" : name + "'s Mimic";
        return Component.literal("[" + label + "] ").withStyle(isRebel() ? ChatFormatting.DARK_RED : ChatFormatting.DARK_AQUA);
    }

    private String randomLine(List<String> lines) {
        return lines.get(this.getRandom().nextInt(lines.size()));
    }

    private void copyGear(ServerPlayer owner) {
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = owner.getItemBySlot(slot).copy();
            if (!stack.isEmpty()) {
                stack.setCount(1);
            }
            this.setItemSlot(slot, stack);
            this.setDropChance(slot, 0.0F);
        }
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide) {
            ServerPlayer owner = getOwnerPlayer();
            if (owner != null && has(owner, "rogue_specter_recall_passive") && this.getHealth() <= this.getMaxHealth() * 0.25F && this.tickCount >= specterCooldown) {
                mirrorSpecterRecall(owner);
                specterCooldown = this.tickCount + 500;
                return false;
            }
            if (owner != null && has(owner, "rogue_evasive_dodge_passive") && this.tickCount >= evasiveDodgeCooldown && this.getRandom().nextDouble() < 0.35D) {
                evasiveDodgeCooldown = this.tickCount + 120;
                mirrorEvasiveDodge(owner);
                randomSideBlink();
                return false;
            }
            if (owner != null && has(owner, "rogue_shadow_step_passive") && this.tickCount >= shadowStepCooldown && this.getRandom().nextDouble() < 0.30D) {
                shadowStepCooldown = this.tickCount + 120;
                randomSideBlink();
                this.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 60, 0, true, false));
                sendSkillLine(owner, "Mirror Shadow Step");
                return false;
            }
        }
        return super.hurt(source, amount);
    }

    @Override
    public void die(DamageSource source) {
        if (!this.level().isClientSide && !isRebel()) {
            maybeSpawnRebelSelf();
        }
        discardNinjutsuClones();
        restoreAllMirrorFakeFloors();
        super.die(source);
    }

    private void randomSideBlink() {
        double angle = this.getRandom().nextDouble() * Math.PI * 2.0D;
        double radius = 2.4D + this.getRandom().nextDouble() * 1.8D;
        Vec3 pos = this.position().add(Math.cos(angle) * radius, 0.0D, Math.sin(angle) * radius);
        this.teleportTo(pos.x, this.getY(), pos.z);
        this.hurtMarked = true;
        if (this.level() instanceof ServerLevel level) {
            level.sendParticles(ParticleTypes.REVERSE_PORTAL, this.getX(), this.getY() + 1.0D, this.getZ(), 36, 0.35D, 0.45D, 0.35D, 0.08D);
            level.playSound(null, this.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.75F, 1.65F);
        }
    }

    public Optional<UUID> getOwnerId() {
        return this.entityData.get(OWNER);
    }

    private void setOwner(UUID owner) {
        this.entityData.set(OWNER, Optional.ofNullable(owner));
    }

    boolean isRebel() {
        return this.entityData.get(REBEL);
    }

    private void setRebel(boolean rebel) {
        this.entityData.set(REBEL, rebel);
    }

    private ServerPlayer getOwnerPlayer() {
        if (!(this.level() instanceof ServerLevel level)) {
            return null;
        }
        return getOwnerId()
                .map(level::getPlayerByUUID)
                .filter(ServerPlayer.class::isInstance)
                .map(ServerPlayer.class::cast)
                .orElse(null);
    }

    private LivingEntity getTargetEntity() {
        if (!(this.level() instanceof ServerLevel level)) {
            return null;
        }
        Optional<UUID> id = this.entityData.get(TARGET);
        if (id.isEmpty()) {
            return null;
        }
        Entity entity = level.getEntity(id.get());
        return entity instanceof LivingEntity living ? living : null;
    }

    private void setTargetId(UUID target) {
        this.entityData.set(TARGET, Optional.ofNullable(target));
    }

    private float getMirrorDamage() {
        return this.entityData.get(MIRROR_DAMAGE);
    }

    private void setMirrorDamage(float damage) {
        this.entityData.set(MIRROR_DAMAGE, damage);
    }

    @Override
    public boolean removeWhenFarAway(double distanceToClosestPlayer) {
        return false;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        getOwnerId().ifPresent(uuid -> tag.putUUID("Owner", uuid));
        this.entityData.get(TARGET).ifPresent(uuid -> tag.putUUID("Target", uuid));
        tag.putInt("LifeTicks", lifeTicks);
        tag.putInt("NextDialogueTick", nextDialogueTick);
        tag.putInt("NextSkillCastTick", nextSkillCastTick);
        tag.putInt("MeleeHits", meleeHits);
        tag.putBoolean("FarewellSaid", farewellSaid);
        if (saboteurMark != null) tag.putUUID("SaboteurMark", saboteurMark);
        tag.putInt("ShadowStepCooldown", shadowStepCooldown);
        tag.putInt("EvasiveDodgeCooldown", evasiveDodgeCooldown);
        tag.putInt("SmokeVeilCooldown", smokeVeilCooldown);
        tag.putInt("SilentNeedleCooldown", silentNeedleCooldown);
        tag.putInt("SaboteurCooldown", saboteurCooldown);
        tag.putInt("SpecterCooldown", specterCooldown);
        tag.putInt("PoisonBloomCooldown", poisonBloomCooldown);
        tag.putInt("FinalWhisperCooldown", finalWhisperCooldown);
        tag.putInt("KillAllCooldown", killAllCooldown);
        tag.putInt("ExecutorCooldown", executorCooldown);
        tag.putInt("PirateArmadaCooldown", pirateArmadaCooldown);
        tag.putInt("AfterimageCooldown", afterimageCooldown);
        tag.putInt("DazzlingCooldown", dazzlingCooldown);
        tag.putInt("ThornedRoseCooldown", thornedRoseCooldown);
        tag.putInt("NinjutsuCooldown", ninjutsuCooldown);
        if (killAllTarget != null) tag.putUUID("KillAllTarget", killAllTarget);
        tag.putInt("KillAllRemaining", killAllRemaining);
        tag.putInt("KillAllNextTick", killAllNextTick);
        if (barrageTarget != null) tag.putUUID("BarrageTarget", barrageTarget);
        tag.putInt("BarrageShells", barrageShells);
        tag.putInt("BarrageNextTick", barrageNextTick);
        tag.putInt("AfterimageEndTick", afterimageEndTick);
        tag.putInt("AfterimageNextTick", afterimageNextTick);
        tag.putInt("NinjutsuEndTick", ninjutsuEndTick);
        tag.putInt("NinjutsuNextTick", ninjutsuNextTick);
        tag.putFloat("MirrorLifeSteal", mirrorLifeSteal);
        tag.putFloat("MirrorCritChance", mirrorCritChance);
        tag.putFloat("MirrorCritDamage", mirrorCritDamage);
        tag.putFloat("MirrorPoisonDamage", mirrorPoisonDamage);
        tag.putFloat("MirrorDamage", getMirrorDamage());
        tag.putBoolean("Rebel", isRebel());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasUUID("Owner")) {
            setOwner(tag.getUUID("Owner"));
        }
        if (tag.hasUUID("Target")) {
            setTargetId(tag.getUUID("Target"));
        }
        lifeTicks = tag.getInt("LifeTicks");
        nextDialogueTick = tag.getInt("NextDialogueTick");
        nextSkillCastTick = tag.getInt("NextSkillCastTick");
        meleeHits = tag.getInt("MeleeHits");
        farewellSaid = tag.getBoolean("FarewellSaid");
        if (tag.hasUUID("SaboteurMark")) saboteurMark = tag.getUUID("SaboteurMark");
        shadowStepCooldown = tag.getInt("ShadowStepCooldown");
        evasiveDodgeCooldown = tag.getInt("EvasiveDodgeCooldown");
        smokeVeilCooldown = tag.getInt("SmokeVeilCooldown");
        silentNeedleCooldown = tag.getInt("SilentNeedleCooldown");
        saboteurCooldown = tag.getInt("SaboteurCooldown");
        specterCooldown = tag.getInt("SpecterCooldown");
        poisonBloomCooldown = tag.getInt("PoisonBloomCooldown");
        finalWhisperCooldown = tag.getInt("FinalWhisperCooldown");
        killAllCooldown = tag.getInt("KillAllCooldown");
        executorCooldown = tag.getInt("ExecutorCooldown");
        pirateArmadaCooldown = tag.getInt("PirateArmadaCooldown");
        afterimageCooldown = tag.getInt("AfterimageCooldown");
        dazzlingCooldown = tag.getInt("DazzlingCooldown");
        thornedRoseCooldown = tag.getInt("ThornedRoseCooldown");
        ninjutsuCooldown = tag.getInt("NinjutsuCooldown");
        if (tag.hasUUID("KillAllTarget")) killAllTarget = tag.getUUID("KillAllTarget");
        killAllRemaining = tag.getInt("KillAllRemaining");
        killAllNextTick = tag.getInt("KillAllNextTick");
        if (tag.hasUUID("BarrageTarget")) barrageTarget = tag.getUUID("BarrageTarget");
        barrageShells = tag.getInt("BarrageShells");
        barrageNextTick = tag.getInt("BarrageNextTick");
        afterimageEndTick = tag.getInt("AfterimageEndTick");
        afterimageNextTick = tag.getInt("AfterimageNextTick");
        ninjutsuEndTick = tag.getInt("NinjutsuEndTick");
        ninjutsuNextTick = tag.getInt("NinjutsuNextTick");
        mirrorLifeSteal = tag.getFloat("MirrorLifeSteal");
        mirrorCritChance = tag.getFloat("MirrorCritChance");
        mirrorCritDamage = tag.getFloat("MirrorCritDamage");
        mirrorPoisonDamage = tag.getFloat("MirrorPoisonDamage");
        setMirrorDamage(tag.getFloat("MirrorDamage"));
        setRebel(tag.getBoolean("Rebel"));
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return NetworkHooks.getEntitySpawningPacket(this);
    }

    private static final class MirrorFakeFloorBlock {
        final BlockPos pos;
        final BlockState state;

        MirrorFakeFloorBlock(BlockPos pos, BlockState state) {
            this.pos = pos;
            this.state = state;
        }
    }

    private static final class ActiveMirrorFakeFloor {
        final double x;
        final double y;
        final double z;
        final int fadeStartTick;
        final int endTick;
        int nextFadeTick;
        int nextRefreshTick;
        final ArrayList<MirrorFakeFloorBlock> blocks;

        ActiveMirrorFakeFloor(double x, double y, double z, int fadeStartTick, int endTick, ArrayList<MirrorFakeFloorBlock> blocks) {
            this.x = x;
            this.y = y;
            this.z = z;
            this.fadeStartTick = fadeStartTick;
            this.endTick = endTick;
            this.nextFadeTick = fadeStartTick;
            this.nextRefreshTick = 0;
            this.blocks = blocks;
        }
    }
}
