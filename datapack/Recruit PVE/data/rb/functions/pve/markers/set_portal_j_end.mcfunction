summon armor_stand ~ ~ ~ {Tags:["PVEPortalJEnd"],Invisible:1b,Marker:1b,NoGravity:1b,CustomName:'{"text":"Portal Connection J End","color":"dark_purple","bold":true}',CustomNameVisible:1b}
tellraw @a[distance=..24] [{"text":"[Siege PVE] ","color":"gold","bold":true},{"text":"Portal Connection J End placed.","color":"dark_purple"}]
kill @s
