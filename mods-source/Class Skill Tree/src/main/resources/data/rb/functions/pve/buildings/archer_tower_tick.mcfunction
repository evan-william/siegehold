scoreboard players add @s Cooldown 1
team join Defender @s
effect give @s minecraft:invisibility 10 0 true
effect give @s minecraft:resistance 2 0 true
execute if entity @s[tag=PVEArcherTowerLv1] run attribute @s generic.max_health base set 110
execute if entity @s[tag=PVEArcherTowerLv2] run attribute @s generic.max_health base set 170
execute if entity @s[tag=PVEArcherTowerLv3] run attribute @s generic.max_health base set 230
execute if entity @s[tag=PVEArcherTowerFresh,tag=PVEArcherTowerLv1] run data merge entity @s {Health:110f}
execute if entity @s[tag=PVEArcherTowerFresh,tag=PVEArcherTowerLv2] run data merge entity @s {Health:170f}
execute if entity @s[tag=PVEArcherTowerFresh,tag=PVEArcherTowerLv3] run data merge entity @s {Health:230f}
tag @s remove PVEArcherTowerFresh
execute if score @s Cooldown matches 40.. if entity @e[tag=PVEEnemy,distance=..42,limit=1,sort=nearest] facing entity @e[tag=PVEEnemy,distance=..42,limit=1,sort=nearest] eyes run tp @s ~ ~ ~ ~ ~
execute if score @s Cooldown matches 40.. run playsound minecraft:entity.arrow.shoot master @a[distance=..50] ~ ~ ~ 1 1.2
execute if score @s Cooldown matches 40.. run particle minecraft:crit ^ ^2 ^1 0.2 0.2 0.2 0.08 14 normal
execute if score @s Cooldown matches 40.. if entity @s[tag=PVEArcherTowerLv1] run damage @e[tag=PVEEnemy,distance=..35,limit=1,sort=nearest] 7 minecraft:arrow by @s
execute if score @s Cooldown matches 40.. if entity @s[tag=PVEArcherTowerLv2] run damage @e[tag=PVEEnemy,distance=..38,limit=1,sort=nearest] 9 minecraft:arrow by @s
execute if score @s Cooldown matches 40.. if entity @s[tag=PVEArcherTowerLv2] run damage @e[tag=PVEEnemy,distance=..38,limit=1,sort=random] 7 minecraft:arrow by @s
execute if score @s Cooldown matches 35.. if entity @s[tag=PVEArcherTowerLv3] run damage @e[tag=PVEEnemy,distance=..42,limit=1,sort=nearest] 10 minecraft:arrow by @s
execute if score @s Cooldown matches 35.. if entity @s[tag=PVEArcherTowerLv3] run damage @e[tag=PVEEnemy,distance=..42,limit=1,sort=random] 8 minecraft:arrow by @s
execute if score @s Cooldown matches 35.. if entity @s[tag=PVEArcherTowerLv3] run damage @e[tag=PVEEnemy,distance=..42,limit=1,sort=random] 8 minecraft:arrow by @s
execute if score @s Cooldown matches 35.. if entity @s[tag=PVEArcherTowerLv3] run scoreboard players set @s Cooldown 0
execute if score @s Cooldown matches 40.. unless entity @s[tag=PVEArcherTowerLv3] run scoreboard players set @s Cooldown 0