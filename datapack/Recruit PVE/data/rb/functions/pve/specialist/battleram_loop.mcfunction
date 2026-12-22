execute as @e[tag=NewPVEBattleRam] at @s run summon armor_stand ^0.75 ^ ^-0.35 {Tags:["PVEBattleRamVisual","PVEBattleRamCarrierLeft"],Invisible:0b,NoGravity:1b,ShowArms:1b,ArmorItems:[{id:"magistuarmory:chainmail_boots",Count:1b},{id:"magistuarmory:chainmail_leggings",Count:1b},{id:"magistuarmory:chainmail_chestplate",Count:1b},{id:"magistuarmory:kettlehat",Count:1b}],HandItems:[{id:"minecraft:oak_log",Count:1b},{}],DisabledSlots:4144959}
execute as @e[tag=NewPVEBattleRam] at @s run summon armor_stand ^-0.75 ^ ^-0.35 {Tags:["PVEBattleRamVisual","PVEBattleRamCarrierRight"],Invisible:0b,NoGravity:1b,ShowArms:1b,ArmorItems:[{id:"magistuarmory:chainmail_boots",Count:1b},{id:"magistuarmory:chainmail_leggings",Count:1b},{id:"magistuarmory:chainmail_chestplate",Count:1b},{id:"magistuarmory:kettlehat",Count:1b}],HandItems:[{id:"minecraft:oak_log",Count:1b},{}],DisabledSlots:4144959}
execute as @e[tag=NewPVEBattleRam] at @s run summon block_display ~ ~1.15 ~ {Tags:["PVEBattleRamVisual","PVEBattleRamBeam"],block_state:{Name:"minecraft:stripped_oak_log",Properties:{axis:"z"}},transformation:{translation:[-0.5f,-0.5f,-1.6f],scale:[1.0f,1.0f,3.2f],left_rotation:[0.0f,0.0f,0.0f,1.0f],right_rotation:[0.0f,0.0f,0.0f,1.0f]}}
scoreboard players set @e[tag=NewPVEBattleRam] Cooldown 0
tag @e[tag=NewPVEBattleRam] remove NewPVEBattleRam
execute as @e[tag=PVEBattleRam] at @s rotated as @s run tp @e[tag=PVEBattleRamBeam,distance=..6,limit=1,sort=nearest] ~ ~1.15 ~ ~ ~
execute as @e[tag=PVEBattleRam] at @s rotated as @s run tp @e[tag=PVEBattleRamCarrierLeft,distance=..6,limit=1,sort=nearest] ^0.75 ^ ^-0.35 ~ ~
execute as @e[tag=PVEBattleRam] at @s rotated as @s run tp @e[tag=PVEBattleRamCarrierRight,distance=..6,limit=1,sort=nearest] ^-0.75 ^ ^-0.35 ~ ~
execute as @e[tag=PVEBattleRam] run scoreboard players add @s Cooldown 1
execute as @e[tag=PVEBattleRam,scores={Cooldown=40..}] at @s if entity @e[tag=PVEGate,distance=..7,limit=1] run playsound minecraft:entity.zombie.attack_wooden_door master @a[distance=..70] ~ ~ ~ 2.7 0.45
execute as @e[tag=PVEBattleRam,scores={Cooldown=40..}] at @s if entity @e[tag=PVEGate,distance=..7,limit=1] run particle block minecraft:stripped_oak_log ~ ~1 ~ 1.4 1.0 1.4 0.15 90 normal
execute as @e[tag=PVEBattleRam,scores={Cooldown=40..}] at @s if entity @e[tag=PVEGate,distance=..7,limit=1] run damage @e[tag=PVEGate,distance=..7,limit=1,sort=nearest] 18 minecraft:generic by @s
execute as @e[tag=PVEBattleRam,scores={Cooldown=40..}] run scoreboard players set @s Cooldown 0
execute as @e[tag=PVEBattleRamVisual] at @s unless entity @e[tag=PVEBattleRam,distance=..7] run kill @s
