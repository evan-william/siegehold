execute at @e[tag=PVEFireWizardMage,scores={Cooldown=65..}] run scoreboard players set @e[tag=PVEEnemy,distance=0.1..28,limit=1,sort=nearest] PVE_MageTarget 5
execute as @e[tag=PVEFireWizardMage,scores={Cooldown=65..}] at @s if entity @e[tag=PVEEnemy,distance=0.1..28] run scoreboard players set @s Cooldown 0
execute at @e[scores={PVE_MageTarget=5}] run playsound minecraft:item.firecharge.use master @a[distance=..65] ~ ~ ~ 1.4 0.85
execute at @e[scores={PVE_MageTarget=5}] run particle minecraft:flame ~ ~1.4 ~ 0.5 0.5 0.5 0.06 22 normal
execute at @e[scores={PVE_MageTarget=5}] run function rb:pve/buildings/wizard_fire_explode
scoreboard players reset @e[scores={PVE_MageTarget=5}] PVE_MageTarget