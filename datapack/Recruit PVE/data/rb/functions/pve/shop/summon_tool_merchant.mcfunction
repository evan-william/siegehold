kill @e[type=villager,tag=PVEToolMerchant,distance=..4]
summon villager ~ ~ ~ {Tags:["PVEToolMerchant"],CustomName:'{"text":"Siege Tool Merchant","color":"yellow","bold":true}',CustomNameVisible:1b,NoAI:1b,Invulnerable:1b,VillagerData:{profession:"minecraft:toolsmith",level:5,type:"minecraft:plains"},Offers:{Recipes:[{rewardExp:0b,maxUses:9999999,buy:{id:"minecraft:emerald",Count:36b},sell:{id:"minecraft:armor_stand",Count:1b,tag:{display:{Name:'{"text":"Repair Gate","color":"aqua","italic":false}'},EntityTag:{Tags:["PVERepairGate"],Invisible:1b,Marker:1b,NoGravity:1b}}}}]}}
tellraw @a [{"text":"[Siege PVE] ","color":"gold","bold":true},{"text":"Siege Tool Merchant placed.","color":"yellow"}]
kill @s

kill @s

