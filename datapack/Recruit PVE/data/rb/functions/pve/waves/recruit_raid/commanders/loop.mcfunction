execute if entity @e[tag=PVEWarbrandCommander,tag=!SECAllianceCommander] run function rb:pve/waves/recruit_raid/commanders/warbrand/loop
execute if entity @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander] run function rb:pve/waves/recruit_raid/commanders/dynasty/loop
execute if entity @e[tag=PVEPirateCaptain,tag=!SECAllianceCommander] run function rb:pve/waves/recruit_raid/commanders/pirate/loop
execute if entity @e[tag=PVEHexboundArchon,tag=!SECAllianceCommander] run function rb:pve/waves/recruit_raid/commanders/hexbound/loop
execute if entity @e[tag=PVEDragonMarshal,tag=!SECAllianceCommander] run function rb:pve/waves/recruit_raid/commanders/dragon/loop
execute unless score #RaidArtilleryMigrated PVE matches 1 run function rb:pve/waves/recruit_raid/siege/loop
execute unless entity @e[tag=PVEWarbrandCommander,tag=!SECAllianceCommander] run scoreboard players set #WarbrandUltActive PVE 0
execute unless entity @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander] run scoreboard players set #DynastyUltActive PVE 0
execute unless entity @e[tag=PVEPirateCaptain,tag=!SECAllianceCommander] run scoreboard players set #PirateCannonStep PVE 0
execute unless entity @e[tag=PVEHexboundArchon,tag=!SECAllianceCommander] run scoreboard players set #HexboundMindActive PVE 0
execute unless entity @e[tag=PVEDragonMarshal,tag=!SECAllianceCommander] run scoreboard players set #DragonBarrageStep PVE 0
execute unless entity @e[tag=PVEHexboundArchon,tag=!SECAllianceCommander] run scoreboard players set #HexboundCoralWave PVE 0
execute unless entity @e[tag=PVEHexboundArchon,tag=!SECAllianceCommander] run scoreboard players set #HexboundPhantomStep PVE 0
execute unless entity @e[tag=PVEHexboundArchon,tag=!SECAllianceCommander] run scoreboard players set #HexboundSkillLock PVE 0
execute unless entity @e[tag=PVEHexboundArchon,tag=!SECAllianceCommander] run scoreboard players set #HexboundNextSkill PVE 1
execute unless entity @e[tag=PVEHexboundArchon,tag=!SECAllianceCommander] run scoreboard players set #HexboundSequenceLock PVE 0
execute unless entity @e[tag=PVEHexboundArchon,tag=!SECAllianceCommander] run tag @a remove PVEHexboundMindTarget
execute unless entity @e[tag=PVEHexboundArchon,tag=!SECAllianceCommander] run tag @e remove PVEHexboundMindFocus
execute unless entity @e[tag=PVEHexboundArchon,tag=!SECAllianceCommander] run kill @e[tag=PVEHexboundScatterShot]
execute unless entity @e[tag=PVEHexboundArchon,tag=!SECAllianceCommander] run kill @e[tag=PVEHexboundLightningSpear]
execute unless entity @e[tag=PVEHexboundArchon,tag=!SECAllianceCommander] run kill @e[tag=PVEHexboundCoralSpear]
execute unless entity @e[tag=PVEHexboundArchon,tag=!SECAllianceCommander] run kill @e[tag=PVEHexboundPhantomArrow]
execute unless entity @e[tag=PVEDragonMarshal,tag=!SECAllianceCommander] run kill @e[tag=PVEDragonArrow]
