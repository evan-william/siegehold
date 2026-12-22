scoreboard players set #HexboundPhantomCD PVE 1700
scoreboard players set #HexboundSkillLock PVE 160
scoreboard players set #HexboundNextSkill PVE 5
scoreboard players set #HexboundSequenceLock PVE 1
scoreboard players set #HexboundPhantomStep PVE 6
tellraw @a [{"text":"[Hexbound Archon] ","color":"dark_purple","bold":true},{"text":"The bow has no string. The shadow has no mercy.","color":"light_purple"}]
# Recruit PVE voice cue
execute as @a at @s run playsound recruitvoice:commander.hexbound.phantom_start_01 master @s ~ ~ ~ 10000 1
playsound minecraft:entity.phantom.swoop master @a ~ ~ ~ 10000 0.9 0.6
playsound minecraft:block.sculk_shrieker.shriek master @a ~ ~ ~ 10000 0.55 0.95
playsound minecraft:entity.elder_guardian.curse master @a ~ ~ ~ 10000 0.55 0.8
playsound minecraft:entity.wither.shoot master @a ~ ~ ~ 10000 0.7 0.55
effect give @a minecraft:darkness 2 0 true
function rb:pve/waves/recruit_raid/commanders/hexbound/phantom_volley
