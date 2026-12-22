function rb:pve/hud
scoreboard players operation MaxWave PVE = #MaxWave PVE
scoreboard objectives setdisplay sidebar PVE
tellraw @s [{"text":"[Siege PVE] ","color":"gold","bold":true},{"text":"Showing SIEGE PVE sidebar.","color":"gray"}]
