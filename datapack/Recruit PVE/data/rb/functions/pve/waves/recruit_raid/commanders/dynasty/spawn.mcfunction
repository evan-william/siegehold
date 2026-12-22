function rb:pve/waves/recruit_raid/select_spawn_abc
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon recruits:recruit ~ ~ ~ {Tags:["PVEEnemy","PVECustomRecruitEnemy","PVERecruitEnemy","PVEDynastyCommander","PVESiege","PVERare"],CustomName:'{"text":"Dynasty Commander Commander","color":"light_purple","bold":true}',CustomNameVisible:1b,Team:"Attacker",PersistenceRequired:1b,CanPickUpLoot:0b,Health:92f,HandItems:[{id:"spartanfire:lightning_dragon_bone_pike",Count:1b,tag:{Damage:0,display:{Name:'{"text":"Engulfing Lightning","color":"light_purple","italic":false}'},Enchantments:[{id:"minecraft:sharpness",lvl:3s},{id:"minecraft:unbreaking",lvl:3s}]}},{}],HandDropChances:[2.0f,0.0f],ArmorItems:[{id:"samurai_dynasty:amethyst_samurai_boots",Count:1b,tag:{Damage:0,Enchantments:[{id:"minecraft:protection",lvl:3s}]}},{id:"samurai_dynasty:amethyst_samurai_leggings",Count:1b,tag:{Damage:0,Enchantments:[{id:"minecraft:protection",lvl:3s}]}},{id:"samurai_dynasty:amethyst_samurai_chestplate",Count:1b,tag:{Damage:0,Enchantments:[{id:"minecraft:protection",lvl:3s}]}},{id:"samurai_dynasty:amethyst_samurai_helmet",Count:1b,tag:{Damage:0,Enchantments:[{id:"minecraft:protection",lvl:3s}]}}],Attributes:[{Name:"generic.max_health",Base:92d},{Name:"generic.attack_damage",Base:10d},{Name:"generic.movement_speed",Base:0.26d},{Name:"generic.knockback_resistance",Base:0.48d},{Name:"generic.follow_range",Base:128d}]}
function rb:pve/waves/recruit_raid/restore_spawn_c
scoreboard players set #DynastyLightningCD PVE 260
scoreboard players set #DynastyDashCD PVE 360
scoreboard players set #DynastyUltUsed PVE 0
scoreboard players set #DynastyUltActive PVE 0
tellraw @a [{"text":"[Dynasty Commander] ","color":"light_purple","bold":true},{"text":"The violet crest is on the field. Bow... or be cut from the sky.","color":"dark_purple"}]
# Recruit PVE voice cue
execute as @a at @s run playsound recruitvoice:commander.dynasty.spawn_01 master @s ~ ~ ~ 10000 1
playsound war_horns:dwellers master @a ~ ~ ~ 10000 0.95
playsound minecraft:item.trident.thunder master @a ~ ~ ~ 10000 0.9
execute at @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,sort=nearest,limit=1] run particle minecraft:flash ~ ~1.5 ~ 0 0 0 0 1 force @a
execute at @e[tag=PVEDynastyCommander,tag=!SECAllianceCommander,sort=nearest,limit=1] run particle minecraft:end_rod ~ ~1 ~ 2 2 2 0.08 120 force @a
