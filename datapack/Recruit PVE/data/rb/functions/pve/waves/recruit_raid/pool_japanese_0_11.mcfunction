scoreboard players set #CustomRecruitPick RNG 0
execute if predicate rb:chance_50 run scoreboard players add #CustomRecruitPick RNG 1
execute if predicate rb:chance_50 run scoreboard players add #CustomRecruitPick RNG 2
execute if predicate rb:chance_50 run scoreboard players add #CustomRecruitPick RNG 4
execute if predicate rb:chance_50 run scoreboard players add #CustomRecruitPick RNG 8
execute if score #CustomRecruitPick RNG matches 12.. run function rb:pve/waves/recruit_raid/pool_japanese_0_11
