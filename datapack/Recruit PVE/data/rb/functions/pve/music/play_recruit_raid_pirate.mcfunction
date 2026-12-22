scoreboard players set #RecruitRaidPirateMusicPick RNG 1
execute if predicate rb:chance_50 run scoreboard players set #RecruitRaidPirateMusicPick RNG 2
execute if score #RecruitRaidPirateMusicPick RNG matches 1 run scoreboard players set #PveBattleTrack RNG 36
execute if score #RecruitRaidPirateMusicPick RNG matches 2 run scoreboard players set #PveBattleTrack RNG 37
execute as @a at @s run function rb:pve/music/emit_current
