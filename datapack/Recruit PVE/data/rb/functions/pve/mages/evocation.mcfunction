execute at @e[tag=PVEEvocationMage,scores={Cooldown=90..}] run scoreboard players set @e[tag=PVEEnemy,distance=0.1..28,type=!item,type=!armor_stand,limit=5,sort=random] PVE_MageTarget 3
execute as @e[tag=PVEEvocationMage,scores={Cooldown=90..}] at @s if entity @e[tag=PVEEnemy,distance=0.1..28,type=!item,type=!armor_stand] run scoreboard players set @s Cooldown 0
execute at @e[scores={PVE_MageTarget=3}] run summon minecraft:evoker_fangs ~ ~ ~
execute at @e[scores={PVE_MageTarget=3}] run summon minecraft:evoker_fangs ~1 ~ ~
execute at @e[scores={PVE_MageTarget=3}] run summon minecraft:evoker_fangs ~-1 ~ ~
execute at @e[scores={PVE_MageTarget=3}] run particle minecraft:witch ~ ~1 ~ 0.6 0.6 0.6 0.08 24 normal
execute at @e[scores={PVE_MageTarget=3}] run playsound minecraft:entity.evoker.cast_spell master @a[distance=..65] ~ ~ ~ 1.4 0.9
execute as @e[scores={PVE_MageTarget=3}] run damage @s 7 minecraft:magic
scoreboard players reset @e[scores={PVE_MageTarget=3}] PVE_MageTarget