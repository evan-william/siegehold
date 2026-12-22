# Uniform binary rejection sampler for 7 entries.
scoreboard players set #FillMowzieB07 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillMowzieB07 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillMowzieB07 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #FillMowzieB07 RNG 4
execute if score #FillMowzieB07 RNG matches 8.. run function rb:pve/waves/spawn_fill/generated/mowzie_b07_roll
