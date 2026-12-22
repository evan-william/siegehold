execute if score #RecruitRaidActive PVE matches 1 if entity @e[tag=PVEPirateCaptain,tag=!SECAllianceCommander] as @a[team=Defender] at @s run particle minecraft:explosion_emitter ~ ~1 ~ 0 0 0 0 1 force @a
execute if score #RecruitRaidActive PVE matches 1 if entity @e[tag=PVEPirateCaptain,tag=!SECAllianceCommander] as @a[team=Defender] at @s run particle minecraft:flame ~ ~5 ~ 4 2 4 0.12 120 force @a
execute if score #RecruitRaidActive PVE matches 1 if entity @e[tag=PVEPirateCaptain,tag=!SECAllianceCommander] as @a[team=Defender] at @s run particle minecraft:large_smoke ~ ~4 ~ 5 2 5 0.12 150 force @a
execute if score #RecruitRaidActive PVE matches 1 if entity @e[tag=PVEPirateCaptain,tag=!SECAllianceCommander] as @a[team=Defender] at @s run particle minecraft:ash ~ ~3 ~ 5 2 5 0.08 160 force @a
execute if score #RecruitRaidActive PVE matches 1 if entity @e[tag=PVEPirateCaptain,tag=!SECAllianceCommander] as @a[team=Defender] at @s run playsound minecraft:entity.generic.explode master @a ~ ~ ~ 3.0 0.75
execute if score #RecruitRaidActive PVE matches 1 if entity @e[tag=PVEPirateCaptain,tag=!SECAllianceCommander] as @a[team=Defender] at @s run playsound minecraft:entity.lightning_bolt.thunder master @a ~ ~ ~ 1.6 1.35
execute if score #RecruitRaidActive PVE matches 1 if entity @e[tag=PVEPirateCaptain,tag=!SECAllianceCommander] as @a[team=Defender] at @s run effect give @s minecraft:slowness 2 1 true
execute if score #RecruitRaidActive PVE matches 1 if entity @e[tag=PVEPirateCaptain,tag=!SECAllianceCommander] as @a[team=Defender] at @s run effect give @s minecraft:darkness 2 0 true
execute if score #RecruitRaidActive PVE matches 1 if entity @e[tag=PVEPirateCaptain,tag=!SECAllianceCommander] as @a[team=Defender] at @s run damage @s 3 minecraft:explosion
execute if score #RecruitRaidActive PVE matches 1 if entity @e[tag=PVEPirateCaptain,tag=!SECAllianceCommander] run scoreboard players remove #PirateUltStep PVE 1
execute if score #RecruitRaidActive PVE matches 1 if entity @e[tag=PVEPirateCaptain,tag=!SECAllianceCommander] if score #PirateUltStep PVE matches 1.. run schedule function rb:pve/waves/recruit_raid/commanders/pirate/ultimate_tick 10t replace
execute unless score #RecruitRaidActive PVE matches 1 run function rb:pve/waves/recruit_raid/commanders/cleanup
