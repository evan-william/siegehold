fill ~-2 ~-1 ~-2 ~2 ~5 ~2 minecraft:air replace minecraft:stone_bricks
fill ~-2 ~-1 ~-2 ~2 ~5 ~2 minecraft:air replace minecraft:spruce_planks
fill ~-2 ~-1 ~-2 ~2 ~5 ~2 minecraft:air replace minecraft:polished_andesite
fill ~-2 ~-1 ~-2 ~2 ~5 ~2 minecraft:air replace minecraft:stripped_spruce_log
fill ~-2 ~-1 ~-2 ~2 ~5 ~2 minecraft:air replace minecraft:dark_oak_slab
execute if block ~-1 ~1 ~-1 minecraft:anvil run setblock ~-1 ~1 ~-1 minecraft:air
execute if block ~1 ~1 ~-1 minecraft:smithing_table run setblock ~1 ~1 ~-1 minecraft:air
execute if block ~-1 ~1 ~1 minecraft:blast_furnace run setblock ~-1 ~1 ~1 minecraft:air
execute if block ~1 ~1 ~1 minecraft:barrel run setblock ~1 ~1 ~1 minecraft:air
fill ~-2 ~-1 ~-2 ~2 ~5 ~2 minecraft:air replace minecraft:iron_bars
execute if block ~0 ~5 ~0 minecraft:lightning_rod run setblock ~0 ~5 ~0 minecraft:air
