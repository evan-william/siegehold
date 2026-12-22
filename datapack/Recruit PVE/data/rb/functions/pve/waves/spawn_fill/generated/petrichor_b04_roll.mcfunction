# Uniform binary rejection sampler for 1 entries.
scoreboard players set #FillPetrichorB04 RNG 1
execute if score #FillPetrichorB04 RNG matches 2.. run function rb:pve/waves/spawn_fill/generated/petrichor_b04_roll
