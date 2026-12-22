# Uniform binary rejection sampler for 7 entries.
scoreboard players set #FillKnightlyB01 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillKnightlyB01 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillKnightlyB01 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #FillKnightlyB01 RNG 4
execute if score #FillKnightlyB01 RNG matches 8.. run function rb:pve/waves/spawn_fill/generated/knightly_b01_roll
