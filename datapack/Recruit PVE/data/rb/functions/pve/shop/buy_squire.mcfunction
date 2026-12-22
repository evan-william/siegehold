execute as @p[team=Defender,distance=..7,limit=1] run scoreboard players add @s PVE_EmeraldSpent 6
execute at @s run summon recruits:recruit ~ ~ ~ {CustomName:'{"text":"Squire","color":"yellow"}',CustomNameVisible:1b,Team:"Defender",Tags:["PVEDefender","PVEBoughtUnit","PVESquire"],PersistenceRequired:1b,ArmorItems:[{},{},{id:"magistuarmory:brigandine_chestplate",Count:1b},{}],HandItems:[{id:"magistuarmoryaddon:training_sword",Count:1b},{id:"minecraft:shield",Count:1b}],Attributes:[{Name:"generic.max_health",Base:26.0d},{Name:"generic.attack_damage",Base:3.0d},{Name:"generic.movement_speed",Base:0.31d},{Name:"generic.knockback_resistance",Base:0.12d}]}
execute as @e[tag=PVESquire,sort=nearest,limit=1] at @s run data merge entity @s {Health:26f}
kill @s
