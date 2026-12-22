# Uniform binary rejection sampler for 46 entries.
scoreboard players set #FillBossB13 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillBossB13 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillBossB13 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #FillBossB13 RNG 4
execute if predicate rb:chance_50 run scoreboard players add #FillBossB13 RNG 8
execute if predicate rb:chance_50 run scoreboard players add #FillBossB13 RNG 16
execute if predicate rb:chance_50 run scoreboard players add #FillBossB13 RNG 32
execute if score #FillBossB13 RNG matches 47.. run function rb:pve/waves/spawn_fill/generated/boss_b13_roll
