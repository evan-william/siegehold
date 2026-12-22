execute at @e[tag=PVEFrostMage,scores={Cooldown=85..}] run scoreboard players set @e[tag=PVEEnemy,distance=0.1..30,type=!item,type=!armor_stand,limit=3,sort=nearest] PVE_MageTarget 2
execute as @e[tag=PVEFrostMage,scores={Cooldown=85..}] at @s if entity @e[tag=PVEEnemy,distance=0.1..30,type=!item,type=!armor_stand] run scoreboard players set @s Cooldown 0
execute at @e[scores={PVE_MageTarget=2}] run playsound minecraft:entity.player.hurt_freeze master @a[distance=..65] ~ ~ ~ 1.2 0.8
execute at @e[scores={PVE_MageTarget=2}] run particle minecraft:snowflake ~ ~1 ~ 0.55 0.9 0.55 0.04 42 normal
execute at @e[scores={PVE_MageTarget=2}] run summon archers_paradox:frost_arrow ~ ~3 ~ {Motion:[0.0,-2.0,0.0]}
execute at @e[scores={PVE_MageTarget=2}] run summon irons_spellbooks:ice_spike ~ ~ ~
effect give @e[scores={PVE_MageTarget=2}] minecraft:slowness 5 2 true
execute as @e[scores={PVE_MageTarget=2}] run damage @s 6 minecraft:freeze
scoreboard players reset @e[scores={PVE_MageTarget=2}] PVE_MageTarget