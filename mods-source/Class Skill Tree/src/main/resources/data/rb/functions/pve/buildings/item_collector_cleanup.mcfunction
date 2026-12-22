fill ~-2 ~-1 ~-2 ~2 ~-1 ~2 minecraft:air replace minecraft:stone_bricks
fill ~-1 ~ ~-1 ~1 ~ ~1 minecraft:air replace minecraft:polished_andesite
execute if block ~0 ~0 ~ minecraft:chest run setblock ~0 ~0 ~ minecraft:air
execute if block ~0 ~1 ~ minecraft:hopper run setblock ~0 ~1 ~ minecraft:air
fill ~-1 ~0 ~-1 ~1 ~0 ~1 minecraft:air replace minecraft:andesite_wall
fill ~-1 ~1 ~-1 ~1 ~1 ~1 minecraft:air replace minecraft:green_stained_glass
fill ~-1 ~1 ~-1 ~1 ~1 ~1 minecraft:air replace minecraft:green_stained_glass_pane
fill ~-1 ~2 ~-1 ~1 ~2 ~1 minecraft:air replace minecraft:glass
fill ~-1 ~2 ~-1 ~1 ~2 ~1 minecraft:air replace minecraft:glass_pane
fill ~-1 ~3 ~-1 ~1 ~3 ~1 minecraft:air replace minecraft:chain
execute if block ~0 ~3 ~ minecraft:end_rod run setblock ~0 ~3 ~ minecraft:air
