summon armor_stand ~ ~ ~ {Tags:["PVEPortalFStart"],Invisible:1b,Marker:1b,NoGravity:1b,CustomName:'{"text":"Portal Connection F Start","color":"light_purple","bold":true}',CustomNameVisible:1b}
tellraw @a[distance=..24] [{"text":"[Siege PVE] ","color":"gold","bold":true},{"text":"Portal Connection F Start placed. Enemies within 4 blocks teleport to F End.","color":"light_purple"}]
kill @s
