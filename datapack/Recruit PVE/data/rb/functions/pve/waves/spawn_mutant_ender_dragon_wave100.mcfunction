execute at @e[type=armor_stand,tag=PVEEnemySpawnC,sort=random,limit=1] run summon themutantmobsmod:mutantenderdragon ~ ~10 ~ {Tags:["PVEEnemy","PVEFlying","PVEBoss","PVELord","PVERare","PVEMutantMore","PVEWave100MutantEnderDragon"],CustomName:'{"text":"Mutant Ender Dragon","color":"dark_purple","bold":true}',CustomNameVisible:1b,PersistenceRequired:1b}
tellraw @a [{"text":"[FINAL WAVE] ","color":"dark_red","bold":true},{"text":"The Mutant Ender Dragon descends.","color":"light_purple","bold":true}]
playsound minecraft:entity.ender_dragon.growl master @a ~ ~ ~ 10000 0.55
