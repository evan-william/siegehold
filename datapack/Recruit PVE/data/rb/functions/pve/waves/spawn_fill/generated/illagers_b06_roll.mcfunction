# Uniform binary rejection sampler for 17 entries.
scoreboard players set #FillIllagersB06 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillIllagersB06 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillIllagersB06 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #FillIllagersB06 RNG 4
execute if predicate rb:chance_50 run scoreboard players add #FillIllagersB06 RNG 8
execute if predicate rb:chance_50 run scoreboard players add #FillIllagersB06 RNG 16
execute if score #FillIllagersB06 RNG matches 18.. run function rb:pve/waves/spawn_fill/generated/illagers_b06_roll
