# Uniform binary rejection sampler for 53 entries.
scoreboard players set #FillSpellcastersB07 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillSpellcastersB07 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillSpellcastersB07 RNG 2
execute if predicate rb:chance_50 run scoreboard players add #FillSpellcastersB07 RNG 4
execute if predicate rb:chance_50 run scoreboard players add #FillSpellcastersB07 RNG 8
execute if predicate rb:chance_50 run scoreboard players add #FillSpellcastersB07 RNG 16
execute if predicate rb:chance_50 run scoreboard players add #FillSpellcastersB07 RNG 32
execute if score #FillSpellcastersB07 RNG matches 54.. run function rb:pve/waves/spawn_fill/generated/spellcasters_b07_roll
