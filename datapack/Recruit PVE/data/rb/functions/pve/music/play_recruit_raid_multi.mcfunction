scoreboard players set #MusicMode PVE 4
scoreboard players set #MusicTimer PVE_Timer 0
stopsound @a music
stopsound @a record
scoreboard players set #PveBattleTrack RNG 38
execute as @a at @s run function rb:pve/music/emit_current
