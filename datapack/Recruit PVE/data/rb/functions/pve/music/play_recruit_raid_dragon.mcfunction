scoreboard players set #RecruitRaidDragonMusicPick RNG 1
execute if predicate rb:chance_50 run scoreboard players set #RecruitRaidDragonMusicPick RNG 2
execute if predicate rb:chance_30 run scoreboard players set #RecruitRaidDragonMusicPick RNG 3
execute if predicate rb:chance_20 run scoreboard players set #RecruitRaidDragonMusicPick RNG 4
execute if score #RecruitRaidDragonMusicPick RNG matches 1 run scoreboard players set #PveBattleTrack RNG 29
execute if score #RecruitRaidDragonMusicPick RNG matches 2 run scoreboard players set #PveBattleTrack RNG 30
execute if score #RecruitRaidDragonMusicPick RNG matches 3 run scoreboard players set #PveBattleTrack RNG 31
execute if score #RecruitRaidDragonMusicPick RNG matches 4 run scoreboard players set #PveBattleTrack RNG 32
execute as @a at @s run function rb:pve/music/emit_current
