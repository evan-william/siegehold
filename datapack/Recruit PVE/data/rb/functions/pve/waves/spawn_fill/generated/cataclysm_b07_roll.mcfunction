# Uniform binary rejection sampler for 14 entries.
scoreboard players set #FillCataclysmB07 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillCataclysmB07 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillCataclysmB07 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #FillCataclysmB07 RNG 4
execute if predicate rb:chance_50 run scoreboard players add #FillCataclysmB07 RNG 8
execute if score #FillCataclysmB07 RNG matches 15.. run function rb:pve/waves/spawn_fill/generated/cataclysm_b07_roll
