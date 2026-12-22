scoreboard players set #CustomRecruitPick RNG 210
execute if predicate rb:chance_50 run scoreboard players add #CustomRecruitPick RNG 1
execute if predicate rb:chance_50 run scoreboard players add #CustomRecruitPick RNG 2
execute if predicate rb:chance_50 run scoreboard players add #CustomRecruitPick RNG 4
execute if predicate rb:chance_50 run scoreboard players add #CustomRecruitPick RNG 8
execute if predicate rb:chance_50 run scoreboard players add #CustomRecruitPick RNG 16
execute if predicate rb:chance_50 run scoreboard players add #CustomRecruitPick RNG 32
execute if predicate rb:chance_50 run scoreboard players add #CustomRecruitPick RNG 64
execute if predicate rb:chance_50 run scoreboard players add #CustomRecruitPick RNG 128
execute if score #CustomRecruitPick RNG matches 350.. run function rb:pve/waves/recruit_raid/pool_general_new_weak
