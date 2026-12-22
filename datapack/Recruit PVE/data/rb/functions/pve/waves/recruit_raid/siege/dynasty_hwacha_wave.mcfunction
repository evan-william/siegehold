playsound minecraft:block.dispenser.launch master @a[distance=..70] ~ ~ ~ 4 0.65
playsound minecraft:item.crossbow.shoot master @a[distance=..70] ~ ~ ~ 4 0.75
particle minecraft:crit ^ ^ ^0.3 0.75 0.45 0.75 0.24 120 normal
particle minecraft:flame ^ ^ ^0.45 0.45 0.25 0.45 0.06 60 normal
particle minecraft:smoke ^ ^ ^0.55 0.55 0.25 0.55 0.03 45 normal

summon arrow ^-0.5 ^0.5 ^0.7 {Tags:["PVEDynastyHwachaShot"],NoGravity:1b,Motion:[0.0,0.0,0.0],damage:0.0d,pickup:0b,Silent:1b}
summon arrow ^ ^0.5 ^0.7 {Tags:["PVEDynastyHwachaShot"],NoGravity:1b,Motion:[0.0,0.0,0.0],damage:0.0d,pickup:0b,Silent:1b}
summon arrow ^0.5 ^0.5 ^0.7 {Tags:["PVEDynastyHwachaShot"],NoGravity:1b,Motion:[0.0,0.0,0.0],damage:0.0d,pickup:0b,Silent:1b}
summon arrow ^-0.5 ^0.0 ^0.7 {Tags:["PVEDynastyHwachaShot"],NoGravity:1b,Motion:[0.0,0.0,0.0],damage:0.0d,pickup:0b,Silent:1b}
summon arrow ^ ^0.0 ^0.7 {Tags:["PVEDynastyHwachaShot"],NoGravity:1b,Motion:[0.0,0.0,0.0],damage:0.0d,pickup:0b,Silent:1b}
summon arrow ^0.5 ^0.0 ^0.7 {Tags:["PVEDynastyHwachaShot"],NoGravity:1b,Motion:[0.0,0.0,0.0],damage:0.0d,pickup:0b,Silent:1b}
summon arrow ^-0.5 ^-0.5 ^0.7 {Tags:["PVEDynastyHwachaShot"],NoGravity:1b,Motion:[0.0,0.0,0.0],damage:0.0d,pickup:0b,Silent:1b}
summon arrow ^ ^-0.5 ^0.7 {Tags:["PVEDynastyHwachaShot"],NoGravity:1b,Motion:[0.0,0.0,0.0],damage:0.0d,pickup:0b,Silent:1b}
summon arrow ^0.5 ^-0.5 ^0.7 {Tags:["PVEDynastyHwachaShot"],NoGravity:1b,Motion:[0.0,0.0,0.0],damage:0.0d,pickup:0b,Silent:1b}

execute as @e[type=arrow,tag=PVEDynastyHwachaShot,tag=!PVEDynastyHwachaShotReady,distance=..4] at @s rotated as @e[tag=PVEDynastyHwachaVolley,distance=..4,limit=1,sort=nearest] run tp @s ~ ~ ~ ~ ~
tag @e[type=arrow,tag=PVEDynastyHwachaShot,tag=!PVEDynastyHwachaShotReady,distance=..4] add PVEDynastyHwachaShotReady
