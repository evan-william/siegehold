scoreboard players set #GateBreached PVE 1
kill @e[tag=PVEGateLure]
tag @e[tag=PVEEnemy,tag=!PVESideEnemy] remove PVELured
scoreboard players set Gate GateTracker 0
psbossbar set rb:pve_gate clear_players
psbossbar set rb:pve_gate visible false
particle block minecraft:spruce_planks ~ ~1 ~ 2.2 2.0 2.2 0.14 420 force @a
particle minecraft:poof ~ ~1 ~ 1.8 1.6 1.8 0.14 120 force @a
fill ~-5 ~-2 ~-5 ~5 ~6 ~5 minecraft:air replace minecraft:spruce_fence
fill ~-5 ~-2 ~-5 ~5 ~6 ~5 minecraft:air replace minecraft:spruce_fence_gate
fill ~-5 ~-2 ~-5 ~5 ~6 ~5 minecraft:air replace minecraft:spruce_planks
fill ~-5 ~-2 ~-5 ~5 ~6 ~5 minecraft:air replace minecraft:spruce_slab
fill ~-5 ~-2 ~-5 ~5 ~6 ~5 minecraft:air replace minecraft:spruce_stairs
fill ~-5 ~-2 ~-5 ~5 ~6 ~5 minecraft:air replace minecraft:spruce_trapdoor
fill ~-5 ~-2 ~-5 ~5 ~6 ~5 minecraft:air replace minecraft:spruce_log
fill ~-5 ~-2 ~-5 ~5 ~6 ~5 minecraft:air replace minecraft:stripped_spruce_log
fill ~-5 ~-2 ~-5 ~5 ~6 ~5 minecraft:air replace minecraft:oak_fence
fill ~-5 ~-2 ~-5 ~5 ~6 ~5 minecraft:air replace minecraft:oak_fence_gate
fill ~-5 ~-2 ~-5 ~5 ~6 ~5 minecraft:air replace minecraft:dark_oak_fence
fill ~-5 ~-2 ~-5 ~5 ~6 ~5 minecraft:air replace minecraft:dark_oak_fence_gate
fill ~-5 ~-2 ~-5 ~5 ~6 ~5 minecraft:air replace minecraft:birch_fence
fill ~-5 ~-2 ~-5 ~5 ~6 ~5 minecraft:air replace minecraft:birch_fence_gate
title @a times 10 100 40
title @a title {"text":"GATE BREACHED","color":"dark_red","bold":true}
title @a subtitle {"text":"The attackers are hunting the King.","color":"red"}
execute as @a at @s run playsound minecraft:entity.zombie.break_wooden_door master @s ~ ~ ~ 10000 0.6
execute as @a at @s run playsound minecraft:block.wood.break master @s ~ ~ ~ 10000 0.55
execute as @a at @s run playsound war_horns:dwellers master @s ~ ~ ~ 10000 0.95
execute as @a at @s run playsound minecraft:block.anvil.land master @s ~ ~ ~ 10000 0.55
tellraw @a [{"text":"[Siege PVE] ","color":"dark_red","bold":true},{"text":"The gate is down. Protect the King inside the castle.","color":"red"}]
kill @e[type=sheep,tag=PVEGate,distance=..4]
