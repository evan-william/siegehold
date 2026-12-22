# Uniform binary rejection sampler for 10 entries.
scoreboard players set #FillSpecialMobsB02 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillSpecialMobsB02 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillSpecialMobsB02 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #FillSpecialMobsB02 RNG 4
execute if predicate rb:chance_50 run scoreboard players add #FillSpecialMobsB02 RNG 8
execute if score #FillSpecialMobsB02 RNG matches 11.. run function rb:pve/waves/spawn_fill/generated/special_mobs_b02_roll
