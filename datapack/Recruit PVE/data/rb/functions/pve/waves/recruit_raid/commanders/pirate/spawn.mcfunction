function rb:pve/waves/recruit_raid/select_spawn_abc
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon recruits:recruit_shieldman ~ ~ ~ {Tags:["PVEEnemy","PVEPirateCaptain","PVERecruitEnemy","PVESiege","PVERare"],CustomName:'{"text":"Pirate Warbrand Captain","color":"dark_aqua","bold":true}',CustomNameVisible:1b,Team:"Attacker",PersistenceRequired:1b,CanPickUpLoot:0b,Health:94f,HandItems:[{id:"lfpirates:poison_bone_cutlass",Count:1b,tag:{Damage:0,display:{Name:'{"text":"Pirate Commander Cutlass","color":"dark_aqua","italic":false}'},Enchantments:[{id:"minecraft:sharpness",lvl:3s},{id:"minecraft:unbreaking",lvl:3s}]}},{id:"lfpirates:hook",Count:1b}],HandDropChances:[2.0f,0.0f],ArmorItems:[{id:"lfpirates:pirate_tier_3_boots",Count:1b,tag:{Damage:0,Enchantments:[{id:"minecraft:protection",lvl:3s}]}},{id:"lfpirates:pirate_tier_3_leggings",Count:1b,tag:{Damage:0,Enchantments:[{id:"minecraft:protection",lvl:3s}]}},{id:"lfpirates:pirate_tier_3_chestplate",Count:1b,tag:{Damage:0,Enchantments:[{id:"minecraft:protection",lvl:3s}]}},{id:"lfpirates:pirate_tier_3_helmet",Count:1b,tag:{Damage:0,Enchantments:[{id:"minecraft:protection",lvl:3s}]}}],Attributes:[{Name:"generic.max_health",Base:94d},{Name:"generic.attack_damage",Base:10d},{Name:"generic.movement_speed",Base:0.26d},{Name:"generic.knockback_resistance",Base:0.50d},{Name:"generic.follow_range",Base:128d}]}
function rb:pve/waves/recruit_raid/restore_spawn_c
scoreboard players set #PirateBackupCD PVE 240
scoreboard players set #PirateBackupActive PVE 0
scoreboard players set #PirateCannonCD PVE 420
scoreboard players set #PirateUltCD PVE 900
scoreboard players set #PirateCannonStep PVE 0
tellraw @a [{"text":"[Pirate Captain] ","color":"dark_aqua","bold":true},{"text":"Black sails up! Tonight, we're raiding a damn castle!","color":"aqua"}]
# Recruit PVE voice cue
execute as @a at @s run playsound recruitvoice:commander.pirate.spawn_01 master @s ~ ~ ~ 10000 1
playsound minecraft:item.goat_horn.sound.6 master @a ~ ~ ~ 10000 0.8
execute at @e[tag=PVEPirateCaptain,tag=!SECAllianceCommander,sort=nearest,limit=1] run particle minecraft:campfire_cosy_smoke ~ ~1.5 ~ 2 1 2 0.06 90 force @a
