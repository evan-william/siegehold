scoreboard players set #RecruitRaidHexboundMusicPick RNG 1
execute if predicate rb:chance_50 run scoreboard players set #RecruitRaidHexboundMusicPick RNG 2
execute if predicate rb:chance_30 run scoreboard players set #RecruitRaidHexboundMusicPick RNG 3
execute if score #RecruitRaidHexboundMusicPick RNG matches 1 run scoreboard players set #PveBattleTrack RNG 33
execute if score #RecruitRaidHexboundMusicPick RNG matches 2 run scoreboard players set #PveBattleTrack RNG 34
execute if score #RecruitRaidHexboundMusicPick RNG matches 3 run scoreboard players set #PveBattleTrack RNG 35
execute as @a at @s run function rb:pve/music/emit_current
