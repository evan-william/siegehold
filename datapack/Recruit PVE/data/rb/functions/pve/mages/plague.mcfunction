execute as @e[type=irons_spellbooks:poison_cloud] run scoreboard players add @s Cooldown 1
kill @e[type=irons_spellbooks:poison_cloud,scores={Cooldown=45..}]
execute at @e[tag=PVEPlagueMage,scores={Cooldown=150..}] run scoreboard players set @e[tag=PVEEnemy,distance=0.1..14,limit=5,sort=random] PVE_MageTarget 6
execute as @e[tag=PVEPlagueMage,scores={Cooldown=150..}] at @s if entity @e[tag=PVEEnemy,distance=0.1..14] run scoreboard players set @s Cooldown 0
execute at @e[scores={PVE_MageTarget=6}] run playsound minecraft:entity.evoker.prepare_attack master @a[distance=..55] ~ ~ ~ 1.0 0.78
execute at @e[scores={PVE_MageTarget=6}] run particle minecraft:sneeze ~ ~1 ~ 0.5 0.5 0.5 0.09 18 normal
execute at @e[scores={PVE_MageTarget=6}] run summon irons_spellbooks:poison_cloud ~ ~ ~
effect give @e[scores={PVE_MageTarget=6}] minecraft:poison 7 1 true
effect give @e[scores={PVE_MageTarget=6}] minecraft:weakness 7 0 true
scoreboard players reset @e[scores={PVE_MageTarget=6}] PVE_MageTarget