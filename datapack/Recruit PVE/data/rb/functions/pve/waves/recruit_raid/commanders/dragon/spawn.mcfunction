scoreboard players set #DragonCommanderElement RNG 1
execute if predicate rb:chance_50 run scoreboard players set #DragonCommanderElement RNG 2
execute if predicate rb:chance_30 run scoreboard players set #DragonCommanderElement RNG 3
execute if score #DragonCommanderElement RNG matches 1 run function rb:pve/waves/recruit_raid/commanders/dragon/spawn_fire
execute if score #DragonCommanderElement RNG matches 2 run function rb:pve/waves/recruit_raid/commanders/dragon/spawn_ice
execute if score #DragonCommanderElement RNG matches 3 run function rb:pve/waves/recruit_raid/commanders/dragon/spawn_lightning
playsound minecraft:item.goat_horn.sound.4 master @a ~ ~ ~ 10000 0.75
tellraw @a [{"text":"[Dragon Marshal] ","color":"dark_red","bold":true},{"text":"Scales to the front. Make their stone remember fire, frost, and thunder.","color":"gold"}]
# Recruit PVE voice cue
execute as @a at @s run playsound recruitvoice:commander.dragon.spawn_01 master @s ~ ~ ~ 10000 1
