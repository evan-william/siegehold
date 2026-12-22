summon armor_stand ~ ~ ~ {Tags:["PVEPortalKStart"],Invisible:1b,Marker:1b,NoGravity:1b,CustomName:'{"text":"Portal Connection K Start","color":"light_purple","bold":true}',CustomNameVisible:1b}
tellraw @a[distance=..24] [{"text":"[Siege PVE] ","color":"gold","bold":true},{"text":"Portal Connection K Start placed. Enemies within 4 blocks teleport to K End.","color":"light_purple"}]
kill @s
