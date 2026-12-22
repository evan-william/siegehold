package com.rabpitz.classskilltree.registry;

import com.rabpitz.classskilltree.ClassSkillTree;
import com.rabpitz.classskilltree.data.CombatChoreography;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public final class CombatSounds {
    public enum Phase { CAST, RELEASE, IMPACT, MISS, TAIL }

    public static final DeferredRegister<SoundEvent> EVENTS = DeferredRegister.create(
            ForgeRegistries.SOUND_EVENTS, ClassSkillTree.MOD_ID);
    private static final List<Map<Phase, RegistryObject<SoundEvent>>> PROFILES = prepare();
    private static final List<Map<Phase, RegistryObject<SoundEvent>>> CREATURE = creature();

    private CombatSounds() {}

    private static List<Map<Phase, RegistryObject<SoundEvent>>> creature() {
        var profiles = new ArrayList<Map<Phase, RegistryObject<SoundEvent>>>();
        for (int index = 0; index < 8; index++) {
            var set = new EnumMap<Phase, RegistryObject<SoundEvent>>(Phase.class);
            for (Phase phase : List.of(Phase.CAST, Phase.IMPACT, Phase.TAIL)) {
                String key = "creature." + index + "." + phase.name().toLowerCase(Locale.ROOT);
                var location = new ResourceLocation(ClassSkillTree.MOD_ID, key);
                set.put(phase, EVENTS.register(key, () -> SoundEvent.createVariableRangeEvent(location)));
            }
            profiles.add(set);
        }
        return List.copyOf(profiles);
    }

    public static void playCreature(ServerLevel level, Vec3 point, int skill, Phase phase, int stage) {
        var sound = CREATURE.get(skill).get(phase).get();
        level.playSound(null, point.x, point.y + .5, point.z, sound, SoundSource.PLAYERS,
                phase == Phase.IMPACT ? .95F : .70F, 1F + stage * .034F);
    }

    private static List<Map<Phase, RegistryObject<SoundEvent>>> prepare() {
        var profiles = new ArrayList<Map<Phase, RegistryObject<SoundEvent>>>();
        for (int id=1;CombatChoreography.visual(id)!=null;id++) {
            var set=new EnumMap<Phase, RegistryObject<SoundEvent>>(Phase.class);
            for (Phase phase:Phase.values()) {
                String key="combat.profile_"+id+"."+phase.name().toLowerCase(Locale.ROOT);
                var location=new ResourceLocation(ClassSkillTree.MOD_ID,key);
                set.put(phase,EVENTS.register(key,()->SoundEvent.createVariableRangeEvent(location)));
            }
            profiles.add(set);
        }
        return List.copyOf(profiles);
    }

    public static void play(ServerLevel level, Vec3 point, int profile, Phase phase, int actor, int upgrade) {
        if (profile<1 || profile>PROFILES.size() || level.players().isEmpty()) return;
        var sound=PROFILES.get(profile-1).get(phase).get();
        float pitch=1F+((actor*31+profile*17)&15)*.004F-.03F+upgrade*.017F;
        float volume=switch (phase) {
            case CAST -> .52F;
            case RELEASE -> .55F;
            case IMPACT -> .78F;
            case MISS -> .35F;
            case TAIL -> .43F;
        };
        level.playSound(null,point.x,point.y+.5,point.z,sound,SoundSource.PLAYERS,volume,pitch);
    }
}
