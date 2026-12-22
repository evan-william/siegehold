summon armor_stand ~ ~ ~ {Tags:["PVEPortalCStart"],Invisible:1b,Marker:1b,NoGravity:1b,CustomName:'{"text":"Portal Connection C Start","color":"light_purple","bold":true}',CustomNameVisible:1b}
tellraw @a[distance=..24] [{"text":"[Siege PVE] ","color":"gold","bold":true},{"text":"Portal Connection C Start placed. Enemies within 4 blocks teleport to C End.","color":"light_purple"}]
kill @s
