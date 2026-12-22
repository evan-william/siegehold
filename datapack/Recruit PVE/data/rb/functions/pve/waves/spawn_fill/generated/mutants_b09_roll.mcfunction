# Uniform binary rejection sampler for 14 entries.
scoreboard players set #FillMutantsB09 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillMutantsB09 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillMutantsB09 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #FillMutantsB09 RNG 4
execute if predicate rb:chance_50 run scoreboard players add #FillMutantsB09 RNG 8
execute if score #FillMutantsB09 RNG matches 15.. run function rb:pve/waves/spawn_fill/generated/mutants_b09_roll
