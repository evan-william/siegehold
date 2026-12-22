# Uniform binary rejection sampler for 1 entries.
scoreboard players set #FillMonsterPlusB07 RNG 1
execute if score #FillMonsterPlusB07 RNG matches 2.. run function rb:pve/waves/spawn_fill/generated/monster_plus_b07_roll
