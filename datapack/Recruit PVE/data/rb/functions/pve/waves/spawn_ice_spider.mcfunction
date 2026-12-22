scoreboard players set #IceSpiderSpawned PVE 0
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] store success score #IceSpiderSpawned PVE run summon irons_spellbooks:ice_spider ~ ~ ~ {Tags:["PVEEnemy","PVEMelee","PVEIceSpider"],Team:"Attacker",PersistenceRequired:1b}
execute if score #IceSpiderSpawned PVE matches 0 at @e[type=armor_stand,tag=PVEEnemySpawnC,sort=random,limit=1] store success score #IceSpiderSpawned PVE run summon irons_spellbooks:ice_spider ~ ~ ~ {Tags:["PVEEnemy","PVEMelee","PVEIceSpider"],Team:"Attacker",PersistenceRequired:1b}
execute if score #IceSpiderSpawned PVE matches 1 run tellraw @a {"text":"[Rare Enemy] An Ice Spider has joined the wave.","color":"aqua"}
