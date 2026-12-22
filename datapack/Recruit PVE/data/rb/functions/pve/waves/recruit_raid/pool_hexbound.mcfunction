scoreboard players set #HexboundExtraMage RNG 0
execute if predicate rb:chance_10 run scoreboard players set #HexboundExtraMage RNG 1
execute if score #HexboundExtraMage RNG matches 1 run function rb:pve/waves/recruit_raid/pool_hexbound_extra_mage
execute unless score #HexboundExtraMage RNG matches 1 run function rb:pve/waves/recruit_raid/pool_hexbound_battle
