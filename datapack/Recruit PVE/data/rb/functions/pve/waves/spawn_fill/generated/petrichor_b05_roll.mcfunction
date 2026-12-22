# Uniform binary rejection sampler for 2 entries.
scoreboard players set #FillPetrichorB05 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillPetrichorB05 RNG 1
execute if score #FillPetrichorB05 RNG matches 3.. run function rb:pve/waves/spawn_fill/generated/petrichor_b05_roll
