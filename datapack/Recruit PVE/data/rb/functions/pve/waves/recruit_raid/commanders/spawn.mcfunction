scoreboard players set #WarbrandBackupCD PVE 0
scoreboard players set #WarbrandBackupActive PVE 0
scoreboard players set #WarbrandBarrageCD PVE 0
scoreboard players set #WarbrandUltCD PVE 0
scoreboard players set #WarbrandUltActive PVE 0
scoreboard players set #WarbrandBarrageStep PVE 0
scoreboard players set #DynastyLightningCD PVE 0
scoreboard players set #DynastyDashCD PVE 0
scoreboard players set #DynastyUltUsed PVE 0
scoreboard players set #DynastyUltActive PVE 0
scoreboard players set #PirateBackupCD PVE 0
scoreboard players set #PirateBackupActive PVE 0
scoreboard players set #PirateCannonCD PVE 0
scoreboard players set #PirateUltCD PVE 0
scoreboard players set #PirateCannonStep PVE 0
scoreboard players set #HexboundScatterCD PVE 0
scoreboard players set #HexboundSpearCD PVE 0
scoreboard players set #HexboundCoralCD PVE 0
scoreboard players set #HexboundPhantomCD PVE 0
scoreboard players set #HexboundMindCD PVE 0
scoreboard players set #HexboundMindActive PVE 0
scoreboard players set #HexboundMindStep PVE 0
scoreboard players set #HexboundCoralWave PVE 0
scoreboard players set #HexboundPhantomStep PVE 0
scoreboard players set #HexboundSkillLock PVE 0
scoreboard players set #HexboundNextSkill PVE 1
scoreboard players set #HexboundSequenceLock PVE 0
scoreboard players set #DragonBarrageCD PVE 200
scoreboard players set #DragonBarrageStep PVE 0
scoreboard players set #DragonDashCD PVE 100
scoreboard players set #DragonBuffCD PVE 300
scoreboard players set #DragonUltUsed PVE 0
scoreboard players set #DragonUltDelay PVE 1200
scoreboard players set #DragonCommanderElement RNG 1
tag @a remove PVEDynastyUltTarget
tag @a remove PVEHexboundMindTarget
tag @e remove PVEHexboundMindFocus
execute if score #RecruitRaidFaction PVE matches 1 run function rb:pve/waves/recruit_raid/commanders/warbrand/spawn
execute if score #RecruitRaidFaction PVE matches 2 run function rb:pve/waves/recruit_raid/commanders/dynasty/spawn
execute if score #RecruitRaidFaction PVE matches 4 run function rb:pve/waves/recruit_raid/commanders/pirate/spawn
execute if score #RecruitRaidFaction PVE matches 5 run function rb:pve/waves/recruit_raid/commanders/hexbound/spawn
execute if score #RecruitRaidFaction PVE matches 6 run function rb:pve/waves/recruit_raid/commanders/dragon/spawn
