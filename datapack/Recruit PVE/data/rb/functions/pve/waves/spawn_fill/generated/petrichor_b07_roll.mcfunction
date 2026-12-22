# Uniform binary rejection sampler for 2 entries.
scoreboard players set #FillPetrichorB07 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillPetrichorB07 RNG 1
execute if score #FillPetrichorB07 RNG matches 3.. run function rb:pve/waves/spawn_fill/generated/petrichor_b07_roll
