scoreboard players add #AutoSellTimer PVE_Timer 1
execute if score #AutoSellTimer PVE_Timer matches 20.. run function rb:pve/autosell/loop
execute if score #AutoSellTimer PVE_Timer matches 20.. run scoreboard players set #AutoSellTimer PVE_Timer 0
