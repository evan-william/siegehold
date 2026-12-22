scoreboard players set #WarbrandBackupCD PVE 600
scoreboard players set #WarbrandBackupActive PVE 1
scoreboard players set #WarbrandVoice RNG 1
execute if predicate rb:chance_50 run scoreboard players set #WarbrandVoice RNG 2
execute if predicate rb:chance_30 run scoreboard players set #WarbrandVoice RNG 3
execute if score #WarbrandVoice RNG matches 1 run tellraw @a [{"text":"[Warbrand Commander] ","color":"gold","bold":true},{"text":"Second line, get those shields forward! Choke 'em with the dust.","color":"red"}]
# Recruit PVE voice cue
execute if score #WarbrandVoice RNG matches 1 run execute as @a at @s run playsound recruitvoice:commander.warbrand.backup_01 master @s ~ ~ ~ 10000 1
execute if score #WarbrandVoice RNG matches 2 run tellraw @a [{"text":"[Warbrand Commander] ","color":"gold","bold":true},{"text":"Reserves, into the breach! No one runs while I'm still breathing!","color":"red"}]
# Recruit PVE voice cue
execute if score #WarbrandVoice RNG matches 2 run execute as @a at @s run playsound recruitvoice:commander.warbrand.backup_02 master @s ~ ~ ~ 10000 1
execute if score #WarbrandVoice RNG matches 3 run tellraw @a [{"text":"[Warbrand Commander] ","color":"gold","bold":true},{"text":"Bring that damn banner up. Let's crush their pride under our boots.","color":"red"}]
# Recruit PVE voice cue
execute if score #WarbrandVoice RNG matches 3 run execute as @a at @s run playsound recruitvoice:commander.warbrand.backup_03 master @s ~ ~ ~ 10000 1
playsound war_horns:horn_sounds master @a ~ ~ ~ 10000 1.0
playsound minecraft:entity.pillager.celebrate master @a ~ ~ ~ 10000 0.8
schedule function rb:pve/waves/recruit_raid/commanders/warbrand/backup_spawn_1 1t replace
