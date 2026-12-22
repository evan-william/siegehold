scoreboard players set #WarbrandBarrageStep PVE 0
scoreboard players set #WarbrandUltStep PVE 0
scoreboard players set #WarbrandUltActive PVE 0
scoreboard players set #WarbrandBackupActive PVE 0
scoreboard players set #DynastyLightningStep PVE 0
scoreboard players set #DynastyPullStep PVE 0
scoreboard players set #DynastyAscendStep PVE 0
scoreboard players set #DynastyChargeStep PVE 0
scoreboard players set #DynastyUltActive PVE 0
scoreboard players set #PirateBackupActive PVE 0
scoreboard players set #PirateCannonStep PVE 0
scoreboard players set #HexboundMindActive PVE 0
scoreboard players set #HexboundMindStep PVE 0
scoreboard players set #HexboundCoralWave PVE 0
scoreboard players set #HexboundPhantomStep PVE 0
scoreboard players set #HexboundSkillLock PVE 0
scoreboard players set #HexboundNextSkill PVE 1
scoreboard players set #HexboundSequenceLock PVE 0
scoreboard players set #DragonBarrageStep PVE 0
scoreboard players set #DragonUltUsed PVE 0
tag @a remove PVEDynastyUltTarget
tag @a remove PVEHexboundMindTarget
tag @e remove PVEHexboundMindFocus
data merge entity @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,limit=1] {NoAI:0b}
effect clear @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander] minecraft:slow_falling
kill @e[type=irons_spellbooks:earthquake_aoe,tag=PVEWarbrandQuake]
kill @e[type=armor_stand,tag=PVEWarbrandQuakeZone]
kill @e[type=arrow,tag=PVEDynastyUltSlash]
kill @e[type=arrow,tag=PVEWarbrandArrow]
kill @e[type=arrow,tag=PVEWarbrandQuakeArrow]
kill @e[type=arrow,tag=PVEPirateCannonShell]
kill @e[type=spartanweaponry:dynamite,tag=PVEPirateDynamite]
kill @e[tag=PVEPirateUndead]
kill @e[tag=PVEHexboundScatterShot]
kill @e[tag=PVEHexboundLightningSpear]
kill @e[tag=PVEHexboundCoralSpear]
kill @e[tag=PVEHexboundPhantomArrow]
kill @e[tag=PVEDragonArrow]
function rb:pve/waves/recruit_raid/siege/cleanup
