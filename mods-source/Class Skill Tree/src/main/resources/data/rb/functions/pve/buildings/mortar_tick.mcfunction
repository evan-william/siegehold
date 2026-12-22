team join Defender @s
execute at @e[tag=PVEMortarAnchor,distance=..8,limit=1,sort=nearest] run tp @s ~ ~1 ~
effect give @s minecraft:invisibility 10 0 true
effect give @s minecraft:resistance 2 1 true
execute if entity @s[tag=PVEMortarLv1] run attribute @s generic.max_health base set 150
execute if entity @s[tag=PVEMortarLv2] run attribute @s generic.max_health base set 220
execute if entity @s[tag=PVEMortarLv3] run attribute @s generic.max_health base set 300
execute if entity @s[tag=PVEMortarFresh,tag=PVEMortarLv1] run data merge entity @s {Health:150f}
execute if entity @s[tag=PVEMortarFresh,tag=PVEMortarLv2] run data merge entity @s {Health:220f}
execute if entity @s[tag=PVEMortarFresh,tag=PVEMortarLv3] run data merge entity @s {Health:300f}
tag @s remove PVEMortarFresh
execute at @s if entity @e[tag=PVEEnemy,distance=..56,limit=1,sort=nearest] facing entity @e[tag=PVEEnemy,distance=..56,limit=1,sort=nearest] eyes run tp @e[tag=PVEMortarVisual,distance=..7,limit=1,sort=nearest] ~ ~2.45 ~ ~ ~
scoreboard players add @s Cooldown 1
execute if score @s Cooldown matches 450.. if entity @s[tag=PVEMortarLv1] if entity @e[tag=PVEEnemy,distance=..48,limit=1,sort=nearest] run function rb:pve/buildings/mortar_fire
execute if score @s Cooldown matches 388.. if entity @s[tag=PVEMortarLv2] if entity @e[tag=PVEEnemy,distance=..52,limit=1,sort=nearest] run function rb:pve/buildings/mortar_fire
execute if score @s Cooldown matches 325.. if entity @s[tag=PVEMortarLv3] if entity @e[tag=PVEEnemy,distance=..56,limit=1,sort=nearest] run function rb:pve/buildings/mortar_fire
execute if entity @s[nbt={HurtTime:10s}] run particle block stone_bricks ~ ~1 ~ 0.8 0.8 0.8 0.09 45 normal
execute if entity @s[nbt={HurtTime:10s}] run playsound minecraft:block.stone.hit master @a[distance=..55] ~ ~ ~ 2 0.8
execute unless entity @e[tag=PVEMortarAnchor,distance=..8] run kill @s
