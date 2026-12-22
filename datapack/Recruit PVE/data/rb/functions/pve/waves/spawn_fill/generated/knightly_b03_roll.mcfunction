# Uniform binary rejection sampler for 9 entries.
scoreboard players set #FillKnightlyB03 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillKnightlyB03 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillKnightlyB03 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #FillKnightlyB03 RNG 4
execute if predicate rb:chance_50 run scoreboard players add #FillKnightlyB03 RNG 8
execute if score #FillKnightlyB03 RNG matches 10.. run function rb:pve/waves/spawn_fill/generated/knightly_b03_roll
