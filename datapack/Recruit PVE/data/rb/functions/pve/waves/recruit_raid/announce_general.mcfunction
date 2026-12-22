title @a subtitle [{"text":"Recruit raid: ","color":"gray"},{"text":"General Warband","color":"gold","bold":true},{"text":" - mercenary line forming","color":"gray"}]
tellraw @a [{"text":"[Recruit Raid] ","color":"gold","bold":true},{"text":"General Warband","color":"red","bold":true},{"text":" is attacking this wave. Monsters are skipped; raid cap is ","color":"gray"},{"score":{"name":"#RecruitRaidCap","objective":"PVE"},"color":"gold","bold":true},{"text":" recruits.","color":"gray"}]
execute as @a at @s run playsound minecraft:event.raid.horn master @s ~ ~ ~ 10000 0.7
