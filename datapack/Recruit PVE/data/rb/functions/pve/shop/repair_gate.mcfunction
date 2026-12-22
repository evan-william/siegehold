execute as @p[team=Defender,distance=..7,limit=1] run scoreboard players add @s PVE_EmeraldSpent 64
execute as @e[tag=PVESideGate,distance=..7,limit=1] store result score SideGate GateTracker run data get entity @s Health
execute if entity @e[tag=PVESideGate,distance=..7] run scoreboard players add SideGate GateTracker 200
execute if score SideGate GateTracker matches 751.. run scoreboard players set SideGate GateTracker 750
execute as @e[tag=PVESideGate,distance=..7,limit=1] store result entity @s Health float 1 run scoreboard players get SideGate GateTracker
execute if entity @e[tag=PVESideGate,distance=..7] run scoreboard players set #SideGateBreached PVE 0
execute unless entity @e[tag=PVESideGate,distance=..7] as @e[tag=PVEGate,limit=1] store result score Gate GateTracker run data get entity @s Health
execute unless entity @e[tag=PVESideGate,distance=..7] run scoreboard players add Gate GateTracker 200
execute if score Gate GateTracker matches 1001.. run scoreboard players set Gate GateTracker 1000
execute unless entity @e[tag=PVESideGate,distance=..7] as @e[tag=PVEGate,limit=1] store result entity @s Health float 1 run scoreboard players get Gate GateTracker
execute unless entity @e[tag=PVESideGate,distance=..7] if entity @e[tag=PVEGate] run scoreboard players set #GateBreached PVE 0
particle minecraft:happy_villager ~ ~1 ~ 1 1 1 0.05 45 normal
playsound minecraft:block.anvil.use master @a[distance=..50] ~ ~ ~ 2 1.0
tellraw @a [{"text":"[Siege PVE] ","color":"gold","bold":true},{"text":"Gate repaired +200 HP.","color":"aqua"}]
kill @s
