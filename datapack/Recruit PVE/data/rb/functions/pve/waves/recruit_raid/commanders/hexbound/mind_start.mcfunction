scoreboard players set #HexboundMindCD PVE 3000
scoreboard players set #HexboundSkillLock PVE 260
scoreboard players set #HexboundNextSkill PVE 1
scoreboard players set #HexboundSequenceLock PVE 1
scoreboard players set #HexboundMindActive PVE 1
scoreboard players set #HexboundMindStep PVE 30
tag @a remove PVEHexboundMindTarget
tag @e remove PVEHexboundMindFocus
tag @a[sort=random,limit=1] add PVEHexboundMindTarget
execute at @a[tag=PVEHexboundMindTarget,limit=1] run tag @e[team=Defender,tag=!PVEHexboundMindTarget,distance=..48,sort=nearest,limit=1] add PVEHexboundMindFocus
execute at @a[tag=PVEHexboundMindTarget,limit=1] run tag @e[tag=PVEHexboundMindFocus] remove PVEHexboundMindFocus
execute at @a[tag=PVEHexboundMindTarget,limit=1] run tag @a[tag=!PVEHexboundMindTarget,distance=..56,sort=nearest,limit=1] add PVEHexboundMindFocus
execute at @a[tag=PVEHexboundMindTarget,limit=1] unless entity @e[tag=PVEHexboundMindFocus,distance=..56,limit=1] run tag @e[team=Defender,tag=!PVEHexboundMindTarget,distance=..56,sort=nearest,limit=1] add PVEHexboundMindFocus
tellraw @a [{"text":"[Ultimate] ","color":"dark_red","bold":true},{"text":"[Hexbound Archon] ","color":"dark_purple","bold":true},{"text":"Your king's hand is mine. Turn it. Swing it. Remember none of this.","color":"light_purple"}]
# Recruit PVE voice cue
execute as @a at @s run playsound recruitvoice:commander.hexbound.mind_start_01 master @s ~ ~ ~ 10000 1
playsound minecraft:entity.warden.sonic_charge master @a ~ ~ ~ 10000 0.75 0.55
playsound minecraft:block.end_portal_frame.fill master @a ~ ~ ~ 10000 0.8 0.7
execute at @a[tag=PVEHexboundMindTarget,limit=1] run playsound minecraft:entity.elder_guardian.curse master @a ~ ~ ~ 8 0.7 0.8
title @a[tag=PVEHexboundMindTarget] times 0 25 5
title @a[tag=PVEHexboundMindTarget] title {"text":"YOU ARE OUR ALLY","color":"dark_purple","bold":true}
title @a[tag=PVEHexboundMindTarget] subtitle {"text":"Kill them. Betray them. This mercy wears your hands.","color":"light_purple"}
execute at @a[tag=PVEHexboundMindTarget,limit=1] run particle minecraft:sculk_soul ~ ~1 ~ 1.1 1 1.1 0.08 120 force @a
execute at @e[tag=PVEHexboundMindFocus,limit=1] run particle minecraft:reverse_portal ~ ~1 ~ 0.9 0.9 0.9 0.08 90 force @a
effect give @a[tag=PVEHexboundMindTarget] minecraft:darkness 3 0 true
effect give @a[tag=PVEHexboundMindTarget] minecraft:slowness 15 1 true
effect give @a[tag=PVEHexboundMindTarget] minecraft:glowing 15 0 true
schedule function rb:pve/waves/recruit_raid/commanders/hexbound/mind_tick 10t replace
