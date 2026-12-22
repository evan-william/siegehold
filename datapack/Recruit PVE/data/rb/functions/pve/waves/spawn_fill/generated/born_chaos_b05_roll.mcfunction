# Uniform binary rejection sampler for 24 entries.
scoreboard players set #FillBornChaosB05 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillBornChaosB05 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillBornChaosB05 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #FillBornChaosB05 RNG 4
execute if predicate rb:chance_50 run scoreboard players add #FillBornChaosB05 RNG 8
execute if predicate rb:chance_50 run scoreboard players add #FillBornChaosB05 RNG 16
execute if score #FillBornChaosB05 RNG matches 25.. run function rb:pve/waves/spawn_fill/generated/born_chaos_b05_roll
