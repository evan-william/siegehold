function rb:pve/waves/recruit_raid/select_spawn_abc
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon recruits:recruit_shieldman ~ ~ ~ {Tags:["PVEEnemy","PVECustomRecruitEnemy","PVERecruitEnemy","PVEWarbrandCommander","PVESiege","PVERare"],CustomName:'{"text":"Warbrand Commander","color":"gold","bold":true}',CustomNameVisible:1b,Team:"Attacker",PersistenceRequired:1b,CanPickUpLoot:0b,Health:96f,HandItems:[{id:"fantasy_weapons:weapon_royal_greatsword",Count:1b,tag:{Damage:0,display:{Name:'{"text":"General Great Sword","color":"gold","italic":false}'},Enchantments:[{id:"minecraft:sharpness",lvl:3s},{id:"minecraft:unbreaking",lvl:3s}]}},{}],HandDropChances:[2.0f,0.0f],ArmorItems:[{id:"fantasy_armor:silver_knight_boots",Count:1b,tag:{Damage:0,Enchantments:[{id:"minecraft:protection",lvl:3s}]}},{id:"fantasy_armor:silver_knight_leggings",Count:1b,tag:{Damage:0,Enchantments:[{id:"minecraft:protection",lvl:3s}]}},{id:"fantasy_armor:silver_knight_chestplate",Count:1b,tag:{Damage:0,Enchantments:[{id:"minecraft:protection",lvl:3s}]}},{id:"fantasy_armor:silver_knight_helmet",Count:1b,tag:{Damage:0,Enchantments:[{id:"minecraft:protection",lvl:3s}]}}],Attributes:[{Name:"generic.max_health",Base:96d},{Name:"generic.attack_damage",Base:11d},{Name:"generic.movement_speed",Base:0.25d},{Name:"generic.knockback_resistance",Base:0.55d},{Name:"generic.follow_range",Base:128d}]}
function rb:pve/waves/recruit_raid/restore_spawn_c
scoreboard players set #WarbrandBackupCD PVE 200
scoreboard players set #WarbrandBackupActive PVE 0
scoreboard players set #WarbrandBarrageCD PVE 300
scoreboard players set #WarbrandUltCD PVE 600
tellraw @a [{"text":"[Warbrand Commander] ","color":"gold","bold":true},{"text":"Blades up! Break their line and smash that gate to pieces!","color":"red"}]
# Recruit PVE voice cue
execute as @a at @s run playsound recruitvoice:commander.warbrand.spawn_01 master @s ~ ~ ~ 10000 1
playsound war_horns:mordor master @a ~ ~ ~ 10000 0.9
playsound minecraft:entity.evoker.prepare_attack master @a ~ ~ ~ 10000 0.8
execute at @e[tag=PVEWarbrandCommander,tag=!SECAllianceCommander,sort=nearest,limit=1] run particle minecraft:flash ~ ~1.5 ~ 0 0 0 0 1 force @a
execute at @e[tag=PVEWarbrandCommander,tag=!SECAllianceCommander,sort=nearest,limit=1] run particle minecraft:large_smoke ~ ~1 ~ 2 1 2 0.05 80 force @a
function rb:pve/waves/recruit_raid/commanders/warbrand/spawn_juggernaut
function rb:pve/waves/recruit_raid/commanders/warbrand/spawn_juggernaut
execute if predicate rb:chance_50 run function rb:pve/waves/recruit_raid/commanders/warbrand/spawn_juggernaut
function rb:pve/waves/recruit_raid/select_spawn_abc
function rb:pve/waves/recruit_raid/restore_spawn_c
