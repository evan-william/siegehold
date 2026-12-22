# Uniform binary rejection sampler for 3 entries.
scoreboard players set #FillIceFireB02 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillIceFireB02 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillIceFireB02 RNG 2
execute if score #FillIceFireB02 RNG matches 4.. run function rb:pve/waves/spawn_fill/generated/ice_fire_b02_roll
