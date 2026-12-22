tellraw @p[distance=..8,limit=1] {"text":"Another Arcane Battery is active within 40 blocks.","color":"red","bold":true}
playsound minecraft:block.beacon.deactivate master @p[distance=..8,limit=1] ~ ~ ~ 1 0.7
kill @s
