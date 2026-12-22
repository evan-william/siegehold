# Uniform binary rejection sampler for 10 entries.
scoreboard players set #FillAlexscavesB04 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillAlexscavesB04 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillAlexscavesB04 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #FillAlexscavesB04 RNG 4
execute if predicate rb:chance_50 run scoreboard players add #FillAlexscavesB04 RNG 8
execute if score #FillAlexscavesB04 RNG matches 11.. run function rb:pve/waves/spawn_fill/generated/alexscaves_b04_roll
