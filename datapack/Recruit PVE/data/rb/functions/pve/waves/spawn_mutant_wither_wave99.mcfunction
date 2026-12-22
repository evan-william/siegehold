execute at @e[type=armor_stand,tag=PVEEnemySpawnC,sort=random,limit=1] run summon themutantmobsmod:mutant_wither ~ ~4 ~ {Tags:["PVEEnemy","PVEFlying","PVEBoss","PVELord","PVERare","PVEMutantMore","PVEWave99MutantWither"],CustomName:'{"text":"Mutant Wither","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
tellraw @a [{"text":"[WAVE 99] ","color":"dark_red","bold":true},{"text":"The Mutant Wither has entered the siege.","color":"light_purple","bold":true}]
playsound minecraft:entity.wither.spawn master @a ~ ~ ~ 10000 0.65
