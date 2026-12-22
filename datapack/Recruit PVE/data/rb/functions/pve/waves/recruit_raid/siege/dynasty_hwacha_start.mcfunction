scoreboard players set @s Cooldown 0
playsound minecraft:entity.crossbow.loading_end master @a[distance=..70] ~ ~ ~ 3 0.6
playsound minecraft:block.dispenser.launch master @a[distance=..70] ~ ~ ~ 4 0.8
particle minecraft:crit ^ ^1.4 ^2.0 0.6 0.35 0.6 0.12 70 normal
summon armor_stand ^ ^1.35 ^1.85 {Tags:["PVEDynastyHwachaVolley"],Invisible:1b,Marker:1b,NoGravity:1b}
scoreboard players set @e[tag=PVEDynastyHwachaVolley,distance=..3,limit=1,sort=nearest] Cooldown 0
execute as @e[tag=PVEDynastyHwachaVolley,distance=..3,limit=1,sort=nearest] at @s rotated as @e[tag=PVEDynastyHwacha,distance=..8,limit=1,sort=nearest] run tp @s ~ ~ ~ ~ ~
