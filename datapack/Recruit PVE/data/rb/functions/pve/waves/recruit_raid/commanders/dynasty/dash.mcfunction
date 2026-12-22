scoreboard players set #DynastyDashCD PVE 1000
scoreboard players set #DynastyVoice RNG 1
execute if predicate rb:chance_50 run scoreboard players set #DynastyVoice RNG 2
execute if predicate rb:chance_30 run scoreboard players set #DynastyVoice RNG 3
execute if score #DynastyVoice RNG matches 1 run tellraw @a [{"text":"[Dynasty Commander] ","color":"light_purple","bold":true},{"text":"One step, one spark... and your line is gone.","color":"dark_purple"}]
# Recruit PVE voice cue
execute if score #DynastyVoice RNG matches 1 run execute as @a at @s run playsound recruitvoice:commander.dynasty.dash_01 master @s ~ ~ ~ 10000 1
execute if score #DynastyVoice RNG matches 2 run tellraw @a [{"text":"[Dynasty Commander] ","color":"light_purple","bold":true},{"text":"Look closely... my blade is already behind your shield.","color":"dark_purple"}]
# Recruit PVE voice cue
execute if score #DynastyVoice RNG matches 2 run execute as @a at @s run playsound recruitvoice:commander.dynasty.dash_02 master @s ~ ~ ~ 10000 1
execute if score #DynastyVoice RNG matches 3 run tellraw @a [{"text":"[Dynasty Commander] ","color":"light_purple","bold":true},{"text":"Blink... and you'll lose the ground beneath you.","color":"dark_purple"}]
# Recruit PVE voice cue
execute if score #DynastyVoice RNG matches 3 run execute as @a at @s run playsound recruitvoice:commander.dynasty.dash_03 master @s ~ ~ ~ 10000 1
execute as @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,limit=1] at @s run particle minecraft:end_rod ~ ~1 ~ 1.5 1 1.5 0.12 80 force @a
execute as @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,limit=1] at @s run particle minecraft:electric_spark ~ ~1 ~ 2 1 2 0.16 120 force @a
execute as @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,limit=1] at @s run playsound minecraft:entity.enderman.teleport master @a ~ ~ ~ 10000 0.9
execute as @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,limit=1] at @s run playsound minecraft:item.trident.riptide_3 master @a ~ ~ ~ 10000 0.85
execute as @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,limit=1] at @s facing entity @e[team=Defender,distance=..18,sort=nearest,limit=1] eyes run tp @s ^ ^ ^7
execute as @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,limit=1] at @s run particle minecraft:sweep_attack ~ ~1 ~ 2 1 2 0.2 24 force @a
execute as @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,limit=1] at @s run particle minecraft:crit ~ ~1 ~ 3 1 3 0.2 80 force @a
execute as @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,limit=1] at @s run playsound minecraft:entity.player.attack.sweep master @a ~ ~ ~ 10000 1.0
execute as @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,limit=1] at @s as @e[team=Defender,distance=..5] run damage @s 12 minecraft:magic
execute as @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,limit=1] at @s run effect give @e[team=Defender,distance=..5] minecraft:slowness 4 1 true
