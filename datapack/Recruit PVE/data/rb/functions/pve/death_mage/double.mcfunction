tellraw @a [{"selector":"@s","color":"dark_purple","bold":true},{"text":" was cursed twice by the ","color":"gray"},{"text":"Death Mages","color":"dark_purple","bold":true},{"text":" and collapsed instantly.","color":"gray"}]
particle minecraft:soul_fire_flame ~ ~1.5 ~ 0.7 0.8 0.7 0.08 80 force
playsound minecraft:entity.wither.death master @a[distance=..90] ~ ~ ~ 0.8 1.6
kill @s