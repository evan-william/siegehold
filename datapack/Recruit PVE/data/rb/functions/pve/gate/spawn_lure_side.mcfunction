scoreboard players set #SideGateRespawnDelay PVE_Timer 0
kill @e[type=sheep,tag=PVESideGateLure,distance=..2]
summon sheep ~ ~ ~ {CustomName:'{"text":"Side Gate Lure","color":"aqua"}',CustomNameVisible:0b,Tags:["PVESideGateLure"],NoAI:1b,Invisible:1b,Silent:1b,DeathLootTable:"minecraft:empty",Health:1000f,Attributes:[{Name:"generic.max_health",Base:1000.0d}]}
team join Defender @e[type=sheep,tag=PVESideGateLure,distance=..2]
effect give @e[type=sheep,tag=PVESideGateLure,distance=..2] minecraft:invisibility 999999 0 true
tellraw @a [{"text":"[PVE Gate] ","color":"aqua","bold":true},{"text":"Manual side gate lure spawned.","color":"gray"}]
