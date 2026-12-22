# Uniform binary rejection sampler for 5 entries.
scoreboard players set #FillBossB15 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillBossB15 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillBossB15 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #FillBossB15 RNG 4
execute if score #FillBossB15 RNG matches 6.. run function rb:pve/waves/spawn_fill/generated/boss_b15_roll
