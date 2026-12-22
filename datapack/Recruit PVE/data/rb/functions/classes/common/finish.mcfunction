tag @s add PVEStartClassGiven
execute unless entity @s[tag=PVEAutoRandomClass] run tag @s add PVEManualClassGiven
execute as @s at @s run playsound minecraft:item.armor.equip_netherite master @s ~ ~ ~ 0.7 1.1
execute as @s at @s run playsound war_horns:horn_sounds master @s ~ ~ ~ 1.3 1.0
