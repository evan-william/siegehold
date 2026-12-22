kill @e[tag=PVEGate,distance=..8]
kill @e[type=armor_stand,tag=PVEGateAnchor,distance=..8]
kill @e[tag=PVEGateLure,distance=..8]
summon sheep ~ ~ ~ {CustomName:'{"text":"Castle Gate","color":"aqua","bold":true}',CustomNameVisible:0b,Tags:["PVEGate"],NoAI:1b,Invisible:1b,Silent:1b,DeathLootTable:"minecraft:empty",Health:1000f,Attributes:[{Name:"generic.max_health",Base:1000.0d}]}
summon armor_stand ~ ~ ~ {Tags:["PVEGateAnchor"],Invisible:1b,Marker:1b,NoGravity:1b,CustomName:'{"text":"Castle Gate Anchor","color":"aqua"}'}
summon sheep ~ ~ ~ {CustomName:'{"text":"Castle Gate Lure","color":"aqua"}',CustomNameVisible:0b,Tags:["PVEGateLure"],NoAI:1b,Invisible:1b,Silent:1b,DeathLootTable:"minecraft:empty",Health:1000f,Attributes:[{Name:"generic.max_health",Base:1000.0d}]}
team join Defender @e[tag=PVEGate,distance=..8]
team join Defender @e[tag=PVEGateLure,distance=..8]
effect give @e[tag=PVEGate,distance=..8] minecraft:invisibility 999999 0 true
effect give @e[tag=PVEGateLure,distance=..8] minecraft:invisibility 999999 0 true
effect give @e[tag=PVEGateLure,distance=..8] minecraft:resistance 999999 4 true
scoreboard players set Gate GateTracker 1000
scoreboard players set #GateBreached PVE 0
scoreboard players set #GateHandoffTick PVE_Timer 0
psbossbar set rb:pve_gate players @a
psbossbar set rb:pve_gate visible true
tellraw @a [{"text":"[Siege PVE] ","color":"gold","bold":true},{"text":"Castle Gate placed.","color":"aqua"}]
playsound minecraft:block.wood.place master @a[distance=..40] ~ ~ ~ 2 0.7
kill @s
