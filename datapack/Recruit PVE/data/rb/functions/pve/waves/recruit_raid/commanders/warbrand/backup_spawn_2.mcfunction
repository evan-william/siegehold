execute if score #RecruitRaidActive PVE matches 1 if score #WarbrandBackupActive PVE matches 1 if entity @e[tag=PVEWarbrandCommander,tag=!SECAllianceCommander] run function rb:pve/waves/recruit_raid/commanders/warbrand/backup_spawn
execute if score #RecruitRaidActive PVE matches 1 if score #WarbrandBackupActive PVE matches 1 if entity @e[tag=PVEWarbrandCommander,tag=!SECAllianceCommander] run schedule function rb:pve/waves/recruit_raid/commanders/warbrand/backup_spawn_3 20t replace
execute unless score #RecruitRaidActive PVE matches 1 run scoreboard players set #WarbrandBackupActive PVE 0
execute unless entity @e[tag=PVEWarbrandCommander,tag=!SECAllianceCommander] run scoreboard players set #WarbrandBackupActive PVE 0
