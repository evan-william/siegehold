execute at @s run particle minecraft:portal ~ ~1 ~ 0.55 0.8 0.55 0.08 56 force @a[distance=..48]
execute at @s run particle minecraft:reverse_portal ~ ~1 ~ 0.45 0.65 0.45 0.04 32 force @a[distance=..48]
execute at @s run playsound minecraft:block.portal.travel hostile @a[distance=..48] ~ ~ ~ 0.45 1.65
execute at @e[type=armor_stand,tag=PVEPortalLEnd,limit=1,sort=nearest] run particle minecraft:portal ~ ~1 ~ 0.65 0.9 0.65 0.09 72 force @a[distance=..48]
execute at @e[type=armor_stand,tag=PVEPortalLEnd,limit=1,sort=nearest] run particle minecraft:dragon_breath ~ ~1 ~ 0.35 0.55 0.35 0.01 20 force @a[distance=..48]
execute at @e[type=armor_stand,tag=PVEPortalLEnd,limit=1,sort=nearest] run playsound minecraft:entity.enderman.teleport hostile @a[distance=..48] ~ ~ ~ 0.85 0.85
tp @s @e[type=armor_stand,tag=PVEPortalLEnd,limit=1,sort=nearest]
tag @s add PVEPortalCooldown
scoreboard players set @s PVE_PortalCD 60
