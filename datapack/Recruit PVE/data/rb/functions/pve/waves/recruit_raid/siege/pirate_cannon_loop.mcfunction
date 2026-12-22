effect give @s minecraft:invisibility 2 0 true
effect give @s minecraft:slowness 2 1 true
execute at @s if block ~ ~-1 ~ minecraft:air run tp @s ~ ~-0.35 ~
execute at @s if block ~ ~-1 ~ minecraft:cave_air run tp @s ~ ~-0.35 ~
execute at @s if block ~ ~-1 ~ minecraft:void_air run tp @s ~ ~-0.35 ~
execute at @s unless entity @e[team=Defender,distance=..46] run scoreboard players set @s Cooldown 0
execute at @s if entity @e[team=Defender,distance=..46] facing entity @e[team=Defender,distance=..46,limit=1,sort=nearest] eyes run tp @s ~ ~ ~ ~ ~

execute at @s rotated as @s run tp @e[tag=PVEPirateCannonBase,distance=..7,limit=1,sort=nearest] ^ ^0.55 ^0.0 ~ ~
execute at @s rotated as @s run tp @e[tag=PVEPirateCannonCradle,distance=..7,limit=1,sort=nearest] ^ ^0.72 ^0.15 ~ ~
execute at @s rotated as @s run tp @e[tag=PVEPirateCannonBarrel,distance=..7,limit=1,sort=nearest] ^ ^1.05 ^0.65 ~ ~
execute at @s rotated as @s run tp @e[tag=PVEPirateCannonMuzzle,distance=..7,limit=1,sort=nearest] ^ ^1.12 ^1.62 ~ ~
execute at @s rotated as @s run tp @e[tag=PVEPirateCannonBall,distance=..7,limit=1,sort=nearest] ^ ^1.08 ^1.75 ~ ~
execute at @s rotated as @s run tp @e[tag=PVEPirateCannonAxle,distance=..7,limit=1,sort=nearest] ^ ^0.36 ^0.0 ~ ~
execute at @s rotated as @s run tp @e[tag=PVEPirateCannonWheelLeft,distance=..7,limit=1,sort=nearest] ^-0.86 ^0.28 ^0.0 ~ ~
execute at @s rotated as @s run tp @e[tag=PVEPirateCannonWheelRight,distance=..7,limit=1,sort=nearest] ^0.86 ^0.28 ^0.0 ~ ~
execute at @s rotated as @s run tp @e[tag=PVEPirateCannonPusher,distance=..8,limit=1,sort=nearest] ^ ^ ^-1.35 ~ ~
execute at @s rotated as @s run tp @e[tag=PVEPirateCannonLabel,distance=..8,limit=1,sort=nearest] ^ ^2.45 ^0.25 ~ ~

scoreboard players add @s Cooldown 1
execute if score @s Cooldown matches 180.. at @s if entity @e[team=Defender,distance=..46,limit=1,sort=nearest] run function rb:pve/waves/recruit_raid/siege/pirate_cannon_fire
