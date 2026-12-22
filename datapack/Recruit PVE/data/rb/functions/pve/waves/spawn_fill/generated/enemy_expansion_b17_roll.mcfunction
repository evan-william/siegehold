# Uniform binary rejection sampler for 1 entries.
scoreboard players set #FillEnemyExpansionB17 RNG 1
execute if score #FillEnemyExpansionB17 RNG matches 2.. run function rb:pve/waves/spawn_fill/generated/enemy_expansion_b17_roll
