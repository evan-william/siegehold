scoreboard players set #DragonBarrageCD PVE 800
scoreboard players set #DragonBarrageStep PVE 5
tellraw @a [{"text":"[Dragon Marshal] ","color":"dark_red","bold":true},{"text":"Archers of scale and storm, tear the clouds open.","color":"gold"}]
# Recruit PVE voice cue
execute as @a at @s run playsound recruitvoice:commander.dragon.barrage_start_01 master @s ~ ~ ~ 10000 1
playsound minecraft:item.goat_horn.sound.2 master @a ~ ~ ~ 10000 0.8
playsound minecraft:entity.ender_dragon.growl master @a ~ ~ ~ 10000 0.55
execute at @e[tag=PVEDragonMarshal,tag=!SECAllianceCommander,limit=1] run particle minecraft:dragon_breath ~ ~2 ~ 4 2 4 0.08 180 force @a
function rb:pve/waves/recruit_raid/commanders/dragon/barrage_tick
