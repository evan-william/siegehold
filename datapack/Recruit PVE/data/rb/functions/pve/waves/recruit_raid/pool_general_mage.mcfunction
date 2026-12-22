scoreboard players set #GeneralMagePick RNG 0
execute if predicate rb:chance_50 run scoreboard players add #GeneralMagePick RNG 1
execute if predicate rb:chance_50 run scoreboard players add #GeneralMagePick RNG 2
execute if predicate rb:chance_50 run scoreboard players add #GeneralMagePick RNG 4
execute if score #GeneralMagePick RNG matches 0 run function rb:pve/waves/recruit_raid/general_mage/unit_00
execute if score #GeneralMagePick RNG matches 1 run function rb:pve/waves/recruit_raid/general_mage/unit_01
execute if score #GeneralMagePick RNG matches 2 run function rb:pve/waves/recruit_raid/general_mage/unit_02
execute if score #GeneralMagePick RNG matches 3 run function rb:pve/waves/recruit_raid/general_mage/unit_03
execute if score #GeneralMagePick RNG matches 4 run function rb:pve/waves/recruit_raid/general_mage/unit_04
execute if score #GeneralMagePick RNG matches 5 run function rb:pve/waves/recruit_raid/general_mage/unit_05
execute if score #GeneralMagePick RNG matches 6 run function rb:pve/waves/recruit_raid/general_mage/unit_06
execute if score #GeneralMagePick RNG matches 7 run function rb:pve/waves/recruit_raid/general_mage/unit_07
