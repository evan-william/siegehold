# Auto-generated reference pool: alexmobs Rare.
scoreboard players set #AlexmobsRarePick RNG 1
execute if predicate rb:chance_50 run scoreboard players add #AlexmobsRarePick RNG 1
execute if predicate rb:chance_50 run scoreboard players add #AlexmobsRarePick RNG 2
execute if predicate rb:chance_50 run scoreboard players add #AlexmobsRarePick RNG 4
execute if score #AlexmobsRarePick RNG matches 6.. run function rb:pve/waves/pool_alexmobs_rare
execute if score #AlexmobsRarePick RNG matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon alexsmobs:warped_mosco ~ ~6 ~ {Tags:["PVEEnemy","PVEBoss","PVEAlexmobs","PVEReferenceNew","PVERare","PVEReferenceBoss"],CustomName:'{"text":"Warped Mosco","color":"dark_red"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #AlexmobsRarePick RNG matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon alexsmobs:farseer ~ ~ ~ {Tags:["PVEEnemy","PVEBoss","PVEAlexmobs","PVEReferenceNew","PVERare","PVEReferenceBoss"],CustomName:'{"text":"Farseer","color":"dark_red"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #AlexmobsRarePick RNG matches 3 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon alexsmobs:void_worm ~ ~ ~ {Tags:["PVEEnemy","PVEBoss","PVEAlexmobs","PVEReferenceNew","PVERare","PVEReferenceBoss"],CustomName:'{"text":"Void Worm","color":"dark_red"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #AlexmobsRarePick RNG matches 4 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon alexsmobs:bone_serpent ~ ~ ~ {Tags:["PVEEnemy","PVEBoss","PVEAlexmobs","PVEReferenceNew","PVERare","PVEReferenceBoss"],CustomName:'{"text":"Bone Serpent Alpha","color":"dark_red"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #AlexmobsRarePick RNG matches 5 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon alexsmobs:guster ~ ~ ~ {Tags:["PVEEnemy","PVEBoss","PVEAlexmobs","PVEReferenceNew","PVERare","PVEReferenceBoss"],CustomName:'{"text":"Guster Maelstrom","color":"dark_red"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if entity @e[tag=PVEReferenceBoss,tag=!PVEDiffApplied] run tellraw @a [{"text":"[Boss Threat] ","color":"dark_red","bold":true},{"text":"A reference boss has joined this wave.","color":"gold"}]
execute if entity @e[tag=PVEReferenceBoss,tag=!PVEDiffApplied] run playsound minecraft:entity.wither.spawn master @a ~ ~ ~ 10000 0.75
