# Uniform binary rejection sampler for 53 entries.
scoreboard players set #FillBossB11 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillBossB11 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillBossB11 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #FillBossB11 RNG 4
execute if predicate rb:chance_50 run scoreboard players add #FillBossB11 RNG 8
execute if predicate rb:chance_50 run scoreboard players add #FillBossB11 RNG 16
execute if predicate rb:chance_50 run scoreboard players add #FillBossB11 RNG 32
execute if score #FillBossB11 RNG matches 54.. run function rb:pve/waves/spawn_fill/generated/boss_b11_roll
