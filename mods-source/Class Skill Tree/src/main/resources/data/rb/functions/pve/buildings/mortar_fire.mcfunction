scoreboard players set @s Cooldown 0
playsound minecraft:entity.generic.explode master @a[distance=..80] ~ ~ ~ 2.8 0.45
playsound minecraft:entity.firework_rocket.launch master @a[distance=..80] ~ ~ ~ 2.2 0.5
playsound minecraft:block.anvil.land master @a[distance=..80] ~ ~ ~ 2.0 0.35
particle minecraft:large_smoke ~ ~2.4 ~ 0.4 0.3 0.4 0.04 30 normal
particle minecraft:flame ~ ~2.4 ~ 0.25 0.2 0.25 0.03 18 normal
execute if entity @s[tag=PVEMortarLv1] at @e[tag=PVEEnemy,distance=..56,limit=1,sort=nearest] run summon armor_stand ~ ~0.1 ~ {Tags:["PVEMortarShell","PVEMortarShellLv1"],Invisible:1b,Marker:1b,NoGravity:1b}
execute if entity @s[tag=PVEMortarLv2] at @e[tag=PVEEnemy,distance=..56,limit=1,sort=nearest] run summon armor_stand ~ ~0.1 ~ {Tags:["PVEMortarShell","PVEMortarShellLv2"],Invisible:1b,Marker:1b,NoGravity:1b}
execute if entity @s[tag=PVEMortarLv2] at @e[tag=PVEEnemy,distance=..56,limit=1,sort=nearest] run summon armor_stand ~2 ~0.1 ~ {Tags:["PVEMortarShell","PVEMortarShellLv2"],Invisible:1b,Marker:1b,NoGravity:1b}
execute if entity @s[tag=PVEMortarLv3] at @e[tag=PVEEnemy,distance=..56,limit=1,sort=nearest] run summon armor_stand ~ ~0.1 ~ {Tags:["PVEMortarShell","PVEMortarShellLv3"],Invisible:1b,Marker:1b,NoGravity:1b}
execute if entity @s[tag=PVEMortarLv3] at @e[tag=PVEEnemy,distance=..56,limit=1,sort=nearest] run summon armor_stand ~2 ~0.1 ~ {Tags:["PVEMortarShell","PVEMortarShellLv3"],Invisible:1b,Marker:1b,NoGravity:1b}
execute if entity @s[tag=PVEMortarLv3] at @e[tag=PVEEnemy,distance=..56,limit=1,sort=nearest] run summon armor_stand ~-2 ~0.1 ~ {Tags:["PVEMortarShell","PVEMortarShellLv3"],Invisible:1b,Marker:1b,NoGravity:1b}
execute at @e[tag=PVEEnemy,distance=..56,limit=1,sort=nearest] run particle minecraft:crit ~ ~1.0 ~ 1.6 0.2 1.6 0.02 28 normal
execute at @e[tag=PVEEnemy,distance=..56,limit=1,sort=nearest] run playsound minecraft:block.note_block.basedrum master @a[distance=..80] ~ ~ ~ 2.0 0.45
