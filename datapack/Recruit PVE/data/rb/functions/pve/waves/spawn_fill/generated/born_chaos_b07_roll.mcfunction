# Uniform binary rejection sampler for 37 entries.
scoreboard players set #FillBornChaosB07 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillBornChaosB07 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillBornChaosB07 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #FillBornChaosB07 RNG 4
execute if predicate rb:chance_50 run scoreboard players add #FillBornChaosB07 RNG 8
execute if predicate rb:chance_50 run scoreboard players add #FillBornChaosB07 RNG 16
execute if predicate rb:chance_50 run scoreboard players add #FillBornChaosB07 RNG 32
execute if score #FillBornChaosB07 RNG matches 38.. run function rb:pve/waves/spawn_fill/generated/born_chaos_b07_roll
