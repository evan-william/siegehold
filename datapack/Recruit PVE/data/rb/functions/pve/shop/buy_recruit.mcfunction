execute as @p[team=Defender,distance=..7,limit=1] run scoreboard players add @s PVE_EmeraldSpent 4
execute at @s run summon recruits:recruit ~ ~ ~ {CustomName:'{"text":"Recruit","color":"green"}',CustomNameVisible:1b,Team:"Defender",Tags:["PVEDefender","PVEBoughtUnit","PVERecruit"],PersistenceRequired:1b,ArmorItems:[{},{},{},{}],HandItems:[{id:"minecraft:wooden_sword",Count:1b},{}],Attributes:[{Name:"generic.max_health",Base:24.0d},{Name:"generic.attack_damage",Base:2.5d},{Name:"generic.movement_speed",Base:0.31d},{Name:"generic.knockback_resistance",Base:0.1d}]}
execute as @e[tag=PVERecruit,sort=nearest,limit=1] at @s run data merge entity @s {Health:24f}
kill @s
