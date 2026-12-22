execute at @s align xz positioned ~0.5 ~ ~0.5 run summon villager ~ ~ ~ {Tags:["PVEShopNPC"],CustomName:'{"text":"Royal Head Chef","color":"yellow","bold":true}',CustomNameVisible:1b,NoAI:1b,Invulnerable:1b,VillagerData:{profession:"minecraft:farmer",level:5,type:"minecraft:savanna"},Offers:{Recipes:[{maxUses:9999999,buy:{id:"minecraft:emerald",Count:2b},sell:{id:"minecraft:bread",Count:16b}},{maxUses:9999999,buy:{id:"minecraft:emerald",Count:2b},sell:{id:"minecraft:baked_potato",Count:16b}},{maxUses:9999999,buy:{id:"minecraft:emerald",Count:3b},sell:{id:"minecraft:cooked_beef",Count:8b}},{maxUses:9999999,buy:{id:"minecraft:emerald",Count:3b},sell:{id:"minecraft:pumpkin_pie",Count:8b}},{maxUses:9999999,buy:{id:"minecraft:emerald",Count:4b},sell:{id:"minecraft:cake",Count:1b}},{maxUses:9999999,buy:{id:"minecraft:emerald",Count:5b},sell:{id:"minecraft:golden_carrot",Count:4b}},{maxUses:9999999,buy:{id:"minecraft:emerald",Count:5b},sell:{id:"minecraft:honey_bottle",Count:4b}},{maxUses:9999999,buy:{id:"minecraft:emerald",Count:19b},sell:{id:"minecraft:golden_apple",Count:2b}},{maxUses:9999999,buy:{id:"minecraft:emerald",Count:64b},sell:{id:"minecraft:enchanted_golden_apple",Count:1b}}]}}
execute at @s align xz positioned ~0.5 ~ ~0.5 rotated as @s run tp @e[tag=PVEShopNPC,distance=..2,limit=1] ~ ~ ~ ~ 0
tag @e[tag=PVEShopNPC] remove PVEShopNPC
kill @s

kill @s

