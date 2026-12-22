# Uniform binary rejection sampler for 1 entries.
scoreboard players set #FillPetrichorB09 RNG 1
execute if score #FillPetrichorB09 RNG matches 2.. run function rb:pve/waves/spawn_fill/generated/petrichor_b09_roll
