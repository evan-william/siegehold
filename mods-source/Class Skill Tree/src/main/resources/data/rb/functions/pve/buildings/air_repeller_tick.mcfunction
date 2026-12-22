team join Defender @s
execute at @e[tag=PVEAirRepellerAnchor,distance=..8,limit=1,sort=nearest] run tp @s ~ ~1 ~
execute at @e[tag=PVEAirRepellerAnchor,distance=..8,limit=1,sort=nearest] run tag @e[tag=PVEAirRepellerCore,distance=..8] remove PVEAirRepellerCoreKeep
execute at @e[tag=PVEAirRepellerAnchor,distance=..8,limit=1,sort=nearest] run tag @e[tag=PVEAirRepellerCore,distance=..8,limit=1,sort=nearest] add PVEAirRepellerCoreKeep
execute at @e[tag=PVEAirRepellerAnchor,distance=..8,limit=1,sort=nearest] run kill @e[tag=PVEAirRepellerCore,tag=!PVEAirRepellerCoreKeep,distance=..8]
execute at @e[tag=PVEAirRepellerAnchor,distance=..8,limit=1,sort=nearest] unless entity @e[tag=PVEAirRepellerCore,distance=..8] run summon armor_stand ~ ~5 ~ {Marker:1b,Invisible:1b,Tags:["PVEAirRepellerCore"]}
effect give @s minecraft:invisibility 10 0 true
effect give @s minecraft:resistance 2 1 true
scoreboard players add @s Cooldown 1
attribute @s generic.max_health base set 55
execute if entity @s[tag=PVEAirRepellerFresh] run data merge entity @s {Health:55f}
tag @s remove PVEAirRepellerFresh
execute if entity @s[nbt={HurtTime:10s}] run particle minecraft:block minecraft:polished_blackstone_bricks ~ ~1.2 ~ 0.7 0.7 0.7 0.04 20 force
execute if entity @s[nbt={HurtTime:10s}] run playsound minecraft:block.chain.hit master @a[distance=..40] ~ ~ ~ 0.8 0.75
execute if score @s Cooldown matches 10.. at @e[tag=PVEAirRepellerCore,distance=..8,limit=1,sort=nearest] run particle minecraft:cloud ~ ~0.1 ~ 1.2 0.2 1.2 0.01 5 force
execute if score @s Cooldown matches 10.. at @e[tag=PVEAirRepellerCore,distance=..8,limit=1,sort=nearest] run particle minecraft:end_rod ~ ~0.3 ~ 0.9 0.5 0.9 0.01 5 force
execute if score @s Cooldown matches 20.. run function rb:pve/buildings/air_repeller_pull
execute if score @s Cooldown matches 20.. run scoreboard players set @s Cooldown 0
execute unless entity @e[tag=PVEAirRepellerAnchor,distance=..8] run kill @s
