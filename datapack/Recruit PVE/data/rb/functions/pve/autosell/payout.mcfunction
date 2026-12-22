data remove block ~ ~ ~ Items
summon item ~0.5 ~1.1 ~0.5 {Tags:["PVEAutoSellPayout"],Item:{id:"minecraft:emerald",Count:1b},PickupDelay:0s}
execute store result entity @e[type=item,tag=PVEAutoSellPayout,sort=nearest,limit=1,distance=..3] Item.Count byte 1 run scoreboard players get #AutoSellPay PVE
execute as @p[distance=..7,sort=nearest,limit=1] at @s run tp @e[type=item,tag=PVEAutoSellPayout,sort=nearest,limit=1,distance=..12] ~ ~1 ~
execute as @p[distance=..7,sort=nearest,limit=1] run tellraw @s [{"text":"[Auto Sell] ","color":"green","bold":true},{"text":"Sold chest loot for ","color":"gray"},{"score":{"name":"#AutoSellPay","objective":"PVE"},"color":"green"},{"text":" emerald.","color":"gray"}]
playsound minecraft:entity.experience_orb.pickup master @p[distance=..7,sort=nearest,limit=1] ~ ~ ~ 1 1.35
particle minecraft:happy_villager ~0.5 ~1.1 ~0.5 0.35 0.35 0.35 0.02 16 force @a[distance=..24]
tag @e[type=item,tag=PVEAutoSellPayout,distance=..12] remove PVEAutoSellPayout