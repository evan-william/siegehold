scoreboard players set #RecruitRaidJapaneseMusicPick RNG 1
execute if predicate rb:chance_50 run scoreboard players set #RecruitRaidJapaneseMusicPick RNG 2
execute if predicate rb:chance_30 run scoreboard players set #RecruitRaidJapaneseMusicPick RNG 3
execute if score #RecruitRaidJapaneseMusicPick RNG matches 1 run scoreboard players set #PveBattleTrack RNG 26
execute if score #RecruitRaidJapaneseMusicPick RNG matches 2 run scoreboard players set #PveBattleTrack RNG 27
execute if score #RecruitRaidJapaneseMusicPick RNG matches 3 run scoreboard players set #PveBattleTrack RNG 28
execute as @a at @s run function rb:pve/music/emit_current
