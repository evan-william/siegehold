# Uniform binary rejection sampler for 3 entries.
scoreboard players set #FillBossB09 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillBossB09 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillBossB09 RNG 2
execute if score #FillBossB09 RNG matches 4.. run function rb:pve/waves/spawn_fill/generated/boss_b09_roll
