# Uniform binary rejection sampler for 9 entries.
scoreboard players set #FillUndeadB04 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillUndeadB04 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillUndeadB04 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #FillUndeadB04 RNG 4
execute if predicate rb:chance_50 run scoreboard players add #FillUndeadB04 RNG 8
execute if score #FillUndeadB04 RNG matches 10.. run function rb:pve/waves/spawn_fill/generated/undead_b04_roll
