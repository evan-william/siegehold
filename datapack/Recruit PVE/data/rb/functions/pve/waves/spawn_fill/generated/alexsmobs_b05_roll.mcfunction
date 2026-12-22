# Uniform binary rejection sampler for 18 entries.
scoreboard players set #FillAlexsmobsB05 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillAlexsmobsB05 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillAlexsmobsB05 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #FillAlexsmobsB05 RNG 4
execute if predicate rb:chance_50 run scoreboard players add #FillAlexsmobsB05 RNG 8
execute if predicate rb:chance_50 run scoreboard players add #FillAlexsmobsB05 RNG 16
execute if score #FillAlexsmobsB05 RNG matches 19.. run function rb:pve/waves/spawn_fill/generated/alexsmobs_b05_roll
