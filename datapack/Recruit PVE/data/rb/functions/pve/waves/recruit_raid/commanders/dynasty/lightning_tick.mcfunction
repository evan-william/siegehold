execute if score #RecruitRaidActive PVE matches 1 if entity @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander] as @a[team=Defender] at @s run summon lightning_bolt ~ ~ ~
execute if score #RecruitRaidActive PVE matches 1 if entity @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander] as @a[team=Defender] at @s run particle minecraft:flash ~ ~1 ~ 0 0 0 0 1 force @a
execute if score #RecruitRaidActive PVE matches 1 if entity @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander] run playsound minecraft:entity.lightning_bolt.thunder master @a ~ ~ ~ 10000 0.8
execute if score #RecruitRaidActive PVE matches 1 if entity @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander] run scoreboard players remove #DynastyLightningStep PVE 1
execute if score #RecruitRaidActive PVE matches 1 if entity @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander] if score #DynastyLightningStep PVE matches 1.. run schedule function rb:pve/waves/recruit_raid/commanders/dynasty/lightning_tick 12t replace
execute unless score #RecruitRaidActive PVE matches 1 run scoreboard players set #DynastyLightningStep PVE 0
