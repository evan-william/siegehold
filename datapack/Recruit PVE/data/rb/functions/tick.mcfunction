execute as @a unless score @s RB_SeenLeave matches 0.. run function rb:welcome
execute as @a if score @s RB_Left > @s RB_SeenLeave run function rb:welcome

effect give @a[gamemode=creative] minecraft:night_vision 20 0 true
effect give @a[gamemode=spectator] minecraft:night_vision 20 0 true
effect clear @a[gamemode=survival] minecraft:night_vision

# PVE scoreboard switcher / refresher, same idea as Siege PVP tick.
scoreboard players add #PVEHudTimer PVE_Timer 1
scoreboard players add #PVEHudPulse PVE_Timer 1
function rb:pve/loop
function rb:classes/class_buff_loop
execute if score #PVEHudPulse PVE_Timer matches 10.. run function rb:pve/hud
execute if score #PVEHudPulse PVE_Timer matches 10.. run scoreboard players set #PVEHudPulse PVE_Timer 0
scoreboard objectives setdisplay sidebar PVE
execute if score #PVEHudTimer PVE_Timer matches 100.. run scoreboard objectives setdisplay sidebar PVE
execute if score #PVEHudTimer PVE_Timer matches 100.. run scoreboard players set #PVEHudTimer PVE_Timer 0
