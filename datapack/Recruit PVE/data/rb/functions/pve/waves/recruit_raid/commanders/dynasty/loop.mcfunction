effect give @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander] minecraft:strength 4 1 true
effect give @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander] minecraft:slowness 4 0 true
execute if score #DynastyLightningCD PVE matches 1.. run scoreboard players remove #DynastyLightningCD PVE 1
execute if score #DynastyDashCD PVE matches 1.. run scoreboard players remove #DynastyDashCD PVE 1
execute as @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,limit=1] at @s if score #DynastyUltUsed PVE matches 0 if score #DynastyUltActive PVE matches 0 if entity @a[team=Defender,distance=..20] run function rb:pve/waves/recruit_raid/commanders/dynasty/ultimate_start
execute as @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,limit=1] at @s if score #DynastyDashCD PVE matches ..0 if score #DynastyUltActive PVE matches 0 if entity @e[team=Defender,distance=..18] run function rb:pve/waves/recruit_raid/commanders/dynasty/dash
execute as @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,limit=1] at @s if score #DynastyLightningCD PVE matches ..0 if score #DynastyUltActive PVE matches 0 run function rb:pve/waves/recruit_raid/commanders/dynasty/lightning_start
