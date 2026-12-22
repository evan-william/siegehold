# Uniform binary rejection sampler for 13 entries.
scoreboard players set #FillIceFireB07 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillIceFireB07 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillIceFireB07 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #FillIceFireB07 RNG 4
execute if predicate rb:chance_50 run scoreboard players add #FillIceFireB07 RNG 8
execute if score #FillIceFireB07 RNG matches 14.. run function rb:pve/waves/spawn_fill/generated/ice_fire_b07_roll
