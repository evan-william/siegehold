effect give @s minecraft:invisibility 2 0 true
effect give @s minecraft:slowness 2 1 true
execute at @s if block ~ ~-1 ~ minecraft:air run tp @s ~ ~-0.35 ~
execute at @s if block ~ ~-1 ~ minecraft:cave_air run tp @s ~ ~-0.35 ~
execute at @s if block ~ ~-1 ~ minecraft:void_air run tp @s ~ ~-0.35 ~
execute at @s unless entity @e[team=Defender,distance=..48] run scoreboard players set @s Cooldown 0
execute at @s if entity @e[team=Defender,distance=..48] facing entity @e[team=Defender,distance=..48,limit=1,sort=nearest] eyes run tp @s ~ ~ ~ ~ ~

execute at @s rotated as @s run tp @e[tag=PVEDynastyHwachaDeck,distance=..6,limit=1,sort=nearest] ^ ^0.55 ^0.18 ~ ~
execute at @s rotated as @s run tp @e[tag=PVEDynastyHwachaFrontLip,distance=..6,limit=1,sort=nearest] ^ ^0.55 ^0.18 ~ ~
execute at @s rotated as @s run tp @e[tag=PVEDynastyHwachaRearLip,distance=..6,limit=1,sort=nearest] ^ ^0.55 ^0.18 ~ ~
execute at @s rotated as @s run tp @e[tag=PVEDynastyHwachaBackBoard,distance=..6,limit=1,sort=nearest] ^ ^1.25 ^0.65 ~ ~
execute at @s rotated as @s run tp @e[tag=PVEDynastyHwachaRackFrame,distance=..6,limit=1,sort=nearest] ^ ^1.35 ^0.88 ~ ~
execute at @s rotated as @s run tp @e[tag=PVEDynastyHwachaArrowA1,distance=..6,limit=1,sort=nearest] ^-0.55 ^1.72 ^1.34 ~ ~
execute at @s rotated as @s run tp @e[tag=PVEDynastyHwachaArrowA2,distance=..6,limit=1,sort=nearest] ^ ^1.72 ^1.34 ~ ~
execute at @s rotated as @s run tp @e[tag=PVEDynastyHwachaArrowA3,distance=..6,limit=1,sort=nearest] ^0.55 ^1.72 ^1.34 ~ ~
execute at @s rotated as @s run tp @e[tag=PVEDynastyHwachaArrowB1,distance=..6,limit=1,sort=nearest] ^-0.55 ^1.42 ^1.4 ~ ~
execute at @s rotated as @s run tp @e[tag=PVEDynastyHwachaArrowB2,distance=..6,limit=1,sort=nearest] ^ ^1.42 ^1.4 ~ ~
execute at @s rotated as @s run tp @e[tag=PVEDynastyHwachaArrowB3,distance=..6,limit=1,sort=nearest] ^0.55 ^1.42 ^1.4 ~ ~
execute at @s rotated as @s run tp @e[tag=PVEDynastyHwachaArrowC1,distance=..6,limit=1,sort=nearest] ^-0.55 ^1.12 ^1.46 ~ ~
execute at @s rotated as @s run tp @e[tag=PVEDynastyHwachaArrowC2,distance=..6,limit=1,sort=nearest] ^ ^1.12 ^1.46 ~ ~
execute at @s rotated as @s run tp @e[tag=PVEDynastyHwachaArrowC3,distance=..6,limit=1,sort=nearest] ^0.55 ^1.12 ^1.46 ~ ~
execute at @s rotated as @s run tp @e[tag=PVEDynastyHwachaRailLeft,distance=..6,limit=1,sort=nearest] ^-1.05 ^1.35 ^0.78 ~ ~
execute at @s rotated as @s run tp @e[tag=PVEDynastyHwachaRailRight,distance=..6,limit=1,sort=nearest] ^1.05 ^1.35 ^0.78 ~ ~
execute at @s rotated as @s run tp @e[tag=PVEDynastyHwachaSupport,distance=..6,limit=1,sort=nearest] ^ ^0.85 ^-0.45 ~ ~
execute at @s rotated as @s run tp @e[tag=PVEDynastyHwachaAxle,distance=..6,limit=1,sort=nearest] ^ ^0.36 ^0.0 ~ ~
execute at @s rotated as @s run tp @e[tag=PVEDynastyHwachaWheelLeft,distance=..6,limit=1,sort=nearest] ^-0.92 ^0.3 ^0.0 ~ ~
execute at @s rotated as @s run tp @e[tag=PVEDynastyHwachaWheelRight,distance=..6,limit=1,sort=nearest] ^0.92 ^0.3 ^0.0 ~ ~
execute at @s rotated as @s run tp @e[tag=PVEDynastyHwachaPusher,distance=..8,limit=1,sort=nearest] ^ ^ ^-1.35 ~ ~
execute at @s rotated as @s run tp @e[tag=PVEDynastyHwachaLabel,distance=..8,limit=1,sort=nearest] ^ ^2.55 ^0.45 ~ ~

scoreboard players add @s Cooldown 1
execute if score @s Cooldown matches 300.. at @s if entity @e[team=Defender,distance=..48,limit=1,sort=nearest] run function rb:pve/waves/recruit_raid/siege/dynasty_hwacha_start

scoreboard players add @e[tag=PVEDynastyHwachaVolley] Cooldown 1
execute at @s rotated as @s run tp @e[tag=PVEDynastyHwachaVolley,distance=..8,limit=1,sort=nearest] ^ ^1.35 ^1.85 ~ ~
execute as @e[tag=PVEDynastyHwachaVolley,scores={Cooldown=1}] at @s run function rb:pve/waves/recruit_raid/siege/dynasty_hwacha_wave
execute as @e[tag=PVEDynastyHwachaVolley,scores={Cooldown=5}] at @s run function rb:pve/waves/recruit_raid/siege/dynasty_hwacha_wave
execute as @e[tag=PVEDynastyHwachaVolley,scores={Cooldown=9}] at @s run function rb:pve/waves/recruit_raid/siege/dynasty_hwacha_wave
execute as @e[tag=PVEDynastyHwachaVolley,scores={Cooldown=13}] at @s run function rb:pve/waves/recruit_raid/siege/dynasty_hwacha_wave
execute as @e[tag=PVEDynastyHwachaVolley,scores={Cooldown=17}] at @s run function rb:pve/waves/recruit_raid/siege/dynasty_hwacha_wave
execute as @e[tag=PVEDynastyHwachaVolley,scores={Cooldown=21}] at @s run function rb:pve/waves/recruit_raid/siege/dynasty_hwacha_wave
execute as @e[tag=PVEDynastyHwachaVolley,scores={Cooldown=25}] at @s run function rb:pve/waves/recruit_raid/siege/dynasty_hwacha_wave
execute as @e[tag=PVEDynastyHwachaVolley,scores={Cooldown=29}] at @s run function rb:pve/waves/recruit_raid/siege/dynasty_hwacha_wave
kill @e[tag=PVEDynastyHwachaVolley,scores={Cooldown=32..}]
