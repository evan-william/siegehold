scoreboard players set #DynastyUltUsed PVE 1
scoreboard players set #DynastyUltActive PVE 1
scoreboard players set #DynastyPullStep PVE 100
scoreboard players set #DynastyAscendStep PVE 60
scoreboard players set #DynastyChargeStep PVE 200
tag @a remove PVEDynastyUltTarget
execute at @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,limit=1] run tag @a[team=Defender,distance=..20,sort=nearest,limit=1] add PVEDynastyUltTarget
data merge entity @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,limit=1] {NoAI:1b}
tellraw @a [{"text":"[Ultimate] ","color":"dark_red","bold":true},{"text":"[Dynasty Commander] ","color":"light_purple","bold":true},{"text":"One soul rises, one shadow falls. Watch the blade behind the moon.","color":"dark_purple","bold":true}]
# Recruit PVE voice cue
execute as @a at @s run playsound recruitvoice:commander.dynasty.ultimate_start_01 master @s ~ ~ ~ 10000 1
effect give @a[team=Defender] minecraft:blindness 5 0 true
effect give @a[tag=PVEDynastyUltTarget] minecraft:slowness 18 4 true
playsound war_horns:dwellers master @a ~ ~ ~ 10000 1.1
playsound minecraft:entity.ender_dragon.growl master @a ~ ~ ~ 10000 0.85
execute at @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,limit=1] run particle minecraft:dragon_breath ~ ~2 ~ 5 2 5 0.08 220 force @a
schedule function rb:pve/waves/recruit_raid/commanders/dynasty/ultimate_pull 1t replace
