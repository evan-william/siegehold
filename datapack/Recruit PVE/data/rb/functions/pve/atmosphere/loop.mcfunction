scoreboard players add #AtmosphereTimer PVE_Timer 1
scoreboard players add #FearTimer PVE_Timer 1
execute if score #AtmosphereTimer PVE_Timer matches 80.. run function rb:pve/atmosphere/pulse
execute if score #FearTimer PVE_Timer matches 240.. run function rb:pve/atmosphere/fear_check
execute if score #AtmosphereTimer PVE_Timer matches 80.. run scoreboard players set #AtmosphereTimer PVE_Timer 0
execute if score #FearTimer PVE_Timer matches 240.. run scoreboard players set #FearTimer PVE_Timer 0
