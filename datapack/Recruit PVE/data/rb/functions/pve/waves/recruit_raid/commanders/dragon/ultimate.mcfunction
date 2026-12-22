scoreboard players set #DragonUltDelay PVE 1200
tellraw @a [{"text":"[Ultimate] ","color":"dark_red","bold":true},{"text":"[Dragon Marshal] ","color":"dark_red","bold":true},{"text":"The covenant opens its throat. Look up, defenders.","color":"gold"}]
# Recruit PVE voice cue
execute as @a at @s run playsound recruitvoice:commander.dragon.ultimate_01 master @s ~ ~ ~ 10000 1
title @a title [{"text":"THE SKY BREAKS","color":"dark_red","bold":true}]
title @a subtitle [{"text":"An ancient wing answers the marshal's call","color":"gold"}]
particle minecraft:dragon_breath ~ ~2 ~ 3 1.5 3 0.08 260 force @a
particle minecraft:explosion ~ ~3 ~ 2 1 2 0.02 24 force @a
particle minecraft:cloud ~ ~1 ~ 4 1 4 0.05 180 force @a
playsound minecraft:entity.ender_dragon.growl master @a ~ ~ ~ 10000 0.75
playsound minecraft:entity.ender_dragon.flap master @a ~ ~ ~ 10000 0.7
playsound minecraft:entity.lightning_bolt.thunder master @a ~ ~ ~ 10000 0.55
playsound minecraft:item.goat_horn.sound.7 master @a ~ ~ ~ 10000 0.95
playsound minecraft:block.beacon.activate master @a ~ ~ ~ 10000 0.8
execute if entity @s[tag=PVEFireDragonMarshal] run function rb:pve/waves/recruit_raid/commanders/dragon/ultimate_fire
execute if entity @s[tag=PVEIceDragonMarshal] run function rb:pve/waves/recruit_raid/commanders/dragon/ultimate_ice
execute if entity @s[tag=PVELightningDragonMarshal] run function rb:pve/waves/recruit_raid/commanders/dragon/ultimate_lightning
