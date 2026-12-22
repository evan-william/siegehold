scoreboard players set #WarbrandUltCD PVE 1400
scoreboard players set #WarbrandUltActive PVE 1
scoreboard players set #WarbrandUltStep PVE 20
scoreboard players set #WarbrandVoice RNG 1
execute if predicate rb:chance_50 run scoreboard players set #WarbrandVoice RNG 2
execute if predicate rb:chance_30 run scoreboard players set #WarbrandVoice RNG 3
execute if score #WarbrandVoice RNG matches 1 run tellraw @a [{"text":"[Ultimate] ","color":"dark_red","bold":true},{"text":"[Warbrand Commander] ","color":"gold","bold":true},{"text":"Listen to that drum... Even the ground is marching with us now.","color":"dark_red","bold":true}]
# Recruit PVE voice cue
execute if score #WarbrandVoice RNG matches 1 run execute as @a at @s run playsound recruitvoice:commander.warbrand.ultimate_start_01 master @s ~ ~ ~ 10000 1
execute if score #WarbrandVoice RNG matches 2 run tellraw @a [{"text":"[Ultimate] ","color":"dark_red","bold":true},{"text":"[Warbrand Commander] ","color":"gold","bold":true},{"text":"Hold 'em in the killing square. Let the dirt chew the brave ones first.","color":"dark_red","bold":true}]
# Recruit PVE voice cue
execute if score #WarbrandVoice RNG matches 2 run execute as @a at @s run playsound recruitvoice:commander.warbrand.ultimate_start_02 master @s ~ ~ ~ 10000 1
execute if score #WarbrandVoice RNG matches 3 run tellraw @a [{"text":"[Ultimate] ","color":"dark_red","bold":true},{"text":"[Warbrand Commander] ","color":"gold","bold":true},{"text":"No mercy, no songs, no graves. Bury them standing.","color":"dark_red","bold":true}]
# Recruit PVE voice cue
execute if score #WarbrandVoice RNG matches 3 run execute as @a at @s run playsound recruitvoice:commander.warbrand.ultimate_start_03 master @s ~ ~ ~ 10000 1
effect give @e[tag=PVERecruitEnemy] minecraft:speed 14 2 true
playsound war_horns:mordor master @a ~ ~ ~ 10000 1.2
playsound minecraft:entity.wither.spawn master @a ~ ~ ~ 10000 0.8
execute at @e[tag=PVEWarbrandCommander,tag=!SECAllianceCommander,limit=1] run particle minecraft:flash ~ ~2 ~ 0 0 0 0 1 force @a
execute at @e[tag=PVEWarbrandCommander,tag=!SECAllianceCommander,limit=1] run particle minecraft:dragon_breath ~ ~1 ~ 4 2 4 0.08 180 force @a
kill @e[type=armor_stand,tag=PVEWarbrandQuakeZone]
execute as @e[tag=PVEWarbrandCommander,tag=!SECAllianceCommander,limit=1] at @s as @e[team=Defender,distance=..20,sort=nearest,limit=8] at @s run summon armor_stand ~ ~ ~ {Tags:["PVEWarbrandQuakeZone"],Invisible:1b,Marker:1b,NoGravity:1b,Invulnerable:1b}
execute at @e[type=armor_stand,tag=PVEWarbrandQuakeZone] run particle minecraft:block minecraft:deepslate ~ ~0.2 ~ 1.6 0.2 1.6 0.15 80 force @a
function rb:pve/waves/recruit_raid/commanders/warbrand/ultimate_tick
