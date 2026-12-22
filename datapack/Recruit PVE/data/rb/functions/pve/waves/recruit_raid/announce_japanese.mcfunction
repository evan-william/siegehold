title @a subtitle [{"text":"Recruit raid: ","color":"gray"},{"text":"Samurai Dynasty","color":"gold","bold":true},{"text":" - banners at the gate","color":"gray"}]
tellraw @a [{"text":"[Recruit Raid] ","color":"gold","bold":true},{"text":"Samurai Dynasty","color":"red","bold":true},{"text":" is attacking this wave. Monsters are skipped; raid cap is ","color":"gray"},{"score":{"name":"#RecruitRaidCap","objective":"PVE"},"color":"gold","bold":true},{"text":" recruits.","color":"gray"}]
execute as @a at @s run playsound minecraft:event.raid.horn master @s ~ ~ ~ 10000 0.9
execute as @a at @s run playsound minecraft:block.note_block.hat master @s ~ ~ ~ 10000 0.8
