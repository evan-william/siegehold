scoreboard players set #GateRespawnDelay PVE_Timer 0
kill @e[type=sheep,tag=PVEGateLure,distance=..2]
summon sheep ~ ~ ~ {CustomName:'{"text":"Castle Gate Lure","color":"aqua"}',CustomNameVisible:0b,Tags:["PVEGateLure"],NoAI:1b,Invisible:1b,Silent:1b,DeathLootTable:"minecraft:empty",Health:1000f,Attributes:[{Name:"generic.max_health",Base:1000.0d}]}
execute unless score #GateBreached PVE matches 1.. run team join Defender @e[type=sheep,tag=PVEGateLure,distance=..2]
effect give @e[type=sheep,tag=PVEGateLure,distance=..2] minecraft:invisibility 999999 0 true
tellraw @a [{"text":"[PVE Gate] ","color":"aqua","bold":true},{"text":"Manual main gate lure spawned.","color":"gray"}]
