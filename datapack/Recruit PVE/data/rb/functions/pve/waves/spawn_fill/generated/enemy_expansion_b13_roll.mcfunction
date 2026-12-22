# Uniform binary rejection sampler for 2 entries.
scoreboard players set #FillEnemyExpansionB13 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillEnemyExpansionB13 RNG 1
execute if score #FillEnemyExpansionB13 RNG matches 3.. run function rb:pve/waves/spawn_fill/generated/enemy_expansion_b13_roll
