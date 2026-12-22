scoreboard players set #PirateRecruitPick RNG 0
execute if predicate rb:chance_50 run scoreboard players add #PirateRecruitPick RNG 1
execute if predicate rb:chance_50 run scoreboard players add #PirateRecruitPick RNG 2
execute if predicate rb:chance_50 run scoreboard players add #PirateRecruitPick RNG 4
execute if predicate rb:chance_50 run scoreboard players add #PirateRecruitPick RNG 8
execute if predicate rb:chance_20 run scoreboard players set #PirateRecruitPick RNG 16
execute if score #PirateRecruitPick RNG matches 0 run function rb:pve/waves/recruit_raid/pirate/unit_00
execute if score #PirateRecruitPick RNG matches 1 run function rb:pve/waves/recruit_raid/pirate/unit_01
execute if score #PirateRecruitPick RNG matches 2 run function rb:pve/waves/recruit_raid/pirate/unit_02
execute if score #PirateRecruitPick RNG matches 3 run function rb:pve/waves/recruit_raid/pirate/unit_03
execute if score #PirateRecruitPick RNG matches 4 run function rb:pve/waves/recruit_raid/pirate/unit_04
execute if score #PirateRecruitPick RNG matches 5 run function rb:pve/waves/recruit_raid/pirate/unit_05
execute if score #PirateRecruitPick RNG matches 6 run function rb:pve/waves/recruit_raid/pirate/unit_06
execute if score #PirateRecruitPick RNG matches 7 run function rb:pve/waves/recruit_raid/pirate/unit_07
execute if score #PirateRecruitPick RNG matches 8 run function rb:pve/waves/recruit_raid/pirate/unit_08
execute if score #PirateRecruitPick RNG matches 9 run function rb:pve/waves/recruit_raid/pirate/unit_09
execute if score #PirateRecruitPick RNG matches 10 run function rb:pve/waves/recruit_raid/pirate/unit_10
execute if score #PirateRecruitPick RNG matches 11 run function rb:pve/waves/recruit_raid/pirate/unit_11
execute if score #PirateRecruitPick RNG matches 12 run function rb:pve/waves/recruit_raid/pirate/unit_12
execute if score #PirateRecruitPick RNG matches 13 run function rb:pve/waves/recruit_raid/pirate/unit_13
execute if score #PirateRecruitPick RNG matches 14 run function rb:pve/waves/recruit_raid/pirate/unit_14
execute if score #PirateRecruitPick RNG matches 15 run function rb:pve/waves/recruit_raid/pirate/unit_15
execute if score #PirateRecruitPick RNG matches 16 run function rb:pve/waves/recruit_raid/pirate/mage_pool
