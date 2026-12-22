# Uniform binary rejection sampler for 15 entries.
scoreboard players set #FillCataclysmB06 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillCataclysmB06 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillCataclysmB06 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #FillCataclysmB06 RNG 4
execute if predicate rb:chance_50 run scoreboard players add #FillCataclysmB06 RNG 8
execute if score #FillCataclysmB06 RNG matches 16.. run function rb:pve/waves/spawn_fill/generated/cataclysm_b06_roll
