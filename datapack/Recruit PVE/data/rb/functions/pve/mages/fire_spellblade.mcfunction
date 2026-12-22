effect give @e[tag=PVEFireSpellBladeMage] simplyswords:fire_vortex 2 0 true
execute at @e[tag=PVEFireSpellBladeMage,scores={Cooldown=95..}] run scoreboard players set @e[tag=PVEEnemy,distance=0.1..9,limit=4,sort=random] PVE_MageTarget 4
execute as @e[tag=PVEFireSpellBladeMage,scores={Cooldown=95..}] at @s if entity @e[tag=PVEEnemy,distance=0.1..9] run scoreboard players set @s Cooldown 0
execute at @e[scores={PVE_MageTarget=4}] run playsound minecraft:item.firecharge.use master @a[distance=..45] ~ ~ ~ 1.0 0.8
execute at @e[scores={PVE_MageTarget=4}] run particle minecraft:flame ~ ~1 ~ 0.45 0.45 0.45 0.08 24 normal
execute as @e[scores={PVE_MageTarget=4}] run data modify entity @s Fire set value 120s
execute at @e[scores={PVE_MageTarget=4}] run summon irons_spellbooks:fireball ~ ~3 ~ {Motion:[0.0,-2.0,0.0]}
execute as @e[scores={PVE_MageTarget=4}] run damage @s 4 minecraft:on_fire
scoreboard players reset @e[scores={PVE_MageTarget=4}] PVE_MageTarget