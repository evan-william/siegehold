# Exactly one side-lane unit per queue tick.
scoreboard players set #SidePick PVE 1
execute if predicate rb:chance_50 run scoreboard players add #SidePick PVE 1
execute if predicate rb:chance_50 run scoreboard players add #SidePick PVE 2
execute if predicate rb:chance_50 run scoreboard players add #SidePick PVE 4
execute if predicate rb:chance_50 run scoreboard players add #SidePick PVE 8
execute if predicate rb:chance_50 run scoreboard players add #SidePick PVE 16
execute if score #SidePick PVE matches 25.. run scoreboard players set #SidePick PVE 1
execute if score #Wave PVE matches ..9 if score #SidePick PVE matches 6.. run scoreboard players set #SidePick PVE 1
execute if score #Wave PVE matches 10..12 if score #SidePick PVE matches 11.. run scoreboard players set #SidePick PVE 2
execute if score #Wave PVE matches 13..17 if score #SidePick PVE matches 12.. run scoreboard players set #SidePick PVE 3
execute if score #Wave PVE matches 18..22 if score #SidePick PVE matches 13.. run scoreboard players set #SidePick PVE 4
execute if score #Wave PVE matches 23..27 if score #SidePick PVE matches 14.. run scoreboard players set #SidePick PVE 5
execute if score #Wave PVE matches 28..32 if score #SidePick PVE matches 15.. run scoreboard players set #SidePick PVE 6
execute if score #Wave PVE matches 33..37 if score #SidePick PVE matches 16.. run scoreboard players set #SidePick PVE 7
execute if score #SidePick PVE matches 1 run summon zombie ~ ~ ~ {Tags:["PVEEnemy","PVESideEnemy","PVEMelee"],CustomName:'{"text":"Side Rotten","color":"dark_green"}',CustomNameVisible:0b,PersistenceRequired:1b,CanPickUpLoot:0b,Attributes:[{Name:"generic.max_health",Base:22.0d},{Name:"generic.attack_damage",Base:3.0d},{Name:"generic.movement_speed",Base:0.23d}],Health:22f}
execute if score #SidePick PVE matches 2 run summon skeleton ~ ~ ~ {Tags:["PVEEnemy","PVESideEnemy","PVERanged"],CustomName:'{"text":"Side Archer","color":"gray"}',CustomNameVisible:0b,PersistenceRequired:1b,CanPickUpLoot:0b,HandItems:[{id:"minecraft:bow",Count:1b},{}],Health:20f}
execute if score #SidePick PVE matches 3 run summon husk ~ ~ ~ {Tags:["PVEEnemy","PVESideEnemy","PVEMelee"],CustomName:'{"text":"Side Husk","color":"yellow"}',CustomNameVisible:0b,PersistenceRequired:1b,CanPickUpLoot:0b,Health:24f}
execute if score #SidePick PVE matches 4 run summon spider ~ ~ ~ {Tags:["PVEEnemy","PVESideEnemy","PVEMelee"],CustomName:'{"text":"Side Spider","color":"dark_gray"}',CustomNameVisible:0b,PersistenceRequired:1b,Health:20f}
execute if score #SidePick PVE matches 5 run summon creeper ~ ~ ~ {Tags:["PVEEnemy","PVESideEnemy","PVEMelee"],CustomName:'{"text":"Side Creeper","color":"green"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #SidePick PVE matches 6 run summon undead_revamp2:thehunter ~ ~ ~ {Tags:["PVEEnemy","PVESideEnemy","PVERanged"],CustomName:'{"text":"Side Hunter","color":"gray"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #SidePick PVE matches 7 run summon undead_revamp2:therabidus ~ ~ ~ {Tags:["PVEEnemy","PVESideEnemy","PVEMelee"],CustomName:'{"text":"Side Rabidus","color":"dark_green"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #SidePick PVE matches 8 run summon undead_revamp2:thespitter ~ ~ ~ {Tags:["PVEEnemy","PVESideEnemy","PVERanged"],CustomName:'{"text":"Side Spitter","color":"green"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #SidePick PVE matches 9 run summon medievalcraftweapons:archer ~ ~ ~ {Tags:["PVEEnemy","PVESideEnemy","PVERanged"],CustomName:'{"text":"Side Medieval Archer","color":"red"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #SidePick PVE matches 10 run summon medievalcraftweapons:soldier ~ ~ ~ {Tags:["PVEEnemy","PVESideEnemy","PVEMelee"],CustomName:'{"text":"Side Soldier","color":"gold"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #SidePick PVE matches 11 run summon medievalcraftweapons:knight ~ ~ ~ {Tags:["PVEEnemy","PVESideEnemy","PVESiege"],CustomName:'{"text":"Side Knight","color":"gold"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #SidePick PVE matches 12 run summon medievalcraftweapons:hastati ~ ~ ~ {Tags:["PVEEnemy","PVESideEnemy","PVEMelee"],CustomName:'{"text":"Side Hastati","color":"gold"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #SidePick PVE matches 13 run summon medievalcraftweapons:hoplite ~ ~ ~ {Tags:["PVEEnemy","PVESideEnemy","PVEMelee"],CustomName:'{"text":"Side Hoplite","color":"gold"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #SidePick PVE matches 14 run summon medievalcraftweapons:viking_1 ~ ~ ~ {Tags:["PVEEnemy","PVESideEnemy","PVEMelee"],CustomName:'{"text":"Side Viking","color":"gold"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #SidePick PVE matches 15 run summon medievalcraftweapons:romancenturion ~ ~ ~ {Tags:["PVEEnemy","PVESideEnemy","PVESiege"],CustomName:'{"text":"Side Roman Centurion","color":"gold"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #SidePick PVE matches 16 run summon medievalcraftweapons:romanlegionary ~ ~ ~ {Tags:["PVEEnemy","PVESideEnemy","PVESiege"],CustomName:'{"text":"Side Roman Legionary","color":"gold"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #SidePick PVE matches 17 run summon illagerrevolutionmod:illager_scavenger ~ ~ ~ {Tags:["PVEEnemy","PVESideEnemy","PVEIllagerRevolution","PVEMelee"],CustomName:'{"text":"Side Scavenger","color":"gray"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #SidePick PVE matches 18 run summon illagerrevolutionmod:illager_miner ~ ~ ~ {Tags:["PVEEnemy","PVESideEnemy","PVEIllagerRevolution","PVEMelee"],CustomName:'{"text":"Side Miner","color":"gray"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #SidePick PVE matches 19 run summon savage_and_ravage:skeleton_villager ~ ~ ~ {Tags:["PVEEnemy","PVESideEnemy","PVESavageRavage","PVERanged"],CustomName:'{"text":"Side Skeleton Villager","color":"gray"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #SidePick PVE matches 20 run summon savage_and_ravage:creepie ~ ~ ~ {Tags:["PVEEnemy","PVESideEnemy","PVESavageRavage","PVEMelee"],CustomName:'{"text":"Side Creepie","color":"green"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #SidePick PVE matches 21 run summon specialmobs:firezombie ~ ~ ~ {Tags:["PVEEnemy","PVESideEnemy","PVESpecialMobs","PVEMelee"],CustomName:'{"text":"Side Fire Zombie","color":"gold"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #SidePick PVE matches 22 run summon specialmobs:hungryspider ~ ~ ~ {Tags:["PVEEnemy","PVESideEnemy","PVESpecialMobs","PVEMelee"],CustomName:'{"text":"Side Hungry Spider","color":"gray"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #SidePick PVE matches 23 run summon born_in_chaos_v1:decaying_zombie ~ ~ ~ {Tags:["PVEEnemy","PVESideEnemy","PVEMelee"],CustomName:'{"text":"Side Decaying Zombie","color":"dark_green"}',CustomNameVisible:0b,PersistenceRequired:1b}
execute if score #SidePick PVE matches 24 run summon takesapillage:skirmisher ~ ~ ~ {Tags:["PVEEnemy","PVESideEnemy","PVERanged"],CustomName:'{"text":"Side Skirmisher","color":"dark_red"}',CustomNameVisible:0b,PersistenceRequired:1b}
