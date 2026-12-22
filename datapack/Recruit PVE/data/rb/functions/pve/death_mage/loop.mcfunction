execute at @e[tag=PVEDeathMage,scores={PVE_DeathMage=6000..}] run tag @e[tag=PVEEnemy,distance=0.1..34,type=!item,type=!armor_stand,limit=1,sort=random] add PVEDeathCurseNew
execute as @e[tag=PVEDeathMage,scores={PVE_DeathMage=6000..}] if entity @e[tag=PVEDeathCurseNew] run scoreboard players set @s PVE_DeathMage 0
execute as @e[tag=PVEDeathMage,scores={PVE_DeathMage=0}] at @s run playsound minecraft:entity.evoker.prepare_wololo master @a[distance=..70] ~ ~ ~ 1.4 0.52
execute as @e[tag=PVEDeathCurseNew,tag=PVEDeathCursed] run function rb:pve/death_mage/double
execute as @e[tag=PVEDeathCurseNew,tag=!PVEDeathCursed] run function rb:pve/death_mage/apply