effect give @e[tag=PVEHexboundArchon,tag=!SECAllianceCommander] minecraft:strength 4 0 true
effect give @e[tag=PVEHexboundArchon,tag=!SECAllianceCommander] minecraft:fire_resistance 4 0 true
execute unless score #HexboundNextSkill PVE matches 1..5 run scoreboard players set #HexboundNextSkill PVE 1
execute unless score #HexboundSkillLock PVE matches 0.. run scoreboard players set #HexboundSkillLock PVE 0
execute as @e[tag=PVEHexboundScatterShot] at @s run function rb:pve/waves/recruit_raid/commanders/hexbound/scatter_tick
execute as @e[tag=PVEHexboundLightningSpear] at @s run function rb:pve/waves/recruit_raid/commanders/hexbound/spear_tick
execute as @e[tag=PVEHexboundCoralSpear] at @s run function rb:pve/waves/recruit_raid/commanders/hexbound/coral_tick
execute as @e[tag=PVEHexboundPhantomArrow] at @s run function rb:pve/waves/recruit_raid/commanders/hexbound/phantom_arrow_tick
execute if score #HexboundScatterCD PVE matches 1.. run scoreboard players remove #HexboundScatterCD PVE 1
execute if score #HexboundSpearCD PVE matches 1.. run scoreboard players remove #HexboundSpearCD PVE 1
execute if score #HexboundCoralCD PVE matches 1.. run scoreboard players remove #HexboundCoralCD PVE 1
execute if score #HexboundPhantomCD PVE matches 1.. run scoreboard players remove #HexboundPhantomCD PVE 1
execute if score #HexboundMindCD PVE matches 1.. run scoreboard players remove #HexboundMindCD PVE 1
execute if score #HexboundSkillLock PVE matches 1.. run scoreboard players remove #HexboundSkillLock PVE 1
