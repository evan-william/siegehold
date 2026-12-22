# Uniform binary rejection sampler for 1 entries.
scoreboard players set #FillAncientGolemsB05 RNG 1
execute if score #FillAncientGolemsB05 RNG matches 2.. run function rb:pve/waves/spawn_fill/generated/ancient_golems_b05_roll
