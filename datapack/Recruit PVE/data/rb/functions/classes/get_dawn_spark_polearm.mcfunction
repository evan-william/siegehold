function rb:classes/common/team
function rb:classes/kits/dawn_spark_polearm
tellraw @s [{"text":"[Class] ","color":"gold","bold":true},{"text":"Dawn Spark Polearm Kit Claimed!","color":"yellow"}]
tellraw @a [{"text":"[Class] ","color":"gold","bold":true},{"selector":"@s","color":"aqua"},{"text":" just got class Dawn Spark Polearm!","color":"yellow"}]
playsound minecraft:entity.player.levelup master @s ~ ~ ~ 1 1.2
title @s subtitle {"text":"Dawn Spark Polearm Kit Claimed!","color":"gold"}
function rb:classes/common/finish
