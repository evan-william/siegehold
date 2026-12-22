scoreboard players set #DynastyMagePick RNG 0
execute if predicate rb:chance_50 run scoreboard players add #DynastyMagePick RNG 1
execute if predicate rb:chance_50 run scoreboard players add #DynastyMagePick RNG 2
execute if score #DynastyMagePick RNG matches 0 run function rb:pve/waves/recruit_raid/japanese_mage/unit_00
execute if score #DynastyMagePick RNG matches 1 run function rb:pve/waves/recruit_raid/japanese_mage/unit_01
execute if score #DynastyMagePick RNG matches 2 run function rb:pve/waves/recruit_raid/japanese_mage/unit_02
execute if score #DynastyMagePick RNG matches 3 run function rb:pve/waves/recruit_raid/japanese_mage/unit_03
