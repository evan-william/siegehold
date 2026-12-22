# Uniform binary rejection sampler for 2 entries.
scoreboard players set #FillBornChaosB02 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillBornChaosB02 RNG 1
execute if score #FillBornChaosB02 RNG matches 3.. run function rb:pve/waves/spawn_fill/generated/born_chaos_b02_roll
