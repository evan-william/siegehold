# Uniform binary rejection sampler for 3 entries.
scoreboard players set #FillSpellcastersB06 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillSpellcastersB06 RNG 1
execute if predicate rb:chance_50 run scoreboard players add #FillSpellcastersB06 RNG 2
execute if score #FillSpellcastersB06 RNG matches 4.. run function rb:pve/waves/spawn_fill/generated/spellcasters_b06_roll
