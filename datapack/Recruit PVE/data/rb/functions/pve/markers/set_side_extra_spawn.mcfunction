summon armor_stand ~ ~ ~ {Tags:["PVESideExtraSpawn"],Invisible:1b,Marker:1b,NoGravity:1b,CustomName:'{"text":"Side Extra Spawn","color":"aqua","bold":true}',CustomNameVisible:1b}
tellraw @a[distance=..24] [{"text":"[Siege PVE] ","color":"gold","bold":true},{"text":"Side Extra Spawn placed. Each marker adds +8 side enemies and +8 enemy cap.","color":"aqua"}]
kill @s
