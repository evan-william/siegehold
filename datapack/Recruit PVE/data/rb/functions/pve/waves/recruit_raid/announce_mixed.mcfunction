title @a subtitle [{"text":"Recruit raid: ","color":"gray"},{"text":"Grand Coalition","color":"gold","bold":true},{"text":" - mixed banners pushing in","color":"gray"}]
tellraw @a [{"text":"[Recruit Raid] ","color":"gold","bold":true},{"text":"Grand Coalition","color":"red","bold":true},{"text":" is attacking this wave. Mixed recruit factions are pushing; raid cap is ","color":"gray"},{"score":{"name":"#RecruitRaidCap","objective":"PVE"},"color":"gold","bold":true},{"text":" recruits.","color":"gray"}]
execute as @a at @s run playsound minecraft:event.raid.horn master @s ~ ~ ~ 10000 0.75
