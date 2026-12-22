scoreboard players set #SideGateBreached PVE 1
scoreboard players set SideGate GateTracker 0
particle block minecraft:spruce_planks ~ ~1 ~ 2.0 1.8 2.0 0.14 340 force @a
particle minecraft:poof ~ ~1 ~ 1.6 1.4 1.6 0.14 100 force @a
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
title @a times 10 80 30
title @a title {"text":"SIDE GATE BREACHED","color":"dark_red","bold":true}
title @a subtitle {"text":"Spawn D attackers are now moving toward the King.","color":"red"}
execute as @a at @s run playsound minecraft:entity.zombie.break_wooden_door master @s ~ ~ ~ 10000 0.7
execute as @a at @s run playsound war_horns:dwellers master @s ~ ~ ~ 10000 1.05
tellraw @a [{"text":"[Siege PVE] ","color":"dark_red","bold":true},{"text":"The Side Gate is down. Spawn D enemies are entering the castle.","color":"red"}]
kill @e[type=sheep,tag=PVESideGate,distance=..4]
