execute at @s align xz positioned ~0.5 ~ ~0.5 run summon villager ~ ~ ~ {Tags:["PVEShopNPC","PVECataclysmAccessoryMerchant"],CustomName:'{"text":"Cataclysm Relic Broker","color":"dark_purple","bold":true}',CustomNameVisible:1b,NoAI:1b,Invulnerable:1b,VillagerData:{profession:"minecraft:cleric",level:5,type:"minecraft:swamp"},Offers:{Recipes:[]}}
execute at @s run data modify entity @e[tag=PVEShopNPC,distance=..2,limit=1,sort=nearest] Offers.Recipes append value {rewardExp:0b,maxUses:9999999,buy:{id:"minecraft:emerald_block",Count:8b},sell:{id:"cataclysm_spellbooks:leviathans_blessing",Count:1b}}
execute at @s run data modify entity @e[tag=PVEShopNPC,distance=..2,limit=1,sort=nearest] Offers.Recipes append value {rewardExp:0b,maxUses:9999999,buy:{id:"minecraft:emerald_block",Count:12b},sell:{id:"cataclysm_spellbooks:burst_sheath",Count:1b}}
execute at @s run data modify entity @e[tag=PVEShopNPC,distance=..2,limit=1,sort=nearest] Offers.Recipes append value {rewardExp:0b,maxUses:9999999,buy:{id:"minecraft:emerald_block",Count:16b},sell:{id:"cataclysm_spellbooks:mechanical_brace",Count:1b}}
execute at @s align xz positioned ~0.5 ~ ~0.5 rotated as @s run tp @e[tag=PVEShopNPC,distance=..2,limit=1] ~ ~ ~ ~ 0
tag @e[tag=PVEShopNPC,distance=..2,limit=1] remove PVEShopNPC
tellraw @a[distance=..32] {"text":"[Shop] Cataclysm Relic Broker placed.","color":"dark_purple"}
kill @s
