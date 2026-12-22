scoreboard players set #MusicMode PVE 1
scoreboard players set #MusicTimer PVE_Timer 0
scoreboard players add #MusicPick RNG 1
execute if score #MusicPick RNG matches 15.. run scoreboard players set #MusicPick RNG 1
stopsound @a music
stopsound @a record
execute if score #MusicPick RNG matches 1 run scoreboard players set #PveBattleTrack RNG 1
execute if score #MusicPick RNG matches 2 run scoreboard players set #PveBattleTrack RNG 2
execute if score #MusicPick RNG matches 3 run scoreboard players set #PveBattleTrack RNG 3
execute if score #MusicPick RNG matches 4 run scoreboard players set #PveBattleTrack RNG 4
execute if score #MusicPick RNG matches 5 run scoreboard players set #PveBattleTrack RNG 5
execute if score #MusicPick RNG matches 6 run scoreboard players set #PveBattleTrack RNG 6
execute if score #MusicPick RNG matches 7 run scoreboard players set #PveBattleTrack RNG 7
execute if score #MusicPick RNG matches 8 run scoreboard players set #PveBattleTrack RNG 8
execute if score #MusicPick RNG matches 9 run scoreboard players set #PveBattleTrack RNG 9
execute if score #MusicPick RNG matches 10 run scoreboard players set #PveBattleTrack RNG 10
execute if score #MusicPick RNG matches 11 run scoreboard players set #PveBattleTrack RNG 11
execute if score #MusicPick RNG matches 12 run scoreboard players set #PveBattleTrack RNG 12
execute if score #MusicPick RNG matches 13 run scoreboard players set #PveBattleTrack RNG 13
execute if score #MusicPick RNG matches 14 run scoreboard players set #PveBattleTrack RNG 14
execute as @a at @s run function rb:pve/music/emit_current
