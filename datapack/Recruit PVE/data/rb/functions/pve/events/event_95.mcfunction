# RB_EVENT_SCALE_V2
execute if score #Wave PVE matches 51.. run title @a times 5 60 15
execute if score #Wave PVE matches 51.. run title @a title {"text":"ECHO OF TYROS","color":"gold","bold":true}
execute if score #Wave PVE matches 51.. run title @a subtitle {"text":"The first flamebearer sends a trial by fire.","color":"red"}
execute if score #Wave PVE matches 51.. run tellraw @a [{"text":"[Rare Event] ","color":"gold","bold":true},{"text":"ECHO OF TYROS","color":"gold","bold":true},{"text":" - The first flamebearer sends a trial by fire.","color":"red"}]
execute if score #Wave PVE matches 51.. run execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:fire_boss ~10 ~ ~0 {Tags:["PVEEnemy","RandomEventMob"],CustomName:'{"text":"Echo of Tyros","color":"gold","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
execute if score #Wave PVE matches 51.. run execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:pyromancer ~-7 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #Wave PVE matches 51.. run execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon irons_spellbooks:pyromancer ~-7 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #Wave PVE matches 51.. run execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~2 run summon irons_spellbooks:pyromancer ~-7 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #Wave PVE matches 51.. run execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~-2 run summon irons_spellbooks:pyromancer ~-7 ~ ~4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #Wave PVE matches 51.. run execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:pyromancer ~-7 ~ ~-4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #Wave PVE matches 51.. run execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-2 ~ ~-2 run summon irons_spellbooks:pyromancer ~-7 ~ ~-4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #Wave PVE matches 51.. run execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~4 ~ ~0 run summon irons_spellbooks:pyromancer ~-7 ~ ~-4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #Wave PVE matches 51.. run execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~-4 ~ ~0 run summon irons_spellbooks:pyromancer ~-7 ~ ~-4 {Tags:["PVEEnemy","RandomEventMob"],PersistenceRequired:1b}
execute if score #Wave PVE matches 51.. run execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon irons_spellbooks:pyromancer ~0 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
execute if score #Wave PVE matches 51.. run execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~4 run summon irons_spellbooks:pyromancer ~0 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
execute if score #Wave PVE matches 51.. run execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~0 ~ ~-4 run summon irons_spellbooks:pyromancer ~0 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
execute if score #Wave PVE matches 51.. run execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] positioned ~2 ~ ~2 run summon irons_spellbooks:pyromancer ~0 ~ ~0 {Tags:["PVEEnemy","RandomEventMob","PVERanged"],PersistenceRequired:1b}
execute if score #Wave PVE matches 51.. run effect give @e[tag=PVEEnemy] minecraft:fire_resistance 20 0 false
execute if score #Wave PVE matches 51.. run effect give @e[team=Defender] minecraft:fire_resistance 20 0 false
execute if score #Wave PVE matches 51.. run playsound minecraft:entity.blaze.death master @a ~ ~ ~ 10000 0.45
execute if score #Wave PVE matches 51.. run function rb:pve/waves/boost_dragons
execute if score #Wave PVE matches 51.. run function rb:pve/events/tag_event_mobs
