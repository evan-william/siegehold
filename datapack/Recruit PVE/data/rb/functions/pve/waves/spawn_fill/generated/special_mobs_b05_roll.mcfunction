# Uniform binary rejection sampler for 91 entries.
scoreboard players set #FillSpecialMobsB05 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillSpecialMobsB05 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillSpecialMobsB05 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #FillSpecialMobsB05 RNG 4
execute if predicate rb:chance_50 run scoreboard players add #FillSpecialMobsB05 RNG 8
execute if predicate rb:chance_50 run scoreboard players add #FillSpecialMobsB05 RNG 16
execute if predicate rb:chance_50 run scoreboard players add #FillSpecialMobsB05 RNG 32
execute if predicate rb:chance_50 run scoreboard players add #FillSpecialMobsB05 RNG 64
execute if score #FillSpecialMobsB05 RNG matches 92.. run function rb:pve/waves/spawn_fill/generated/special_mobs_b05_roll
