scoreboard players set #HexboundRecruitPick RNG 0
execute if predicate rb:chance_50 run scoreboard players add #HexboundRecruitPick RNG 1
execute if predicate rb:chance_50 run scoreboard players add #HexboundRecruitPick RNG 2
execute if predicate rb:chance_50 run scoreboard players add #HexboundRecruitPick RNG 4
execute if predicate rb:chance_50 run scoreboard players add #HexboundRecruitPick RNG 8
execute if predicate rb:chance_10 run scoreboard players set #HexboundRecruitPick RNG 16
execute if predicate rb:chance_10 run scoreboard players set #HexboundRecruitPick RNG 17
execute if score #HexboundRecruitPick RNG matches 0 run function rb:pve/waves/recruit_raid/hexbound/unit_00
execute if score #HexboundRecruitPick RNG matches 1 run function rb:pve/waves/recruit_raid/hexbound/unit_01
execute if score #HexboundRecruitPick RNG matches 2 run function rb:pve/waves/recruit_raid/hexbound/unit_02
execute if score #HexboundRecruitPick RNG matches 3 run function rb:pve/waves/recruit_raid/hexbound/unit_03
execute if score #HexboundRecruitPick RNG matches 4 run function rb:pve/waves/recruit_raid/hexbound/unit_04
execute if score #HexboundRecruitPick RNG matches 5 run function rb:pve/waves/recruit_raid/hexbound/unit_05
execute if score #HexboundRecruitPick RNG matches 6 run function rb:pve/waves/recruit_raid/hexbound/unit_06
execute if score #HexboundRecruitPick RNG matches 7 run function rb:pve/waves/recruit_raid/hexbound/unit_07
execute if score #HexboundRecruitPick RNG matches 8 run function rb:pve/waves/recruit_raid/hexbound/unit_08
execute if score #HexboundRecruitPick RNG matches 9 run function rb:pve/waves/recruit_raid/hexbound/unit_09
execute if score #HexboundRecruitPick RNG matches 10 run function rb:pve/waves/recruit_raid/hexbound/unit_10
execute if score #HexboundRecruitPick RNG matches 11 run function rb:pve/waves/recruit_raid/hexbound/unit_11
execute if score #HexboundRecruitPick RNG matches 12 run function rb:pve/waves/recruit_raid/hexbound/unit_12
execute if score #HexboundRecruitPick RNG matches 13 run function rb:pve/waves/recruit_raid/hexbound/unit_13
execute if score #HexboundRecruitPick RNG matches 14 run function rb:pve/waves/recruit_raid/hexbound/unit_14
execute if score #HexboundRecruitPick RNG matches 15 run function rb:pve/waves/recruit_raid/hexbound/unit_15
execute if score #HexboundRecruitPick RNG matches 16 run function rb:pve/waves/recruit_raid/hexbound/unit_16
execute if score #HexboundRecruitPick RNG matches 17 run function rb:pve/waves/recruit_raid/hexbound/unit_17
