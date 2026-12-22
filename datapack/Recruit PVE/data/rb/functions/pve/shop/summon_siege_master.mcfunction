# Update Merchant Siege
execute at @s align xz positioned ~0.5 ~ ~0.5 run summon villager ~ ~ ~ {Tags:["PVEShopNPC"],CustomName:'{"text":"Master Siege Engineer","color":"dark_gray","bold":true}',CustomNameVisible:1b,NoAI:1b,Invulnerable:1b,VillagerData:{profession:"minecraft:mason",level:5,type:"minecraft:taiga"},Offers:{Recipes:[{maxUses:9999999,buy:{id:"minecraft:emerald",Count:50b},sell:{id:"siegeweapons:ballista_item",Count:1b}},{maxUses:9999999,buy:{id:"minecraft:emerald",Count:64b},sell:{id:"siegeweapons:catapult_item",Count:1b}},{maxUses:9999999,buy:{id:"minecraft:emerald",Count:19b},sell:{id:"siegeweapons:ballista_projectile_item",Count:1b}},{maxUses:9999999,buy:{id:"minecraft:emerald",Count:15b},sell:{id:"siegeweapons:cobble_cluster_item",Count:1b}},{maxUses:9999999,buy:{id:"minecraft:emerald",Count:24b},sell:{id:"minecraft:armor_stand",Count:1b,tag:{display:{Name:'{"text":"Spiked Barricade","color":"red","bold":true}'},EntityTag:{Tags:["Barricade_Spiked"],Invisible:1b,Marker:1b,NoGravity:1b}}}},{maxUses:9999999,buy:{id:"minecraft:emerald",Count:24b},sell:{id:"minecraft:armor_stand",Count:1b,tag:{display:{Name:'{"text":"Wooden Barricade 1x4","color":"gold","bold":true}'},EntityTag:{Tags:["Barricade_Wooden"],Invisible:1b,Marker:1b,NoGravity:1b}}}},{maxUses:9999999,buy:{id:"minecraft:emerald",Count:18b},sell:{id:"born_in_chaos_v1:hound_trap",Count:1b,tag:{display:{Name:'{"text":"Hound Trap","color":"dark_red","bold":true}',Lore:['{"text":"Born in Chaos trap. Place it where enemies will path.","color":"gray"}']}}}}]}}
execute at @s align xz positioned ~0.5 ~ ~0.5 rotated as @s run tp @e[tag=PVEShopNPC,distance=..2,limit=1] ~ ~ ~ ~ 0
tag @e[tag=PVEShopNPC] remove PVEShopNPC

kill @s

kill @s


