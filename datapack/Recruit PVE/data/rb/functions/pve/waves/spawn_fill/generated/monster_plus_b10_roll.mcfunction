# Uniform binary rejection sampler for 1 entries.
scoreboard players set #FillMonsterPlusB10 RNG 1
execute if score #FillMonsterPlusB10 RNG matches 2.. run function rb:pve/waves/spawn_fill/generated/monster_plus_b10_roll
