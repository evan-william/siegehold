package com.rabpitz.classskilltree.server;

import com.rabpitz.classskilltree.ClassSkillTree;
import com.rabpitz.classskilltree.network.CombatPackets;
import com.rabpitz.classskilltree.network.SkillTreeNetwork;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

import java.util.Map;

@Mod.EventBusSubscriber(modid = ClassSkillTree.MOD_ID)
public final class NecromancerAtmosphere {
    private static final String SAVE = "recruit_pve_necromancer_weather";

    private NecromancerAtmosphere() {}

    static void update(MinecraftServer server, Map<ServerLevel, CombatEchoes.Arena> arenas) {
        int music = 0;
        for (var entry : arenas.entrySet()) music = Math.max(music, remaining(entry.getKey(), entry.getValue()));
        ServerLevel overworld = server.overworld();
        int weather = remaining(overworld, arenas.get(overworld));
        if (weather > 0) {
            var snapshot = overworld.getDataStorage().computeIfAbsent(WeatherSnapshot::load, WeatherSnapshot::new, SAVE);
            if (!snapshot.active) snapshot.capture(overworld);
            overworld.setWeatherParameters(0, weather + 40, true, true);
        } else {
            restore(overworld);
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) send(player, arenas, music);
    }

    static void send(ServerPlayer player, Map<ServerLevel, CombatEchoes.Arena> arenas) {
        int music = 0;
        for (var entry : arenas.entrySet()) music = Math.max(music, remaining(entry.getKey(), entry.getValue()));
        if (music > 0) send(player, arenas, music);
    }

    private static void send(ServerPlayer player, Map<ServerLevel, CombatEchoes.Arena> arenas, int music) {
        ServerLevel level = player.serverLevel();
        int clientStorm = level == level.getServer().overworld() ? 0 : remaining(level, arenas.get(level));
        SkillTreeNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                new CombatPackets.March(music, clientStorm));
    }

    private static int remaining(ServerLevel level, CombatEchoes.Arena arena) {
        if (arena == null) return 0;
        long now = level.getGameTime();
        int ticks = 0;
        for (CombatEchoes.March march : arena.marches.values())
            ticks = Math.max(ticks, (int) (march.end() - now));
        return ticks;
    }

    @SubscribeEvent
    public static void recover(ServerStartedEvent event) { restore(event.getServer().overworld()); }

    @SubscribeEvent
    public static void stop(ServerStoppingEvent event) { restore(event.getServer().overworld()); }

    private static void restore(ServerLevel level) {
        var snapshot = level.getDataStorage().get(WeatherSnapshot::load, SAVE);
        if (snapshot == null || !snapshot.active) return;
        var data = level.getServer().getWorldData().overworldData();
        data.setClearWeatherTime(snapshot.clear);
        data.setRainTime(snapshot.rain);
        data.setThunderTime(snapshot.thunder);
        data.setRaining(snapshot.raining);
        data.setThundering(snapshot.thundering);
        long elapsed = level.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT)
                ? Math.max(0L, level.getGameTime() - snapshot.started) : 0L;
        level.setDayTime(snapshot.day + elapsed);
        snapshot.active = false;
        snapshot.setDirty();
    }

    private static final class WeatherSnapshot extends SavedData {
        boolean active;
        long started;
        long day;
        int clear;
        int rain;
        int thunder;
        boolean raining;
        boolean thundering;

        void capture(ServerLevel level) {
            var data = level.getServer().getWorldData().overworldData();
            active = true;
            started = level.getGameTime();
            day = level.getDayTime();
            clear = data.getClearWeatherTime();
            rain = data.getRainTime();
            thunder = data.getThunderTime();
            raining = data.isRaining();
            thundering = data.isThundering();
            level.setDayTime(day - Math.floorMod(day, 24000L) + 18000L);
            setDirty();
        }

        static WeatherSnapshot load(CompoundTag tag) {
            var value = new WeatherSnapshot();
            value.active = tag.getBoolean("Active");
            value.started = tag.getLong("Started");
            value.day = tag.getLong("Day");
            value.clear = tag.getInt("Clear");
            value.rain = tag.getInt("Rain");
            value.thunder = tag.getInt("Thunder");
            value.raining = tag.getBoolean("Raining");
            value.thundering = tag.getBoolean("Thundering");
            return value;
        }

        @Override
        public CompoundTag save(CompoundTag tag) {
            tag.putBoolean("Active", active);
            tag.putLong("Started", started);
            tag.putLong("Day", day);
            tag.putInt("Clear", clear);
            tag.putInt("Rain", rain);
            tag.putInt("Thunder", thunder);
            tag.putBoolean("Raining", raining);
            tag.putBoolean("Thundering", thundering);
            return tag;
        }
    }
}
