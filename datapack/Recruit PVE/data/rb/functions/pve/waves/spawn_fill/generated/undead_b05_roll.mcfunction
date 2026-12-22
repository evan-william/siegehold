# Uniform binary rejection sampler for 32 entries.
scoreboard players set #FillUndeadB05 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillUndeadB05 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillUndeadB05 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #FillUndeadB05 RNG 4
execute if predicate rb:chance_50 run scoreboard players add #FillUndeadB05 RNG 8
execute if predicate rb:chance_50 run scoreboard players add #FillUndeadB05 RNG 16
execute if score #FillUndeadB05 RNG matches 33.. run function rb:pve/waves/spawn_fill/generated/undead_b05_roll
