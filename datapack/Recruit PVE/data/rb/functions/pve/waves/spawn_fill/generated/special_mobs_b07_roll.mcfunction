# Uniform binary rejection sampler for 6 entries.
scoreboard players set #FillSpecialMobsB07 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillSpecialMobsB07 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillSpecialMobsB07 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #FillSpecialMobsB07 RNG 4
execute if score #FillSpecialMobsB07 RNG matches 7.. run function rb:pve/waves/spawn_fill/generated/special_mobs_b07_roll
