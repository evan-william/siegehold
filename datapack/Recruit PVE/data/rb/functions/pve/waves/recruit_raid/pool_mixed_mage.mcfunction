scoreboard players set #MixedMagePick RNG 0
execute if predicate rb:chance_50 run scoreboard players add #MixedMagePick RNG 1
execute if predicate rb:chance_50 run scoreboard players add #MixedMagePick RNG 2
execute if score #MixedMagePick RNG matches 0 run function rb:pve/waves/recruit_raid/pool_general_mage
execute if score #MixedMagePick RNG matches 1 run function rb:pve/waves/recruit_raid/pool_japanese_mage
execute if score #MixedMagePick RNG matches 2 run function rb:pve/waves/recruit_raid/pirate/mage_pool
execute if score #MixedMagePick RNG matches 3 run function rb:pve/waves/recruit_raid/pool_hexbound
