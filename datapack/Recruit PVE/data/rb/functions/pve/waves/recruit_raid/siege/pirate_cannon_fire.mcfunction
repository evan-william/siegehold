scoreboard players set @s Cooldown 0
playsound minecraft:entity.generic.explode master @a[distance=..90] ~ ~ ~ 2.8 0.55
playsound minecraft:block.anvil.land master @a[distance=..90] ~ ~ ~ 2.0 0.6
playsound minecraft:item.firecharge.use master @a[distance=..90] ~ ~ ~ 2.5 0.75
particle minecraft:campfire_cosy_smoke ^ ^1.05 ^1.45 0.45 0.25 0.45 0.08 55 force @a
particle minecraft:flame ^ ^1.05 ^1.45 0.18 0.12 0.18 0.04 35 force @a
particle minecraft:explosion ^ ^1.05 ^1.55 0.1 0.1 0.1 0.01 1 force @a
summon arrow ^ ^1.15 ^1.8 {Tags:["PVEPirateDeckCannonShell"],NoGravity:1b,Motion:[0.0,0.0,0.0],damage:0.0d,pickup:0b,Silent:1b}
execute as @e[type=arrow,tag=PVEPirateDeckCannonShell,tag=!PVEPirateDeckCannonShellReady,distance=..4,limit=1,sort=nearest] at @s rotated as @e[tag=PVEPirateCannon,distance=..8,limit=1,sort=nearest] run tp @s ~ ~ ~ ~ ~
tag @e[type=arrow,tag=PVEPirateDeckCannonShell,tag=!PVEPirateDeckCannonShellReady,distance=..4,limit=1,sort=nearest] add PVEPirateDeckCannonShellReady
