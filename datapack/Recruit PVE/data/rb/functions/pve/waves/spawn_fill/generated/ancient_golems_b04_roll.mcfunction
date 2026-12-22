# Uniform binary rejection sampler for 2 entries.
scoreboard players set #FillAncientGolemsB04 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillAncientGolemsB04 RNG 1
execute if score #FillAncientGolemsB04 RNG matches 3.. run function rb:pve/waves/spawn_fill/generated/ancient_golems_b04_roll
