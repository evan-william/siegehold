scoreboard players set #RecruitRaidWeakPick RNG 0
execute if predicate rb:chance_50 run scoreboard players add #RecruitRaidWeakPick RNG 1
execute if predicate rb:chance_50 run scoreboard players add #RecruitRaidWeakPick RNG 2
execute if predicate rb:chance_50 run scoreboard players add #RecruitRaidWeakPick RNG 4
execute if predicate rb:chance_50 run scoreboard players add #RecruitRaidWeakPick RNG 8
execute if score #RecruitRaidWeakPick RNG matches 12.. run function rb:pve/waves/recruit_raid/pool_general_weak_roll
