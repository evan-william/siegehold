effect give @e[tag=PVEEnemy] minecraft:glowing 30 0 true
tellraw @s [{"text":"[Siege PVE Debug] ","color":"gold","bold":true},{"text":"Enemy selector: ","color":"gray"},{"text":"@e[tag=PVEEnemy]","color":"red"},{"text":". Nearest enemy teleport check: ","color":"gray"},{"text":"/tp @s @e[tag=PVEEnemy,limit=1,sort=nearest]","color":"aqua"}]
