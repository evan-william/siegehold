# Uniform binary rejection sampler for 6 entries.
scoreboard players set #FillKnightlyB07 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillKnightlyB07 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillKnightlyB07 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #FillKnightlyB07 RNG 4
execute if score #FillKnightlyB07 RNG matches 7.. run function rb:pve/waves/spawn_fill/generated/knightly_b07_roll
