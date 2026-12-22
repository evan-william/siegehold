# Live hulls and swept projectiles are updated by Siege Event Card.
kill @e[tag=PVEPirateCannon,tag=!PVERaidArtilleryHull,type=minecraft:armor_stand]
kill @e[tag=PVEDynastyHwacha,tag=!PVERaidArtilleryHull]
kill @e[tag=PVEPirateCannonVisual,tag=!PVERaidArtilleryPiece]
kill @e[tag=PVEDynastyHwachaVisual,tag=!PVERaidArtilleryPiece]
kill @e[type=arrow,tag=PVEDynastyHwachaShot]
kill @e[type=arrow,tag=PVEPirateDeckCannonShell]
scoreboard players set #RaidArtilleryMigrated PVE 1
