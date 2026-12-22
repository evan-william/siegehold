# Uniform binary rejection sampler for 2 entries.
scoreboard players set #FillBossB17 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillBossB17 RNG 1
execute if score #FillBossB17 RNG matches 3.. run function rb:pve/waves/spawn_fill/generated/boss_b17_roll
