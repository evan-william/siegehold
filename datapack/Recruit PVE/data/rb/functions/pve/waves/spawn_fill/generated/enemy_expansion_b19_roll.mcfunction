# Uniform binary rejection sampler for 1 entries.
scoreboard players set #FillEnemyExpansionB19 RNG 1
execute if score #FillEnemyExpansionB19 RNG matches 2.. run function rb:pve/waves/spawn_fill/generated/enemy_expansion_b19_roll
