effect give @e[tag=PVEPirateCaptain,tag=!SECAllianceCommander] minecraft:strength 4 1 true
effect give @e[tag=PVEPirateCaptain,tag=!SECAllianceCommander] minecraft:slowness 4 0 true
execute if score #PirateCannonCD PVE matches 1.. run scoreboard players remove #PirateCannonCD PVE 1
execute if score #PirateUltCD PVE matches 1.. run scoreboard players remove #PirateUltCD PVE 1
kill @e[type=arrow,tag=PVEPirateCannonShell,nbt={inGround:1b}]
execute as @e[tag=PVEPirateCaptain,tag=!SECAllianceCommander,limit=1] at @s if score #PirateUltCD PVE matches ..0 if entity @a[team=Defender] run function rb:pve/waves/recruit_raid/commanders/pirate/ultimate_start
execute as @e[tag=PVEPirateCaptain,tag=!SECAllianceCommander,limit=1] at @s if score #PirateCannonCD PVE matches ..0 if entity @a[team=Defender] run function rb:pve/waves/recruit_raid/commanders/pirate/cannon_start
