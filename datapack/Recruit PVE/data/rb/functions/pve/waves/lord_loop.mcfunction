scoreboard players add @s Cooldown 1
execute if entity @s[type=mowziesmobs:ferrous_wroughtnaut] if entity @e[tag=PVEDefender,type=!item,type=!armor_stand,distance=10..112] facing entity @e[tag=PVEDefender,type=!item,type=!armor_stand,distance=10..112,limit=1,sort=nearest] eyes rotated ~ 0 run tp @s ^ ^ ^0.14
execute if entity @s[type=mowziesmobs:ferrous_wroughtnaut] if entity @e[tag=PVEDefender,type=!item,type=!armor_stand,distance=4..10] facing entity @e[tag=PVEDefender,type=!item,type=!armor_stand,distance=4..10,limit=1,sort=nearest] eyes rotated ~ 0 run tp @s ^ ^ ^0.07
execute unless entity @s[type=mowziesmobs:ferrous_wroughtnaut] if entity @e[tag=PVEDefender,type=!item,type=!armor_stand,distance=10..112] facing entity @e[tag=PVEDefender,type=!item,type=!armor_stand,distance=10..112,limit=1,sort=nearest] eyes rotated ~ 0 run tp @s ^ ^ ^0.34
execute unless entity @s[type=mowziesmobs:ferrous_wroughtnaut] if entity @e[tag=PVEDefender,type=!item,type=!armor_stand,distance=4..10] facing entity @e[tag=PVEDefender,type=!item,type=!armor_stand,distance=4..10,limit=1,sort=nearest] eyes rotated ~ 0 run tp @s ^ ^ ^0.18
execute as @e[tag=PVEDefender,type=!item,type=!armor_stand,distance=..3.8] run damage @s 3 minecraft:mob_attack
execute if score @s Cooldown matches 35 as @e[tag=PVEDefender,type=!item,type=!armor_stand,distance=..5] run damage @s 7 minecraft:mob_attack
execute if score @s Cooldown matches 35 run particle minecraft:sweep_attack ~ ~1.4 ~ 1.1 0.2 1.1 0.01 8 normal
execute if score @s Cooldown matches 35 run playsound minecraft:entity.player.attack.sweep master @a[distance=..40] ~ ~ ~ 1.6 0.75
execute if score @s Cooldown matches 110 as @e[tag=PVEDefender,type=!item,type=!armor_stand,distance=..7] run damage @s 14 minecraft:mob_attack
execute if score @s Cooldown matches 110 run effect give @e[tag=PVEDefender,type=!item,type=!armor_stand,distance=..7] minecraft:slowness 3 1 true
execute if score @s Cooldown matches 110 run particle minecraft:explosion ~ ~0.4 ~ 1.0 0.25 1.0 0.03 5 normal
execute if score @s Cooldown matches 110 run particle block iron_block ~ ~0.3 ~ 1.2 0.22 1.2 0.18 120 normal
execute if score @s Cooldown matches 110 run playsound mowziesmobs:wroughtnaut.release1 master @a[distance=..48] ~ ~ ~ 2.4 0.7
scoreboard players set @s[scores={Cooldown=150..}] Cooldown 0
