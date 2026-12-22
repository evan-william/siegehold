execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 if entity @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander] if entity @a[tag=PVEDynastyUltTarget] as @a[tag=PVEDynastyUltTarget] at @s run tp @s ~ ~ ~ facing entity @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,limit=1] eyes
execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 if entity @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander] if entity @a[tag=PVEDynastyUltTarget] run effect give @a[tag=PVEDynastyUltTarget] minecraft:slowness 2 5 true
execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 if entity @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander] if entity @a[tag=PVEDynastyUltTarget] at @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,limit=1] run particle minecraft:end_rod ~ ~2 ~ 3 2 3 0.08 90 force @a
execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 if entity @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander] if entity @a[tag=PVEDynastyUltTarget] at @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,limit=1] run particle minecraft:dragon_breath ~ ~2 ~ 4 2 4 0.06 90 force @a
execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 if entity @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander] if entity @a[tag=PVEDynastyUltTarget] at @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,limit=1] run particle minecraft:sweep_attack ~ ~2 ~ 5 1 5 0.04 12 force @a
execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 if entity @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander] if entity @a[tag=PVEDynastyUltTarget] at @a[tag=PVEDynastyUltTarget,limit=1] run particle minecraft:electric_spark ~ ~1 ~ 3 2 3 0.12 80 force @a
execute if score #DynastyChargeStep PVE matches 180 run time set night
execute if score #DynastyChargeStep PVE matches 140 run time set day
execute if score #DynastyChargeStep PVE matches 100 run time set night
execute if score #DynastyChargeStep PVE matches 60 run time set day
execute if score #DynastyChargeStep PVE matches 20 run time set night
execute if score #DynastyChargeStep PVE matches 200 run tellraw @a [{"text":"[Ultimate] ","color":"dark_red","bold":true},{"text":"[Dynasty Commander] ","color":"light_purple","bold":true},{"text":"It's opening its eye.","color":"aqua","bold":true}]
# Recruit PVE voice cue
execute if score #DynastyChargeStep PVE matches 200 run execute as @a at @s run playsound recruitvoice:commander.dynasty.ultimate_charge_01 master @s ~ ~ ~ 10000 1
execute if score #DynastyChargeStep PVE matches 200 run playsound minecraft:entity.evoker.prepare_attack master @a ~ ~ ~ 10000 0.55
execute if score #DynastyChargeStep PVE matches 160 run playsound minecraft:block.amethyst_block.chime master @a ~ ~ ~ 10000 0.8
execute if score #DynastyChargeStep PVE matches 120 run playsound minecraft:block.beacon.ambient master @a ~ ~ ~ 10000 0.95
execute if score #DynastyChargeStep PVE matches 80 run playsound minecraft:block.beacon.power_select master @a ~ ~ ~ 10000 1.15
execute if score #DynastyChargeStep PVE matches 40 run playsound minecraft:entity.warden.sonic_charge master @a ~ ~ ~ 10000 1.35
execute if score #DynastyChargeStep PVE matches 20 run playsound minecraft:entity.lightning_bolt.thunder master @a ~ ~ ~ 10000 1.45
execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 if entity @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander] if entity @a[tag=PVEDynastyUltTarget] run scoreboard players remove #DynastyChargeStep PVE 5
execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 if entity @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander] if entity @a[tag=PVEDynastyUltTarget] if score #DynastyChargeStep PVE matches 1.. run schedule function rb:pve/waves/recruit_raid/commanders/dynasty/ultimate_charge 5t replace
execute if score #RecruitRaidActive PVE matches 1 if score #DynastyUltActive PVE matches 1 if entity @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander] if entity @a[tag=PVEDynastyUltTarget] unless score #DynastyChargeStep PVE matches 1.. run schedule function rb:pve/waves/recruit_raid/commanders/dynasty/ultimate_slash 1t replace
execute unless score #RecruitRaidActive PVE matches 1 run function rb:pve/waves/recruit_raid/commanders/cleanup
execute unless entity @a[tag=PVEDynastyUltTarget] run function rb:pve/waves/recruit_raid/commanders/cleanup
