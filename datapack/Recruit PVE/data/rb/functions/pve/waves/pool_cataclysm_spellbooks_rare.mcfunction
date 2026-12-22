# Auto-generated reference pool: cataclysm_spellbooks Rare.
scoreboard players set #CataclysmSpellbooksRarePick RNG 1
execute if predicate rb:chance_50 run scoreboard players add #CataclysmSpellbooksRarePick RNG 1
execute if predicate rb:chance_50 run scoreboard players add #CataclysmSpellbooksRarePick RNG 2
execute if score #CataclysmSpellbooksRarePick RNG matches 4.. run function rb:pve/waves/pool_cataclysm_spellbooks_rare
execute if score #CataclysmSpellbooksRarePick RNG matches 1 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon cataclysm_spellbooks:phantom_ancient_remnant ~ ~ ~ {Tags:["PVEEnemy","PVEBoss","PVECataclysmSpellbooks","PVEReferenceNew","PVERare","PVEReferenceBoss"],CustomName:'{"text":"Phantom Remnant","color":"dark_red"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #CataclysmSpellbooksRarePick RNG matches 2 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon cataclysm_spellbooks:summoned_coralssus ~ ~ ~ {Tags:["PVEEnemy","PVEBoss","PVECataclysmSpellbooks","PVEReferenceNew","PVERare","PVEReferenceBoss"],CustomName:'{"text":"Summoned Coralssus Prime","color":"dark_red"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #CataclysmSpellbooksRarePick RNG matches 3 at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon cataclysm_spellbooks:summoned_aptrgangr ~ ~ ~ {Tags:["PVEEnemy","PVEBoss","PVECataclysmSpellbooks","PVEReferenceNew","PVERare","PVEReferenceBoss"],CustomName:'{"text":"Summoned Aptrgangr Lord","color":"dark_red"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if entity @e[tag=PVEReferenceBoss,tag=!PVEDiffApplied] run tellraw @a [{"text":"[Boss Threat] ","color":"dark_red","bold":true},{"text":"A reference boss has joined this wave.","color":"gold"}]
execute if entity @e[tag=PVEReferenceBoss,tag=!PVEDiffApplied] run playsound minecraft:entity.wither.spawn master @a ~ ~ ~ 10000 0.75
