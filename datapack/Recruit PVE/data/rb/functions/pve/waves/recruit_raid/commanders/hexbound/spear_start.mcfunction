scoreboard players set #HexboundSpearCD PVE 1700
scoreboard players set #HexboundSkillLock PVE 120
scoreboard players set #HexboundNextSkill PVE 3
scoreboard players set #HexboundSequenceLock PVE 1
tellraw @a [{"text":"[Hexbound Archon] ","color":"dark_purple","bold":true},{"text":"Kneel, clouds. Light spears, pick every single defender.","color":"light_purple"}]
# Recruit PVE voice cue
execute as @a at @s run playsound recruitvoice:commander.hexbound.spear_start_01 master @s ~ ~ ~ 10000 1
playsound minecraft:item.trident.thunder master @a ~ ~ ~ 10000 0.95 0.8
playsound minecraft:block.beacon.power_select master @a ~ ~ ~ 10000 0.75 0.95
playsound minecraft:entity.ender_dragon.growl master @a ~ ~ ~ 10000 0.55 0.45
execute at @s run particle minecraft:electric_spark ~ ~1.7 ~ 2.1 0.9 2.1 0.18 170 force @a
execute as @a at @s run effect give @s minecraft:darkness 2 0 true
execute as @a at @s run effect give @s minecraft:glowing 3 0 true
execute as @a at @s run function rb:pve/waves/recruit_raid/commanders/hexbound/spear_fire_player
