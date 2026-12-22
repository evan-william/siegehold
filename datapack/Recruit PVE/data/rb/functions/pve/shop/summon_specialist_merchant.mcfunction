kill @e[type=villager,tag=PVESpecialistMerchant,distance=..4]
summon villager ~ ~ ~ {Tags:["PVESpecialistMerchant"],CustomName:'{"text":"Defender Specialist Merchant","color":"gold","bold":true}',CustomNameVisible:1b,NoAI:1b,Invulnerable:1b,VillagerData:{profession:"minecraft:weaponsmith",level:5,type:"minecraft:taiga"},Offers:{Recipes:[{rewardExp:0b,maxUses:9999999,buy:{id:"minecraft:emerald_block",Count:12b},sell:{id:"minecraft:armor_stand",Count:1b,tag:{display:{Name:'{"text":"Defender Champion","color":"gold","bold":true,"italic":false}',Lore:['{"text":"Hero defender unit for desperate waves.","color":"gray"}']},EntityTag:{Tags:["PVEDefenderChampion_Item"],Invisible:1b,Marker:1b,NoGravity:1b}}}}]}}
tellraw @a [{"text":"[Siege PVE] ","color":"gold","bold":true},{"text":"Defender Specialist Merchant placed.","color":"gold"}]
kill @s

kill @s
