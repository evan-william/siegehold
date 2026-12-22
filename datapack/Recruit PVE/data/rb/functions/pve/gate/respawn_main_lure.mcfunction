kill @e[type=sheep,tag=PVEGateLure]
kill @e[type=pig,tag=PVEGateLure]
summon sheep ~ ~ ~ {CustomName:'{"text":"Castle Gate Lure","color":"aqua"}',CustomNameVisible:0b,Tags:["PVEGateLure"],NoAI:1b,Invisible:1b,Silent:1b,DeathLootTable:"minecraft:empty",Health:1000f,Attributes:[{Name:"generic.max_health",Base:1000.0d}]}
effect give @e[type=sheep,tag=PVEGateLure,distance=..1] minecraft:invisibility 999999 0 true
effect give @e[type=sheep,tag=PVEGateLure,distance=..1] minecraft:resistance 999999 4 true
