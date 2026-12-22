# Uniform binary rejection sampler for 3 entries.
scoreboard players set #FillIllagersB05 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillIllagersB05 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillIllagersB05 RNG 2
execute if score #FillIllagersB05 RNG matches 4.. run function rb:pve/waves/spawn_fill/generated/illagers_b05_roll
