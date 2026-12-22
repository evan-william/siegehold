scoreboard players set #KingVoiceCD PVE 100
scoreboard players set #KingVoicePick RNG 1
execute if predicate rb:chance_50 run scoreboard players add #KingVoicePick RNG 1
execute if predicate rb:chance_50 run scoreboard players add #KingVoicePick RNG 2
execute if score #KingVoicePick RNG matches 4.. run scoreboard players set #KingVoicePick RNG 3
execute if score #KingVoicePick RNG matches 1 run tellraw @a [{"text":"[King] ","color":"gold","bold":true},{"text":"A blade found me. Close the breach!","color":"yellow"}]
# Recruit PVE voice cue
execute if score #KingVoicePick RNG matches 1 run execute as @a at @s run playsound recruitvoice:commander.king.hit_01 master @s ~ ~ ~ 10000 1
execute if score #KingVoicePick RNG matches 2 run tellraw @a [{"text":"[King] ","color":"gold","bold":true},{"text":"I am hit. Healers, keep your hands steady!","color":"yellow"}]
# Recruit PVE voice cue
execute if score #KingVoicePick RNG matches 2 run execute as @a at @s run playsound recruitvoice:commander.king.hit_02 master @s ~ ~ ~ 10000 1
execute if score #KingVoicePick RNG matches 3 run tellraw @a [{"text":"[King] ","color":"gold","bold":true},{"text":"That one drew blood. Defenders, answer it twice over!","color":"yellow"}]
# Recruit PVE voice cue
execute if score #KingVoicePick RNG matches 3 run execute as @a at @s run playsound recruitvoice:commander.king.hit_03 master @s ~ ~ ~ 10000 1
playsound minecraft:entity.villager.hurt master @a ~ ~ ~ 10000 0.75
