execute store result score #EnemyCount PVE run execute if entity @e[tag=PVEEnemy]
execute if score #RecruitRaidActive PVE matches 1 if score #EnemyCount PVE < #RecruitRaidCap PVE if entity @e[tag=PVEWarbrandCommander,tag=!SECAllianceCommander] run function rb:pve/waves/recruit_raid/select_spawn_abc
execute if score #RecruitRaidActive PVE matches 1 if score #EnemyCount PVE < #RecruitRaidCap PVE if entity @e[tag=PVEWarbrandCommander,tag=!SECAllianceCommander] run function rb:pve/waves/recruit_raid/pool_general
execute if score #RecruitRaidActive PVE matches 1 run function rb:pve/waves/recruit_raid/restore_spawn_c
