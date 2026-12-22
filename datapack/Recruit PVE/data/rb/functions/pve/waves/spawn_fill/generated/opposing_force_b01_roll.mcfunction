# Uniform binary rejection sampler for 3 entries.
scoreboard players set #FillOpposingForceB01 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillOpposingForceB01 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillOpposingForceB01 RNG 2
execute if score #FillOpposingForceB01 RNG matches 4.. run function rb:pve/waves/spawn_fill/generated/opposing_force_b01_roll
