scoreboard players set #WarbrandBarrageCD PVE 800
scoreboard players set #WarbrandBarrageStep PVE 10
scoreboard players set #WarbrandVoice RNG 1
execute if predicate rb:chance_50 run scoreboard players set #WarbrandVoice RNG 2
execute if predicate rb:chance_30 run scoreboard players set #WarbrandVoice RNG 3
execute if score #WarbrandVoice RNG matches 1 run tellraw @a [{"text":"[Warbrand Commander] ","color":"gold","bold":true},{"text":"Archers, black out the sky! Give 'em poison for answers.","color":"dark_green"}]
# Recruit PVE voice cue
execute if score #WarbrandVoice RNG matches 1 run execute as @a at @s run playsound recruitvoice:commander.warbrand.barrage_start_01 master @s ~ ~ ~ 10000 1
execute if score #WarbrandVoice RNG matches 2 run tellraw @a [{"text":"[Warbrand Commander] ","color":"gold","bold":true},{"text":"Loose in ranks of nine! Pin every single coward to the stone!","color":"dark_green"}]
# Recruit PVE voice cue
execute if score #WarbrandVoice RNG matches 2 run execute as @a at @s run playsound recruitvoice:commander.warbrand.barrage_start_02 master @s ~ ~ ~ 10000 1
execute if score #WarbrandVoice RNG matches 3 run tellraw @a [{"text":"[Warbrand Commander] ","color":"gold","bold":true},{"text":"Rain venom. I want their healers counting ghosts by morning.","color":"dark_green"}]
# Recruit PVE voice cue
execute if score #WarbrandVoice RNG matches 3 run execute as @a at @s run playsound recruitvoice:commander.warbrand.barrage_start_03 master @s ~ ~ ~ 10000 1
playsound minecraft:entity.illusioner.cast_spell master @a ~ ~ ~ 10000 0.9
playsound minecraft:entity.arrow.shoot master @a ~ ~ ~ 10000 0.9
playsound war_horns:horn_sounds master @a ~ ~ ~ 10000 0.75
execute at @e[tag=PVEWarbrandCommander,tag=!SECAllianceCommander,limit=1] run particle minecraft:flash ~ ~2 ~ 0 0 0 0 1 force @a
execute at @e[tag=PVEWarbrandCommander,tag=!SECAllianceCommander,limit=1] run particle minecraft:large_smoke ~ ~1.5 ~ 4 2 4 0.08 140 force @a
function rb:pve/waves/recruit_raid/commanders/warbrand/barrage_tick
