package com.rabpitz.classskilltree.server;

import com.rabpitz.classskilltree.data.CombatAbilityCatalog.Tone;
import com.rabpitz.classskilltree.data.CombatChoreography.Motif;
import com.rabpitz.classskilltree.network.CombatPackets.Motion;
import com.talhanation.recruits.entities.AbstractRecruitEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import virtuoel.pehkui.api.ScaleTypes;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

final class Hellgate {
    static final int DURATION = 500;
    static final int RITUAL_TICKS = 32;
    private static final int[] WIDTH = {18, 20, 24, 30};
    private static final int[] BURN = {100, 120, 150, 200};
    private static final Tone FIRE = Tone.RED;

    enum Roster {
        SUCCUBUS("Succubus", .88F, "recruit", "spartanweaponry:iron_dagger", Items.IRON_SWORD),
        KNIGHT("Hell Knight", 1.23F, "recruit", "fantasy_weapons:weapon_cursed_blade", Items.IRON_SWORD),
        SOLDIER("Hell Soldier", 1.06F, "recruit", "spartanweaponry:iron_glaive", Items.IRON_AXE),
        ARCHER("Infernal Archer", .97F, "bowman", "minecraft:bow", Items.BOW),
        MAGE("Hell Mage", 1.02F, "recruit", "minecraft:blaze_rod", Items.BLAZE_ROD);

        final String title, kind, weapon, tag;
        final float size;
        final Item fallback;
        Roster(String title, float size, String kind, String weapon, Item fallback) {
            this.title = title;
            this.size = size;
            this.kind = kind;
            this.weapon = weapon;
            this.fallback = fallback;
            this.tag = "rpve_hellgate_" + name().toLowerCase(java.util.Locale.ROOT);
        }
    }

    private static final Roster[] ROSTER = Roster.values();
    private record Meteor(Vec3 point, int tick) {}
    static final class State {
        final Vec3 center;
        final float yaw;
        final int stage;
        final List<Meteor> incoming = new ArrayList<>(3);
        final Map<Mob, Long> charmed = new HashMap<>();
        int attempted;
        int atmosphere;
        int nextWave;
        boolean opened;
        boolean warned;
        ServerPlayer caster;
        State(Vec3 center, float yaw, int stage) {
            this.center = center;
            this.yaw = yaw;
            this.stage = stage;
        }
    }

    private Hellgate() {}

    static int look(Entity entity) {
        for (Roster kind : ROSTER) if (entity.getTags().contains(kind.tag)) return 11 + kind.ordinal();
        return 0;
    }

    static int appearance(Entity entity){
        int role=look(entity);
        return role>0&&entity.getTags().contains("rpve_hellgate_elite")?role+19:role;
    }

    static State open(ServerPlayer owner, int stage) {
        Vec3 front = Vec3.directionFromRotation(0, owner.getYRot());
        Vec3 start=owner.position().add(0,.85,0);
        var obstruction=owner.serverLevel().clip(new net.minecraft.world.level.ClipContext(start,start.add(front.scale(4)),
                net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,owner));
        Vec3 center=obstruction.getLocation().subtract(0,.85,0);
        if(obstruction.getType()==net.minecraft.world.phys.HitResult.Type.BLOCK)
            center=center.subtract(front.scale(.75));
        BlockPos base = BlockPos.containing(center);
        if (!owner.serverLevel().hasChunkAt(base)) center = owner.position();
        State state = new State(center, owner.getYRot(), stage);
        state.caster=owner;
        CombatAbilities.sendRangerPhase(owner,0,owner.position(),owner.getYRot(),1.4F,Motif.CREATURE_SHACKLES,FIRE,
                RITUAL_TICKS,55,Motion.RISE,owner.getId(),stage);
        CombatAbilities.shakeVerdict(owner,owner.position(),stage);
        return state;
    }

    static void tick(ServerPlayer owner, State gate, List<AbstractRecruitEntity> units, int age) {
        if(age<RITUAL_TICKS)return;
        if(!gate.opened){
            gate.opened=true;
            gate.atmosphere=CombatAbilities.hellgateSky(owner.serverLevel(),owner,0,gate.center,DURATION,gate.stage);
            cue(owner,gate,gate.center,Motif.HELLGATE,2.65F+gate.stage*.5F,Motion.LINK,DURATION);
            CombatAbilities.sendRangerPhase(owner,0,gate.center,0,WIDTH[gate.stage],Motif.HELLGATE_FIELD,FIRE,DURATION,0,Motion.LINK,0,gate.stage);
            CombatAbilities.shakeVerdict(owner,gate.center,gate.stage);
            owner.serverLevel().playSound(null,BlockPos.containing(gate.center),SoundEvents.WITHER_SPAWN,SoundSource.PLAYERS,1.8F,.68F);
        }
        age-=RITUAL_TICKS;
        if (age >= DURATION) return;
        ServerLevel level = owner.serverLevel();
        if (age >= gate.nextWave) {
            gate.nextWave += 60;
            int wave=gate.attempted++;
            if(!spawn(owner, gate, units, wave)&&!gate.warned) {
                gate.warned=true;
                com.mojang.logging.LogUtils.getLogger().warn("Hellgate found no safe Recruit spawn at {}",gate.center);
                owner.displayClientMessage(Component.literal("Hellgate could not find safe ground for a demon."),true);
            }
            if((gate.stage>=1&&wave%2==0)||gate.stage>=3)spawn(owner,gate,units,wave+2);
        }
        if (age % 20 == 1) {
            double half = WIDTH[gate.stage] * .5;
            long time = level.getGameTime();
            gate.charmed.entrySet().removeIf(entry -> !entry.getKey().isAlive() || entry.getValue() <= time);
            var area = AABB.ofSize(gate.center.add(0, 2, 0), half * 2, 12, half * 2);
            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area, LivingEntity::isAlive)) {
                if (Math.abs(target.getX()-gate.center.x)>half || Math.abs(target.getZ()-gate.center.z)>half) continue;
                if (target == owner || SiegeClassSkills.allied(owner, target)) {
                    target.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 44, gate.stage / 2, false, false));
                    target.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 44, gate.stage / 2, false, false));
                } else if (SiegeClassSkills.enemy(target) && !gate.charmed.containsKey(target)) {
                    hit(owner, target, BURN[gate.stage]);
                    target.setSecondsOnFire(2);
                    level.sendParticles(ParticleTypes.FLAME, target.getX(), target.getY() + .6, target.getZ(),
                            5 + gate.stage, .28, .45, .28, .022);
                }
            }
            gate.charmed.forEach((mob, until) -> {
                mob.setTarget(null);
                var foe = level.getEntitiesOfClass(LivingEntity.class, mob.getBoundingBox().inflate(6),
                        target -> target != mob && target.isAlive() && !gate.charmed.containsKey(target)
                                && SiegeClassSkills.enemy(target)).stream().min(java.util.Comparator.comparingDouble(mob::distanceToSqr));
                foe.ifPresent(target -> {
                    CombatAbilities.rangerTrail(owner, mob.getEyePosition(), target.getBoundingBox().getCenter(),
                            Motif.DRAKE_BREATH, FIRE, 8, gate.stage);
                    hit(owner, target, 14 + gate.stage * 7);
                });
            });
            level.sendParticles(ParticleTypes.LAVA, gate.center.x, gate.center.y + 1, gate.center.z,
                    5 + gate.stage * 2, half * .36, .4, half * .36, .08);
        }
        if (age > 0 && age < DURATION - 20 && age % (34 - gate.stage * 5) == 0) {
            double radius = WIDTH[gate.stage] * .45;
            var rng = level.getRandom();
            Vec3 point = gate.center.add((rng.nextDouble() * 2 - 1) * radius, 0, (rng.nextDouble() * 2 - 1) * radius);
            BlockPos block = BlockPos.containing(point);
            if (level.hasChunkAt(block)) {
                int ground = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, block.getX(), block.getZ());
                if (Math.abs(ground - gate.center.y) < 8) point = new Vec3(point.x, ground, point.z);
                gate.incoming.add(new Meteor(point, age + 14));
                cue(owner, gate, point, Motif.HELLGATE_METEOR, 2.2F + gate.stage * .4F, Motion.FALL, 14);
                cue(owner, gate, point, Motif.CREATURE_SHACKLES, 2.4F, Motion.LINK, 14);
            }
        }
        for (var it = gate.incoming.iterator(); it.hasNext();) {
            Meteor meteor = it.next();
            if (age < meteor.tick) continue;
            it.remove();
            burst(owner, gate, meteor.point, 2.7 + gate.stage * .35, 30 + gate.stage * 15);
        }
    }

    static void close(ServerLevel level, State gate){
        if(gate.atmosphere!=0)CombatAbilities.hellgateSky(level,gate.caster,gate.atmosphere,gate.center,0,gate.stage);
    }

    static boolean special(ServerPlayer owner, State gate, AbstractRecruitEntity unit, LivingDamageEvent event) {
        LivingEntity target=event.getEntity();
        int role = look(unit) - 11;
        if (role < 0 || role >= ROSTER.length || !SiegeClassSkills.enemy(target) || !target.isAlive()) return false;
        long now = owner.serverLevel().getGameTime();
        var data = unit.getPersistentData();
        if (data.getLong("HellgateSkillReady") > now) return true;
        data.putLong("HellgateSkillReady", now + 82 - gate.stage * 5);
        switch (ROSTER[role]) {
            case SUCCUBUS -> {
                if (SiegeClassSkills.lightMob(target) && target instanceof Mob mob &&
                        (gate.charmed.containsKey(mob) || gate.charmed.size() < 3)) {
                    mob.setTarget(null);
                    gate.charmed.put(mob, now + 80);
                    mob.getPersistentData().putLong("HellgateCharmedUntil", now+80);
                    mob.getPersistentData().putUUID("HellgateCharmer", owner.getUUID());
                    mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 80, 4));
                    owner.serverLevel().sendParticles(ParticleTypes.HEART, mob.getX(), mob.getEyeY(), mob.getZ(), 6,.3,.3,.3,.09);
                }
            }
            case KNIGHT -> {
                event.setAmount(event.getAmount()+19+9*gate.stage);
                cue(owner, gate, target.position(), Motif.BLOOD_ARC, 3.0F, Motion.SLASH, 12);
                burst(owner, gate, target.position(), 2.5, 19 + 9 * gate.stage);
            }
            case SOLDIER -> {
                Vec3 knock = target.position().subtract(unit.position()).multiply(1, 0, 1).normalize();
                target.push(knock.x * .65, .26, knock.z * .65);
                target.hurtMarked = true;
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1));
                cue(owner, gate, target.position(), Motif.CREATURE_CATACLYSM, 1.7F, Motion.BURST, 14);
            }
            case ARCHER -> {
                CombatAbilities.rangerTrail(owner, unit.getEyePosition(), target.getEyePosition(), Motif.DRAKE_BREATH,
                        FIRE, 9, gate.stage);
                event.setAmount(event.getAmount()+16+7*gate.stage);
                target.setSecondsOnFire(4);
            }
            case MAGE -> {
                event.setAmount(event.getAmount()+22+9*gate.stage);
                burst(owner, gate, target.position(), 2.2 + gate.stage * .25, 22 + gate.stage * 9);
            }
        }
        return true;
    }

    private static boolean spawn(ServerPlayer owner, State gate, List<AbstractRecruitEntity> units, int index) {
        Roster role = ROSTER[index % ROSTER.length];
        ServerLevel level = owner.serverLevel();
        var type = ForgeRegistries.ENTITY_TYPES.getValue(new ResourceLocation("recruits", role.kind));
        if (type == null || !(type.create(level) instanceof AbstractRecruitEntity unit)) return false;
        var scale=ScaleTypes.BASE.getScaleData(unit);
        scale.setPersistence(false);
        scale.setScale(role.size);
        scale.setTargetScale(role.size);
        scale.markForSync(true);
        if(!place(level,unit,gate.center,gate.yaw,index)
                &&!place(level,unit,owner.position(),gate.yaw,index)){
            unit.discard();
            return false;
        }
        unit.setCustomName(Component.literal(role.title));
        unit.addTag(CreatureCombat.SUMMON);
        unit.addTag("rpve_demon");
        unit.addTag(role.tag);
        if(gate.stage>=2&&(role==Roster.KNIGHT||role==Roster.MAGE||gate.stage==3&&role==Roster.SUCCUBUS))
            unit.addTag("rpve_hellgate_elite");
        unit.setIsOwned(true);
        unit.setOwnerUUID(Optional.of(owner.getUUID()));
        unit.setCanPickUpLoot(false);
        unit.setHunger(100F);
        unit.setAggroState(1);
        unit.setFollowState(0);
        unit.setListen(false);
        unit.setShouldRanged(role == Roster.ARCHER);
        unit.getInventory().clearContent();
        Item weapon = ForgeRegistries.ITEMS.getValue(new ResourceLocation(role.weapon));
        ItemStack stack = new ItemStack(weapon == null || weapon == Items.AIR ? role.fallback : weapon);
        if (role == Roster.MAGE) stack = CreatureSummonEquipment.demonBook(gate.stage);
        else stack.enchant(role == Roster.ARCHER ? Enchantments.POWER_ARROWS : Enchantments.SHARPNESS, gate.stage + 1);
        if (role == Roster.ARCHER) unit.getInventory().addItem(new ItemStack(Items.ARROW, 48));
        if (role == Roster.KNIGHT) unit.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
        unit.setItemSlot(EquipmentSlot.MAINHAND, stack);
        unit.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        unit.getAttribute(Attributes.MAX_HEALTH).setBaseValue((35 + gate.stage * 19) * role.size);
        unit.getAttribute(Attributes.ARMOR).setBaseValue(4 + gate.stage * 3 + (role == Roster.KNIGHT ? 4 : 0));
        unit.getAttribute(Attributes.ATTACK_DAMAGE).setBaseValue(8 + gate.stage * 5 + role.size * 3);
        unit.setHealth(unit.getMaxHealth());
        if (!level.addFreshEntity(unit)) { unit.discard(); return false; }
        var team = level.getScoreboard().getPlayerTeam("Defender");
        if (team != null) level.getScoreboard().addPlayerToTeam(unit.getScoreboardName(), team);
        units.add(unit);
        CreatureCombat.display(unit, appearance(unit), false);
        cue(owner, gate, unit.position(), Motif.CREATURE_CATACLYSM, 1.55F + gate.stage * .17F, Motion.RISE, 18);
        return true;
    }

    private static boolean place(ServerLevel level, AbstractRecruitEntity unit, Vec3 center, float yaw, int wave){
        for(int i=0;i<12;i++){
            double angle=wave*2.39996+i*Math.PI/4;
            double radius=2.2+i*.34;
            BlockPos column=BlockPos.containing(center.add(Math.cos(angle)*radius,0,Math.sin(angle)*radius));
            if(!level.hasChunkAt(column))continue;
            for(int step=0;step<=18;step++){
                int delta= step<=6 ? (step%2==0?step/2:-(step+1)/2) : 3-step;
                BlockPos floor=column.offset(0,delta-1,0);
                if(level.isOutsideBuildHeight(floor)||!level.getFluidState(floor.above()).isEmpty())continue;
                var shape=level.getBlockState(floor).getCollisionShape(level,floor);
                if(shape.isEmpty()||!shape.bounds().contains(.5,shape.max(net.minecraft.core.Direction.Axis.Y)-.001,.5))continue;
                double y=floor.getY()+shape.max(net.minecraft.core.Direction.Axis.Y);
                unit.moveTo(column.getX()+.5,y,column.getZ()+.5,yaw,0);
                if(level.noCollision(unit)
                        &&!level.noCollision(unit,unit.getBoundingBox().move(0,-.06,0)))return true;
            }
        }
        return false;
    }

    private static void burst(ServerPlayer owner, State gate, Vec3 point, double radius, float damage) {
        ServerLevel level = owner.serverLevel();
        cue(owner, gate, point, Motif.CREATURE_CATACLYSM, (float) radius, Motion.BURST, 17);
        level.sendParticles(ParticleTypes.FLAME, point.x, point.y + .35, point.z, 12 + gate.stage * 4, radius * .32, .5, radius * .32, .12);
        level.playSound(null, BlockPos.containing(point), SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, .85F, .68F);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class,
                AABB.ofSize(point.add(0, 1, 0), radius * 2, 5, radius * 2),
                target -> target.isAlive() && SiegeClassSkills.enemy(target) && !gate.charmed.containsKey(target))) {
            hit(owner, target, damage);
            target.setSecondsOnFire(2);
        }
    }

    private static void hit(ServerPlayer owner, LivingEntity victim, float amount) {
        var type = owner.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(DamageTypes.INDIRECT_MAGIC);
        victim.hurt(new DamageSource(type, owner), amount);
    }

    private static void cue(ServerPlayer owner, State state, Vec3 point, Motif motif, float size, Motion motion, int life) {
        CombatAbilities.sendRangerPhase(owner, 0, point, state.yaw, size, motif, FIRE, life, 0, motion, 0, state.stage);
    }

    static void audit(ServerLevel level) {
        for (Roster role : ROSTER) {
            var id=new ResourceLocation("recruits",role.kind);
            var type=ForgeRegistries.ENTITY_TYPES.getValue(id);
            if (!ForgeRegistries.ENTITY_TYPES.containsKey(id) || type==null
                    || !(type.create(level) instanceof AbstractRecruitEntity unit))
                throw new IllegalStateException("Missing Hellgate recruit type "+id);
            unit.addTag(role.tag);
            if(look(unit)!=11+role.ordinal() || !ForgeRegistries.ITEMS.containsKey(new ResourceLocation(role.weapon)))
                throw new IllegalStateException("Missing Hellgate appearance or weapon for "+role);
            unit.discard();
        }
        for(int stage=0;stage<4;stage++) {
            var book=io.redspace.ironsspellbooks.api.spells.ISpellContainer.get(CreatureSummonEquipment.demonBook(stage));
            if(book==null||book.getActiveSpells().size()!=1)throw new IllegalStateException("Hell Mage spellbook missing at stage "+stage);
        }
    }

    static void auditSummonPlacement(ServerLevel level){
        BlockPos spawn=level.getSharedSpawnPos();
        int floor=level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,spawn.getX(),spawn.getZ());
        Vec3 elevated=new Vec3(spawn.getX()+.5,floor+7,spawn.getZ()+.5);
        var owner=net.minecraftforge.common.util.FakePlayerFactory.get(level,
                new com.mojang.authlib.GameProfile(java.util.UUID.fromString("2343a5be-f2c6-4243-85e0-0fd174c19a44"),"HellgateAudit"));
        owner.setPos(elevated);
        State state=new State(elevated,0,3);
        var units=new ArrayList<AbstractRecruitEntity>(5);
        try{
            for(int i=0;i<ROSTER.length;i++){
                if(!spawn(owner,state,units,i))throw new IllegalStateException("Hellgate failed to place "+ROSTER[i]);
                var unit=units.get(i);
                if(level.getEntity(unit.getUUID())!=unit||unit.getY()>=elevated.y
                        ||!unit.getItemBySlot(EquipmentSlot.HEAD).isEmpty())
                    throw new IllegalStateException("Hellgate Recruit not registered on ground: "+ROSTER[i]);
            }
        }finally{
            for(var unit:units){
                var team=level.getScoreboard().getPlayersTeam(unit.getScoreboardName());
                if(team!=null)level.getScoreboard().removePlayerFromTeam(unit.getScoreboardName(),team);
                unit.discard();
            }
        }
    }
}
