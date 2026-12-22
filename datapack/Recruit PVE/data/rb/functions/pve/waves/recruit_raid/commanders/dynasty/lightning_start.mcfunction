scoreboard players set #DynastyLightningCD PVE 1000
scoreboard players set #DynastyLightningStep PVE 4
scoreboard players set #DynastyVoice RNG 1
execute if predicate rb:chance_50 run scoreboard players set #DynastyVoice RNG 2
execute if predicate rb:chance_30 run scoreboard players set #DynastyVoice RNG 3
execute if score #DynastyVoice RNG matches 1 run tellraw @a [{"text":"[Dynasty Commander] ","color":"light_purple","bold":true},{"text":"Take four breaths. That's all the time heaven will give you.","color":"aqua"}]
# Recruit PVE voice cue
execute if score #DynastyVoice RNG matches 1 run execute as @a at @s run playsound recruitvoice:commander.dynasty.lightning_start_01 master @s ~ ~ ~ 10000 1
execute if score #DynastyVoice RNG matches 2 run tellraw @a [{"text":"[Dynasty Commander] ","color":"light_purple","bold":true},{"text":"Count the thunder. But on the fourth... stop counting.","color":"aqua"}]
# Recruit PVE voice cue
execute if score #DynastyVoice RNG matches 2 run execute as @a at @s run playsound recruitvoice:commander.dynasty.lightning_start_02 master @s ~ ~ ~ 10000 1
execute if score #DynastyVoice RNG matches 3 run tellraw @a [{"text":"[Dynasty Commander] ","color":"light_purple","bold":true},{"text":"Clouds, kneel. Light spears, pick every single defender.","color":"aqua"}]
# Recruit PVE voice cue
execute if score #DynastyVoice RNG matches 3 run execute as @a at @s run playsound recruitvoice:commander.dynasty.lightning_start_03 master @s ~ ~ ~ 10000 1
playsound minecraft:item.trident.thunder master @a ~ ~ ~ 10000 0.9
playsound minecraft:entity.illusioner.prepare_blindness master @a ~ ~ ~ 10000 0.85
playsound minecraft:item.goat_horn.sound.5 master @a ~ ~ ~ 10000 0.65
execute at @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,limit=1] run particle minecraft:end_rod ~ ~2 ~ 3 2 3 0.09 140 force @a
execute at @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,limit=1] run particle minecraft:electric_spark ~ ~2 ~ 5 2 5 0.14 220 force @a
schedule function rb:pve/waves/recruit_raid/commanders/dynasty/lightning_tick 80t replace
