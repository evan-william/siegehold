scoreboard players set #RecruitRaidPool PVE 1
execute if predicate rb:chance_25 run scoreboard players set #RecruitRaidPool PVE 2
execute if predicate rb:chance_8 run scoreboard players set #RecruitRaidPool PVE 3
execute if predicate rb:chance_8 run scoreboard players set #RecruitRaidPool PVE 4
execute if predicate rb:chance_20 run scoreboard players set #RecruitRaidPool PVE 9
execute if score #RecruitRaidPool PVE matches 1 run function rb:pve/waves/recruit_raid/pool_general_new_weak
execute if score #RecruitRaidPool PVE matches 2 run function rb:pve/waves/recruit_raid/pool_general_new_mid
execute if score #RecruitRaidPool PVE matches 3 run function rb:pve/waves/recruit_raid/pool_general_new_elite
execute if score #RecruitRaidPool PVE matches 4 run function rb:pve/waves/recruit_raid/pool_general_weak
execute if score #RecruitRaidPool PVE matches 9 run function rb:pve/waves/recruit_raid/pool_general_mage
execute if score #RecruitRaidPool PVE matches 1..3 if score #CustomRecruitPick RNG matches 0..529 run function rb:pve/waves/recruits_custom/dispatch
