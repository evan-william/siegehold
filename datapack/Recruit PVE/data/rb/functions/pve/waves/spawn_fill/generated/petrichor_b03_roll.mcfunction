# Uniform binary rejection sampler for 1 entries.
scoreboard players set #FillPetrichorB03 RNG 1
execute if score #FillPetrichorB03 RNG matches 2.. run function rb:pve/waves/spawn_fill/generated/petrichor_b03_roll
