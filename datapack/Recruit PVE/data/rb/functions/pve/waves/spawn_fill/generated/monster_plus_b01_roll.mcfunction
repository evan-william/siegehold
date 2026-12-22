# Uniform binary rejection sampler for 2 entries.
scoreboard players set #FillMonsterPlusB01 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillMonsterPlusB01 RNG 1
execute if score #FillMonsterPlusB01 RNG matches 3.. run function rb:pve/waves/spawn_fill/generated/monster_plus_b01_roll
