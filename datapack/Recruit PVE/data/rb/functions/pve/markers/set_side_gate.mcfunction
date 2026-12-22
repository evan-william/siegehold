kill @e[tag=PVESideGate,distance=..8]
kill @e[tag=PVESideGateLure,distance=..8]
kill @e[type=armor_stand,tag=PVESideGateAnchor,distance=..8]
summon sheep ~ ~ ~ {CustomName:'{"text":"Side Gate","color":"aqua","bold":true}',CustomNameVisible:0b,Tags:["PVESideGate"],NoAI:1b,Invisible:1b,Silent:1b,DeathLootTable:"minecraft:empty",Health:750f,Attributes:[{Name:"generic.max_health",Base:750.0d}]}
summon armor_stand ~ ~ ~ {Tags:["PVESideGateAnchor"],Invisible:1b,Marker:1b,NoGravity:1b,CustomName:'{"text":"Side Gate Anchor","color":"aqua"}'}
summon sheep ~ ~ ~ {CustomName:'{"text":"Side Gate Lure","color":"aqua"}',CustomNameVisible:0b,Tags:["PVESideGateLure"],NoAI:1b,Invisible:1b,Silent:1b,DeathLootTable:"minecraft:empty",Health:1000f,Attributes:[{Name:"generic.max_health",Base:1000.0d}]}
team join Defender @e[tag=PVESideGate,distance=..8]
team join Defender @e[tag=PVESideGateLure,distance=..8]
effect give @e[tag=PVESideGate,distance=..8] minecraft:invisibility 999999 0 true
effect give @e[tag=PVESideGateLure,distance=..8] minecraft:invisibility 999999 0 true
scoreboard players set SideGate GateTracker 750
scoreboard players set #SideGateBreached PVE 0
scoreboard players set #SideGateHandoffTick PVE_Timer 0
tellraw @a [{"text":"[Siege PVE] ","color":"gold","bold":true},{"text":"Side Gate placed. Spawn D enemies will route here first.","color":"aqua"}]
playsound minecraft:block.wood.place master @a[distance=..40] ~ ~ ~ 2 0.75
kill @s
