scoreboard players set #CustomRecruitPick RNG 0
execute if predicate rb:chance_50 run scoreboard players add #CustomRecruitPick RNG 1
execute if predicate rb:chance_50 run scoreboard players add #CustomRecruitPick RNG 2
execute if predicate rb:chance_50 run scoreboard players add #CustomRecruitPick RNG 4
execute if predicate rb:chance_50 run scoreboard players add #CustomRecruitPick RNG 8
execute if predicate rb:chance_50 run scoreboard players add #CustomRecruitPick RNG 16
execute if predicate rb:chance_50 run scoreboard players add #CustomRecruitPick RNG 32
execute if predicate rb:chance_50 run scoreboard players add #CustomRecruitPick RNG 64
execute if predicate rb:chance_50 run scoreboard players add #CustomRecruitPick RNG 128
execute if predicate rb:chance_50 run scoreboard players add #CustomRecruitPick RNG 256
execute if predicate rb:chance_50 run scoreboard players add #CustomRecruitPick RNG 512
execute if score #CustomRecruitPick RNG matches 530.. run function rb:pve/waves/recruit_raid/pool_mixed_all_recruits
