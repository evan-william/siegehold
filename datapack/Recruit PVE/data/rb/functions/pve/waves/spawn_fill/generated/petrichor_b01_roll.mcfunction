# Uniform binary rejection sampler for 2 entries.
scoreboard players set #FillPetrichorB01 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillPetrichorB01 RNG 1
execute if score #FillPetrichorB01 RNG matches 3.. run function rb:pve/waves/spawn_fill/generated/petrichor_b01_roll
