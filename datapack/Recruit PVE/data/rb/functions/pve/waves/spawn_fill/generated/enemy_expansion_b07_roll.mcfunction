# Uniform binary rejection sampler for 2 entries.
scoreboard players set #FillEnemyExpansionB07 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillEnemyExpansionB07 RNG 1
execute if score #FillEnemyExpansionB07 RNG matches 3.. run function rb:pve/waves/spawn_fill/generated/enemy_expansion_b07_roll
