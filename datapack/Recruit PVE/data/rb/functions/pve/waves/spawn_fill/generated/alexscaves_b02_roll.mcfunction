# Uniform binary rejection sampler for 2 entries.
scoreboard players set #FillAlexscavesB02 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillAlexscavesB02 RNG 1
execute if score #FillAlexscavesB02 RNG matches 3.. run function rb:pve/waves/spawn_fill/generated/alexscaves_b02_roll
