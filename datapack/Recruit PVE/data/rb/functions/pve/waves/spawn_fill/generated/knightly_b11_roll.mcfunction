# Uniform binary rejection sampler for 1 entries.
scoreboard players set #FillKnightlyB11 RNG 1
execute if score #FillKnightlyB11 RNG matches 2.. run function rb:pve/waves/spawn_fill/generated/knightly_b11_roll
