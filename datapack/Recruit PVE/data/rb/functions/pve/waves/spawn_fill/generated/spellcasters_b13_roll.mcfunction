# Uniform binary rejection sampler for 1 entries.
scoreboard players set #FillSpellcastersB13 RNG 1
execute if score #FillSpellcastersB13 RNG matches 2.. run function rb:pve/waves/spawn_fill/generated/spellcasters_b13_roll
