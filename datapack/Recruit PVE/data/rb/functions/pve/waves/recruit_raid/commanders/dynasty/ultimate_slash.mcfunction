execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 if entity @a[tag=PVEDynastyUltTarget] run tellraw @a [{"text":"[Ultimate] ","color":"dark_red","bold":true},{"text":"[Dynasty Commander] ","color":"light_purple","bold":true},{"text":"Falling star form... Final cut.","color":"aqua","bold":true}]
# Recruit PVE voice cue
execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 if entity @a[tag=PVEDynastyUltTarget] run execute as @a at @s run playsound recruitvoice:commander.dynasty.ultimate_slash_01 master @s ~ ~ ~ 10000 1
execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 if entity @a[tag=PVEDynastyUltTarget] run playsound minecraft:entity.lightning_bolt.thunder master @a ~ ~ ~ 10000 1.2
execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 if entity @a[tag=PVEDynastyUltTarget] run playsound minecraft:entity.player.attack.sweep master @a ~ ~ ~ 10000 1.1
execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 if entity @a[tag=PVEDynastyUltTarget] at @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,limit=1] run particle minecraft:sweep_attack ~ ~1 ~ 6 2 6 0.1 80 force @a
execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 if entity @a[tag=PVEDynastyUltTarget] at @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,limit=1] run particle minecraft:end_rod ~ ~1 ~ 8 3 8 0.12 220 force @a
execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 at @a[tag=PVEDynastyUltTarget,limit=1] run particle minecraft:flash ~ ~1 ~ 0 0 0 0 1 force @a
execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 at @a[tag=PVEDynastyUltTarget,limit=1] run particle minecraft:dragon_breath ~ ~1 ~ 4 2 4 0.1 160 force @a
execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 at @a[tag=PVEDynastyUltTarget,limit=1] run summon lightning_bolt ~ ~ ~
execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 at @a[tag=PVEDynastyUltTarget,limit=1] run summon lightning_bolt ~2 ~ ~
execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 at @a[tag=PVEDynastyUltTarget,limit=1] run summon lightning_bolt ~-2 ~ ~
execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 at @a[tag=PVEDynastyUltTarget,limit=1] run summon lightning_bolt ~ ~ ~2
execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 at @a[tag=PVEDynastyUltTarget,limit=1] run summon lightning_bolt ~ ~ ~-2
execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 at @a[tag=PVEDynastyUltTarget,limit=1] run summon lightning_bolt ~4 ~ ~4
execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 at @a[tag=PVEDynastyUltTarget,limit=1] run summon lightning_bolt ~-4 ~ ~-4
execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 at @a[tag=PVEDynastyUltTarget,limit=1] run summon arrow ~ ~7 ~ {Tags:["PVEDynastyUltSlash"],pickup:0b,damage:500.0d,crit:1b,Motion:[0.0d,-4.0d,0.0d]}
execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 run schedule function rb:pve/waves/recruit_raid/commanders/dynasty/ultimate_finish 20t replace
execute unless score #RecruitRaidActive PVE matches 1 run function rb:pve/waves/recruit_raid/commanders/cleanup
