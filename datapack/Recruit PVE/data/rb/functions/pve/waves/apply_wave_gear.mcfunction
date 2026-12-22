# Progressive equipment for vanilla humanoid enemies. Existing modded/faction equipment is preserved.
execute if entity @s[tag=PVEVanillaWave,type=minecraft:zombie] run function rb:pve/waves/gear/vanilla_melee
execute if entity @s[tag=PVEVanillaWave,type=minecraft:husk] run function rb:pve/waves/gear/vanilla_melee
execute if entity @s[tag=PVEVanillaWave,type=minecraft:skeleton] run function rb:pve/waves/gear/vanilla_ranged
execute if entity @s[tag=PVEVanillaWave,type=minecraft:stray] run function rb:pve/waves/gear/vanilla_ranged
tag @s add PVEWaveGearApplied
