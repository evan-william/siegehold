scoreboard players set #PirateCannonCD PVE 800
scoreboard players set #PirateCannonStep PVE 3
scoreboard players set #PirateVoice RNG 1
execute if predicate rb:chance_50 run scoreboard players set #PirateVoice RNG 2
execute if predicate rb:chance_30 run scoreboard players set #PirateVoice RNG 3
execute if score #PirateVoice RNG matches 1 run tellraw @a [{"text":"[Pirate Captain] ","color":"dark_aqua","bold":true},{"text":"Light the fuses! Drop the whole damn deck on their heads!","color":"gold"}]
# Recruit PVE voice cue
execute if score #PirateVoice RNG matches 1 run execute as @a at @s run playsound recruitvoice:commander.pirate.cannon_start_01 master @s ~ ~ ~ 10000 1
execute if score #PirateVoice RNG matches 2 run tellraw @a [{"text":"[Pirate Captain] ","color":"dark_aqua","bold":true},{"text":"Powder crew, three volleys! Show this courtyard what the sea tastes like.","color":"gold"}]
# Recruit PVE voice cue
execute if score #PirateVoice RNG matches 2 run execute as @a at @s run playsound recruitvoice:commander.pirate.cannon_start_02 master @s ~ ~ ~ 10000 1
execute if score #PirateVoice RNG matches 3 run tellraw @a [{"text":"[Pirate Captain] ","color":"dark_aqua","bold":true},{"text":"Keep the fuse rain steady. Break their line, don't blow up the whole world.","color":"gold"}]
# Recruit PVE voice cue
execute if score #PirateVoice RNG matches 3 run execute as @a at @s run playsound recruitvoice:commander.pirate.cannon_start_03 master @s ~ ~ ~ 10000 1
playsound minecraft:item.goat_horn.sound.6 master @a ~ ~ ~ 10000 0.65
playsound minecraft:entity.firework_rocket.launch master @a ~ ~ ~ 10000 0.55
function rb:pve/waves/recruit_raid/commanders/pirate/cannon_tick
