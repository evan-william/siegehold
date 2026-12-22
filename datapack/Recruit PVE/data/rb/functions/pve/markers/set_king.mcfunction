kill @e[tag=PVEKing,distance=..8]
summon recruits:recruit ~ ~ ~ {CustomName:'{"text":"Defender King","color":"gold","bold":true}',CustomNameVisible:1b,Team:"Defender",Tags:["PVEKing","PVEDefender"],PersistenceRequired:1b,Health:120f,ArmorItems:[{},{},{},{}],HandItems:[{id:"minecraft:golden_sword",Count:1b},{}],Attributes:[{Name:"generic.max_health",Base:120.0d},{Name:"generic.movement_speed",Base:0.12d},{Name:"generic.knockback_resistance",Base:0.7d},{Name:"generic.attack_damage",Base:5.0d}]}
team join Defender @e[tag=PVEKing,distance=..8]
tellraw @a [{"text":"[Siege PVE] ","color":"gold","bold":true},{"text":"Defender King placed.","color":"blue"}]
playsound minecraft:item.armor.equip_gold master @a[distance=..40] ~ ~ ~ 2 0.8
kill @s
