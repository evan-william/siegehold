execute if score #RecruitRaidActive PVE matches 1 if score #WarbrandBackupActive PVE matches 1 if entity @e[tag=PVEWarbrandCommander,tag=!SECAllianceCommander] run function rb:pve/waves/recruit_raid/commanders/warbrand/backup_spawn
scoreboard players set #WarbrandBackupActive PVE 0
