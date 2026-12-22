scoreboard players set #HexboundBattlePick RNG 0
execute if predicate rb:chance_50 run scoreboard players add #HexboundBattlePick RNG 1
execute if predicate rb:chance_50 run scoreboard players add #HexboundBattlePick RNG 2
execute if predicate rb:chance_50 run scoreboard players add #HexboundBattlePick RNG 4
execute if predicate rb:chance_50 run scoreboard players add #HexboundBattlePick RNG 8
execute if score #HexboundBattlePick RNG matches 0 run function rb:pve/waves/recruit_raid/hexbound/battle_00
execute if score #HexboundBattlePick RNG matches 1 run function rb:pve/waves/recruit_raid/hexbound/battle_01
execute if score #HexboundBattlePick RNG matches 2 run function rb:pve/waves/recruit_raid/hexbound/battle_02
execute if score #HexboundBattlePick RNG matches 3 run function rb:pve/waves/recruit_raid/hexbound/battle_03
execute if score #HexboundBattlePick RNG matches 4 run function rb:pve/waves/recruit_raid/hexbound/battle_04
execute if score #HexboundBattlePick RNG matches 5 run function rb:pve/waves/recruit_raid/hexbound/battle_05
execute if score #HexboundBattlePick RNG matches 6 run function rb:pve/waves/recruit_raid/hexbound/battle_06
execute if score #HexboundBattlePick RNG matches 7 run function rb:pve/waves/recruit_raid/hexbound/battle_07
execute if score #HexboundBattlePick RNG matches 8 run function rb:pve/waves/recruit_raid/hexbound/battle_08
execute if score #HexboundBattlePick RNG matches 9 run function rb:pve/waves/recruit_raid/hexbound/battle_09
execute if score #HexboundBattlePick RNG matches 10 run function rb:pve/waves/recruit_raid/hexbound/battle_10
execute if score #HexboundBattlePick RNG matches 11 run function rb:pve/waves/recruit_raid/hexbound/battle_11
execute if score #HexboundBattlePick RNG matches 12 run function rb:pve/waves/recruit_raid/hexbound/battle_00
execute if score #HexboundBattlePick RNG matches 13 run function rb:pve/waves/recruit_raid/hexbound/battle_01
execute if score #HexboundBattlePick RNG matches 14 run function rb:pve/waves/recruit_raid/hexbound/battle_02
execute if score #HexboundBattlePick RNG matches 15 run function rb:pve/waves/recruit_raid/hexbound/battle_03
