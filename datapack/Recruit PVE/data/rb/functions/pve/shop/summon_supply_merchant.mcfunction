kill @e[type=villager,tag=PVESupplyMerchant,distance=..4]
summon villager ~ ~ ~ {Tags:["PVESupplyMerchant"],CustomName:'{"text":"Supply Merchant","color":"green","bold":true}',CustomNameVisible:1b,NoAI:1b,Invulnerable:1b,VillagerData:{profession:"minecraft:farmer",level:5,type:"minecraft:plains"},Offers:{Recipes:[{rewardExp:0b,maxUses:9999999,buy:{id:"minecraft:emerald",Count:3b},sell:{id:"minecraft:bread",Count:16b}},{rewardExp:0b,maxUses:9999999,buy:{id:"minecraft:emerald",Count:5b},sell:{id:"minecraft:cooked_beef",Count:12b}},{rewardExp:0b,maxUses:9999999,buy:{id:"minecraft:emerald",Count:6b},sell:{id:"minecraft:golden_carrot",Count:8b}},{rewardExp:0b,maxUses:9999999,buy:{id:"minecraft:emerald",Count:4b},sell:{id:"minecraft:arrow",Count:32b}},{rewardExp:0b,maxUses:9999999,buy:{id:"minecraft:emerald",Count:10b},sell:{id:"minecraft:spectral_arrow",Count:16b}}]}}
tellraw @a [{"text":"[Siege PVE] ","color":"gold","bold":true},{"text":"Supply Merchant placed.","color":"green"}]
kill @s

kill @s

