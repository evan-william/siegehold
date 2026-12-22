kill @e[type=villager,tag=PVETotemMerchant,distance=..4]
summon villager ~ ~ ~ {Tags:["PVETotemMerchant"],CustomName:'{"text":"Totem Merchant","color":"gold","bold":true}',CustomNameVisible:1b,NoAI:1b,Invulnerable:1b,VillagerData:{profession:"minecraft:cleric",level:5,type:"minecraft:savanna"},Offers:{Recipes:[{rewardExp:0b,maxUses:9999999,buy:{id:"minecraft:emerald_block",Count:20b},sell:{id:"minecraft:totem_of_undying",Count:1b}}]}}
execute as @e[type=villager,tag=PVETotemMerchant,distance=..4] at @s facing entity @p eyes run tp @s ~ ~ ~ ~ ~
tellraw @a [{"text":"[Siege PVE] ","color":"gold","bold":true},{"text":"Totem Merchant placed. Totem costs 20 emerald blocks.","color":"yellow"}]
kill @s
