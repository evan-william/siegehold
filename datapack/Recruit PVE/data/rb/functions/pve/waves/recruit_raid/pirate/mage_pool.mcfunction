scoreboard players set #PirateMagePick RNG 0
execute if predicate rb:chance_50 run scoreboard players add #PirateMagePick RNG 1
execute if score #PirateMagePick RNG matches 0 run function rb:pve/waves/recruit_raid/pirate/unit_16
execute if score #PirateMagePick RNG matches 1 run function rb:pve/waves/recruit_raid/pirate/unit_17
