scoreboard players set #RecruitRaidMusicPick RNG 1
execute if predicate rb:chance_50 run scoreboard players set #RecruitRaidMusicPick RNG 2
execute if predicate rb:chance_30 run scoreboard players set #RecruitRaidMusicPick RNG 3
execute if score #RecruitRaidMusicPick RNG matches 1 run scoreboard players set #PveBattleTrack RNG 23
execute if score #RecruitRaidMusicPick RNG matches 2 run scoreboard players set #PveBattleTrack RNG 24
execute if score #RecruitRaidMusicPick RNG matches 3 run scoreboard players set #PveBattleTrack RNG 25
execute as @a at @s run function rb:pve/music/emit_current
