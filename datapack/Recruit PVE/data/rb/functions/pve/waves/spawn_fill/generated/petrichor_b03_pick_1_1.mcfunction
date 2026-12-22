execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run summon minecraft:phantom ~ ~ ~ {Tags:["PVEEnemy","PVEMelee","PVEPetrichor","PVEReferenceNew","PVENeedsAngerTarget"],CustomName:'{"text":"Haunt","color":"gray"}',CustomNameVisible:0b,PersistenceRequired:1b,AngerTime:800}
function rb:pve/waves/spawn_fill/prepare_haunt
