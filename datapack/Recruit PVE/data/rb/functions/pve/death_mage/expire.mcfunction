tellraw @a [{"selector":"@s","color":"dark_purple","bold":true},{"text":" was claimed by the ","color":"gray"},{"text":"Death Curse","color":"dark_purple","bold":true},{"text":".","color":"gray"}]
particle minecraft:soul ~ ~1.5 ~ 0.8 0.9 0.8 0.06 90 force
playsound minecraft:entity.wither.death master @a[distance=..90] ~ ~ ~ 0.7 1.25
kill @s