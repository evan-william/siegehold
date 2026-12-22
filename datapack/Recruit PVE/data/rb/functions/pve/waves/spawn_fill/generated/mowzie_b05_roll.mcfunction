# Uniform binary rejection sampler for 6 entries.
scoreboard players set #FillMowzieB05 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillMowzieB05 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillMowzieB05 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #FillMowzieB05 RNG 4
execute if score #FillMowzieB05 RNG matches 7.. run function rb:pve/waves/spawn_fill/generated/mowzie_b05_roll
