execute if score #RecruitRaidCount PVE matches 1.. run function rb:pve/waves/recruit_raid/spawn_one
execute if score #RecruitRaidCount PVE matches 1.. run scoreboard players remove #RecruitRaidCount PVE 1
execute if score #RecruitRaidCount PVE matches ..0 run function rb:pve/waves/spawn_queue/finish
