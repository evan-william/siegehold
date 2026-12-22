# Uniform binary rejection sampler for 5 entries.
scoreboard players set #FillIceFireB05 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillIceFireB05 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillIceFireB05 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #FillIceFireB05 RNG 4
execute if score #FillIceFireB05 RNG matches 6.. run function rb:pve/waves/spawn_fill/generated/ice_fire_b05_roll
