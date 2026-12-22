kill @e[type=villager,tag=PVEMilkMerchant,distance=..4]
summon villager ~ ~ ~ {Tags:["PVEMilkMerchant"],CustomName:'{"text":"Milk Merchant","color":"white","bold":true}',CustomNameVisible:1b,NoAI:1b,Invulnerable:1b,VillagerData:{profession:"minecraft:farmer",level:5,type:"minecraft:snow"},Offers:{Recipes:[{rewardExp:0b,maxUses:9999999,buy:{id:"minecraft:emerald",Count:15b},sell:{id:"minecraft:milk_bucket",Count:1b}}]}}
execute as @e[type=villager,tag=PVEMilkMerchant,distance=..4] at @s facing entity @p eyes run tp @s ~ ~ ~ ~ ~
tellraw @a [{"text":"[Siege PVE] ","color":"gold","bold":true},{"text":"Milk Merchant placed. Milk bucket costs 15 emeralds.","color":"white"}]
kill @s
