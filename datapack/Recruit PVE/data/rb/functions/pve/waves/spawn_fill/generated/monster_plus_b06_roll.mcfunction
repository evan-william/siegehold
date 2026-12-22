# Uniform binary rejection sampler for 2 entries.
scoreboard players set #FillMonsterPlusB06 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillMonsterPlusB06 RNG 1
execute if score #FillMonsterPlusB06 RNG matches 3.. run function rb:pve/waves/spawn_fill/generated/monster_plus_b06_roll
