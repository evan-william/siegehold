# Uniform binary rejection sampler for 9 entries.
scoreboard players set #FillIllagersB07 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillIllagersB07 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillIllagersB07 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #FillIllagersB07 RNG 4
execute if predicate rb:chance_50 run scoreboard players add #FillIllagersB07 RNG 8
execute if score #FillIllagersB07 RNG matches 10.. run function rb:pve/waves/spawn_fill/generated/illagers_b07_roll
