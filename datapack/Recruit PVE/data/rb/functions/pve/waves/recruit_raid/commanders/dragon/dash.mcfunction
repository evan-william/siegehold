scoreboard players set #DragonDashCD PVE 200
execute at @e[tag=PVEDragonMarshal,tag=!SECAllianceCommander,limit=1] run playsound minecraft:entity.ender_dragon.flap master @a ~ ~ ~ 10000 0.85
execute at @e[tag=PVEDragonMarshal,tag=!SECAllianceCommander,limit=1] run particle minecraft:dragon_breath ~ ~1 ~ 2 1 2 0.05 80 force @a
execute as @e[tag=PVEDragonMarshal,tag=!SECAllianceCommander,limit=1] at @s facing entity @e[team=Defender,distance=..16,sort=nearest,limit=1] eyes run tp @s ^ ^ ^6
execute at @e[tag=PVEDragonMarshal,tag=!SECAllianceCommander,limit=1] run particle minecraft:sweep_attack ~ ~1 ~ 2 1 2 0.2 30 force @a
execute at @e[tag=PVEDragonMarshal,tag=!SECAllianceCommander,limit=1] run playsound minecraft:entity.player.attack.sweep master @a ~ ~ ~ 10000 0.9
execute at @e[tag=PVEDragonMarshal,tag=!SECAllianceCommander,limit=1] as @e[team=Defender,distance=..5] run damage @s 10 minecraft:magic
execute at @e[tag=PVEDragonMarshal,tag=!SECAllianceCommander,limit=1] run effect give @e[team=Defender,distance=..5] minecraft:slowness 3 1 true
