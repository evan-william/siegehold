# Uniform binary rejection sampler for 12 entries.
scoreboard players set #FillIllagersB03 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillIllagersB03 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillIllagersB03 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #FillIllagersB03 RNG 4
execute if predicate rb:chance_50 run scoreboard players add #FillIllagersB03 RNG 8
execute if score #FillIllagersB03 RNG matches 13.. run function rb:pve/waves/spawn_fill/generated/illagers_b03_roll
