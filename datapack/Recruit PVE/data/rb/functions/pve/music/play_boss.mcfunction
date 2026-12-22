scoreboard players set #MusicMode PVE 2
scoreboard players set #MusicTimer PVE_Timer 0
scoreboard players add #BossMusicPick RNG 1
execute if score #BossMusicPick RNG matches 9.. run scoreboard players set #BossMusicPick RNG 1
stopsound @a music
stopsound @a record
execute as @a at @s run playsound minecraft:event.raid.horn master @s ~ ~ ~ 10000 0.55 1.0
execute if score #BossMusicPick RNG matches 1 run scoreboard players set #PveBattleTrack RNG 15
execute if score #BossMusicPick RNG matches 2 run scoreboard players set #PveBattleTrack RNG 16
execute if score #BossMusicPick RNG matches 3 run scoreboard players set #PveBattleTrack RNG 17
execute if score #BossMusicPick RNG matches 4 run scoreboard players set #PveBattleTrack RNG 18
execute if score #BossMusicPick RNG matches 5 run scoreboard players set #PveBattleTrack RNG 19
execute if score #BossMusicPick RNG matches 6 run scoreboard players set #PveBattleTrack RNG 20
execute if score #BossMusicPick RNG matches 7 run scoreboard players set #PveBattleTrack RNG 21
execute if score #BossMusicPick RNG matches 8 run scoreboard players set #PveBattleTrack RNG 22
execute as @a at @s run function rb:pve/music/emit_current
