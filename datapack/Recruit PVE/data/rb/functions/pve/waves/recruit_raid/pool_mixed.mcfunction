scoreboard players set #RecruitRaidPool PVE 0
scoreboard players set #CustomRecruitPick RNG 999
execute if predicate rb:chance_50 run scoreboard players add #RecruitRaidPool PVE 1
execute if predicate rb:chance_50 run scoreboard players add #RecruitRaidPool PVE 2
execute if predicate rb:chance_50 run scoreboard players add #RecruitRaidPool PVE 4
execute if predicate rb:chance_50 run scoreboard players add #RecruitRaidPool PVE 8
execute if predicate rb:chance_20 run scoreboard players set #RecruitRaidPool PVE 16
execute if score #RecruitRaidPool PVE matches 0 run function rb:pve/waves/recruit_raid/pool_general_new_weak
execute if score #RecruitRaidPool PVE matches 1 run function rb:pve/waves/recruit_raid/pool_general_new_mid
execute if score #RecruitRaidPool PVE matches 2 run function rb:pve/waves/recruit_raid/pool_general_new_elite
execute if score #RecruitRaidPool PVE matches 3 run function rb:pve/waves/recruit_raid/pool_general_weak
execute if score #RecruitRaidPool PVE matches 4 run function rb:pve/waves/recruit_raid/pool_japanese_new
execute if score #RecruitRaidPool PVE matches 5 run function rb:pve/waves/recruit_raid/pool_japanese_0_11
execute if score #RecruitRaidPool PVE matches 6 run function rb:pve/waves/recruit_raid/pool_japanese_150_209
execute if score #RecruitRaidPool PVE matches 7 run function rb:pve/waves/recruit_raid/pool_pirate
execute if score #RecruitRaidPool PVE matches 8 run function rb:pve/waves/recruit_raid/pool_hexbound
execute if score #RecruitRaidPool PVE matches 9 run function rb:pve/waves/recruit_raid/pool_mixed_all_recruits
execute if score #RecruitRaidPool PVE matches 10 run function rb:pve/waves/recruit_raid/pool_pirate
execute if score #RecruitRaidPool PVE matches 11 run function rb:pve/waves/recruit_raid/pool_hexbound
execute if score #RecruitRaidPool PVE matches 12 run function rb:pve/waves/recruit_raid/pool_general_new_weak
execute if score #RecruitRaidPool PVE matches 13 run function rb:pve/waves/recruit_raid/pool_japanese_new
execute if score #RecruitRaidPool PVE matches 14 run function rb:pve/waves/recruit_raid/pool_general_new_mid
execute if score #RecruitRaidPool PVE matches 15 run function rb:pve/waves/recruit_raid/pool_mixed_all_recruits
execute if score #RecruitRaidPool PVE matches 16 run function rb:pve/waves/recruit_raid/pool_mixed_mage
execute if score #CustomRecruitPick RNG matches 0..529 run function rb:pve/waves/recruits_custom/dispatch
