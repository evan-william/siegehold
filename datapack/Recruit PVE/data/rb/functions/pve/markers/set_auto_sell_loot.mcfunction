kill @e[type=armor_stand,tag=PVEAutoSellChest,distance=..2]
kill @e[type=armor_stand,tag=PVEAutoSellLabel,distance=..2]
setblock ~ ~ ~ minecraft:chest[facing=north] replace
summon armor_stand ~ ~ ~ {Tags:["PVEAutoSellChest"],Invisible:1b,Marker:1b,NoGravity:1b,CustomName:'{"text":"Auto Sell Loot"}',CustomNameVisible:0b}
summon armor_stand ~0.5 ~1.35 ~0.5 {Tags:["PVEAutoSellLabel"],Invisible:1b,Marker:1b,NoGravity:1b,CustomName:'{"text":"Auto Sell Loot - 16 items = 1 emerald","color":"green","bold":true}',CustomNameVisible:1b}
particle minecraft:happy_villager ~0.5 ~1 ~0.5 0.4 0.4 0.4 0.02 20 normal
tellraw @a[distance=..24] [{"text":"[Setup] ","color":"gold","bold":true},{"text":"Auto Sell Loot chest placed. Put loot inside; every 16 items becomes 1 emerald for the nearest player.","color":"green"}]
playsound minecraft:block.chest.place master @a[distance=..24] ~ ~ ~ 1 1
kill @s