summon armor_stand ~ ~ ~ {Tags:["PVEFlankerExtraSpawn"],Invisible:1b,Marker:1b,NoGravity:1b,CustomName:'{"text":"Flanker Spawn Extra","color":"dark_red","bold":true}',CustomNameVisible:1b}
tellraw @a[distance=..24] [{"text":"[Siege PVE] ","color":"gold","bold":true},{"text":"Flanker Spawn Extra placed. Optional wave 5+ ambush point: +6 direct-to-King flankers per marker.","color":"red"}]
kill @s
