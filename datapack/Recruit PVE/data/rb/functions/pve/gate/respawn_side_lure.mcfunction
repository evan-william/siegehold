kill @e[type=sheep,tag=PVESideGateLure]
kill @e[type=pig,tag=PVESideGateLure]
summon sheep ~ ~ ~ {CustomName:'{"text":"Side Gate Lure","color":"aqua"}',CustomNameVisible:0b,Tags:["PVESideGateLure"],NoAI:1b,Invisible:1b,Silent:1b,DeathLootTable:"minecraft:empty",Health:1000f,Attributes:[{Name:"generic.max_health",Base:1000.0d}]}
team join Defender @e[type=sheep,tag=PVESideGateLure,distance=..1]
effect give @e[type=sheep,tag=PVESideGateLure,distance=..1] minecraft:invisibility 999999 0 true
effect give @e[type=sheep,tag=PVESideGateLure,distance=..1] minecraft:resistance 999999 4 true
