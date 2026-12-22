kill @e[type=villager,tag=PVEDynastyArmoryMerchant,distance=..10]
execute positioned ~ ~ ~ run function rb:pve/shop/dynasty_armory/armor_01
execute positioned ~2 ~ ~ run function rb:pve/shop/dynasty_armory/armor_02
execute positioned ~-2 ~ ~ run function rb:pve/shop/dynasty_armory/armor_03
execute positioned ~ ~ ~2 run function rb:pve/shop/dynasty_armory/armor_04
execute positioned ~ ~ ~-2 run function rb:pve/shop/dynasty_armory/armor_05
execute positioned ~2 ~ ~2 run function rb:pve/shop/dynasty_armory/armor_06
execute positioned ~-2 ~ ~-2 run function rb:pve/shop/dynasty_armory/armor_07
execute positioned ~2 ~ ~-2 run function rb:pve/shop/dynasty_armory/armor_08
execute positioned ~-2 ~ ~2 run function rb:pve/shop/dynasty_armory/armor_09
execute positioned ~4 ~ ~ run function rb:pve/shop/dynasty_armory/armor_10
execute positioned ~-4 ~ ~ run function rb:pve/shop/dynasty_armory/armor_11
execute positioned ~ ~ ~4 run function rb:pve/shop/dynasty_armory/weapons
execute positioned ~ ~ ~-4 run function rb:pve/shop/dynasty_armory/turtle_nichirin
execute as @e[type=villager,tag=PVEDynastyArmoryMerchant,distance=..12] at @s facing entity @p eyes run tp @s ~ ~ ~ ~ ~
tellraw @a [{"text":"[Siege PVE] ","color":"gold","bold":true},{"text":"Dynasty armory placed as lightweight split merchants.","color":"red"}]
kill @s
