# Uniform binary rejection sampler for 3 entries.
scoreboard players set #FillEnemyExpansionB10 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillEnemyExpansionB10 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillEnemyExpansionB10 RNG 2
execute if score #FillEnemyExpansionB10 RNG matches 4.. run function rb:pve/waves/spawn_fill/generated/enemy_expansion_b10_roll
