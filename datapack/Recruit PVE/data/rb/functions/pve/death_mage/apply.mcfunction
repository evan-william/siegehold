tag @s add PVEDeathCursed
scoreboard players set @s PVE_DeathCurse 0
particle minecraft:soul ~ ~2 ~ 0.45 0.55 0.45 0.035 40 normal
playsound minecraft:entity.wither.spawn master @a[distance=..75] ~ ~ ~ 0.9 1.55
tellraw @a [{"selector":"@s","color":"dark_purple","bold":true},{"text":" has been marked by a ","color":"gray"},{"text":"Death Mage","color":"dark_purple","bold":true},{"text":". Three minutes remain.","color":"gray"}]
tag @s remove PVEDeathCurseNew