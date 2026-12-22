# Uniform binary rejection sampler for 12 entries.
scoreboard players set #FillAlexscavesB06 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillAlexscavesB06 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillAlexscavesB06 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #FillAlexscavesB06 RNG 4
execute if predicate rb:chance_50 run scoreboard players add #FillAlexscavesB06 RNG 8
execute if score #FillAlexscavesB06 RNG matches 13.. run function rb:pve/waves/spawn_fill/generated/alexscaves_b06_roll
