scoreboard players set #HexboundScatterCD PVE 1700
scoreboard players set #HexboundSkillLock PVE 120
scoreboard players set #HexboundNextSkill PVE 2
scoreboard players set #HexboundSequenceLock PVE 1
tellraw @a [{"text":"[Hexbound Archon] ","color":"dark_purple","bold":true},{"text":"Violet marks on every crown. Let the void answer each heartbeat.","color":"light_purple"}]
# Recruit PVE voice cue
execute as @a at @s run playsound recruitvoice:commander.hexbound.scatter_start_01 master @s ~ ~ ~ 10000 1
playsound minecraft:block.respawn_anchor.charge master @a ~ ~ ~ 10000 0.75 0.55
playsound minecraft:entity.evoker.prepare_attack master @a ~ ~ ~ 10000 0.8 0.7
playsound minecraft:entity.wither.spawn master @a ~ ~ ~ 10000 0.45 0.35
execute at @s run particle minecraft:dragon_breath ~ ~1.5 ~ 2.3 1 2.3 0.08 140 force @a
execute as @a at @s run effect give @s minecraft:darkness 2 0 true
execute as @a at @s run effect give @s minecraft:glowing 3 0 true
execute as @a at @s run particle minecraft:reverse_portal ~ ~1 ~ 0.55 0.75 0.55 0.08 70 force @a
execute as @a at @s run function rb:pve/waves/recruit_raid/commanders/hexbound/scatter_fire_player
