# Uniform binary rejection sampler for 2 entries.
scoreboard players set #FillKnightlyB02 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillKnightlyB02 RNG 1
execute if score #FillKnightlyB02 RNG matches 3.. run function rb:pve/waves/spawn_fill/generated/knightly_b02_roll
