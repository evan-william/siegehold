scoreboard players set #PirateUltCD PVE 1600
scoreboard players set #PirateUltStep PVE 10
scoreboard players set #PirateVoice RNG 1
execute if predicate rb:chance_50 run scoreboard players set #PirateVoice RNG 2
execute if predicate rb:chance_30 run scoreboard players set #PirateVoice RNG 3
execute if score #PirateVoice RNG matches 1 run tellraw @a [{"text":"[Ultimate] ","color":"dark_red","bold":true},{"text":"[Pirate Captain] ","color":"dark_aqua","bold":true},{"text":"All guns, all decks! Turn the sky into a broadside!","color":"dark_green","bold":true}]
# Recruit PVE voice cue
execute if score #PirateVoice RNG matches 1 run execute as @a at @s run playsound recruitvoice:commander.pirate.ultimate_start_01 master @s ~ ~ ~ 10000 1
execute if score #PirateVoice RNG matches 2 run tellraw @a [{"text":"[Ultimate] ","color":"dark_red","bold":true},{"text":"[Pirate Captain] ","color":"dark_aqua","bold":true},{"text":"Ten thunderheads. Let this castle hear the ocean scream!","color":"dark_green","bold":true}]
# Recruit PVE voice cue
execute if score #PirateVoice RNG matches 2 run execute as @a at @s run playsound recruitvoice:commander.pirate.ultimate_start_02 master @s ~ ~ ~ 10000 1
execute if score #PirateVoice RNG matches 3 run tellraw @a [{"text":"[Ultimate] ","color":"dark_red","bold":true},{"text":"[Pirate Captain] ","color":"dark_aqua","bold":true},{"text":"Black powder choir, sing! No prisoners... just fire!","color":"dark_green","bold":true}]
# Recruit PVE voice cue
execute if score #PirateVoice RNG matches 3 run execute as @a at @s run playsound recruitvoice:commander.pirate.ultimate_start_03 master @s ~ ~ ~ 10000 1
kill @e[tag=PVEPirateUndead]
playsound minecraft:entity.wither.spawn master @a ~ ~ ~ 10000 1.15
playsound minecraft:item.goat_horn.sound.7 master @a ~ ~ ~ 10000 0.55
playsound minecraft:entity.player.splash master @a ~ ~ ~ 10000 0.65
effect give @a[team=Defender] minecraft:blindness 6 0 true
effect give @a[team=Defender] minecraft:nausea 8 0 true
execute at @e[tag=PVEPirateCaptain,tag=!SECAllianceCommander,limit=1] run particle minecraft:flash ~ ~2 ~ 0 0 0 0 1 force @a
execute at @e[tag=PVEPirateCaptain,tag=!SECAllianceCommander,limit=1] run particle minecraft:campfire_cosy_smoke ~ ~2 ~ 6 2 6 0.1 240 force @a
function rb:pve/waves/recruit_raid/commanders/pirate/ultimate_tick
