# Uniform binary rejection sampler for 1 entries.
scoreboard players set #FillEnemyExpansionB06 RNG 1
execute if score #FillEnemyExpansionB06 RNG matches 2.. run function rb:pve/waves/spawn_fill/generated/enemy_expansion_b06_roll
