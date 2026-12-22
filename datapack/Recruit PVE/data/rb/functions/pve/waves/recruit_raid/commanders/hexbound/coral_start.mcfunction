scoreboard players set #HexboundCoralCD PVE 1500
scoreboard players set #HexboundSkillLock PVE 160
scoreboard players set #HexboundNextSkill PVE 4
scoreboard players set #HexboundSequenceLock PVE 1
scoreboard players set #HexboundCoralWave PVE 2
tellraw @a [{"text":"[Hexbound Archon] ","color":"dark_purple","bold":true},{"text":"Rift below, reef above. Let the spears fall twice.","color":"light_purple"}]
# Recruit PVE voice cue
execute as @a at @s run playsound recruitvoice:commander.hexbound.coral_start_01 master @s ~ ~ ~ 10000 1
playsound minecraft:block.conduit.activate master @a ~ ~ ~ 10000 0.8 0.55
playsound minecraft:entity.elder_guardian.curse master @a ~ ~ ~ 10000 0.45 0.95
playsound minecraft:entity.wither.ambient master @a ~ ~ ~ 10000 0.65 0.5
execute at @s run particle minecraft:soul_fire_flame ~ ~1.4 ~ 2 0.8 2 0.07 120 force @a
effect give @a minecraft:darkness 2 0 true
function rb:pve/waves/recruit_raid/commanders/hexbound/coral_wave
