team join Defender @s
execute at @e[tag=PVEItemCollectorAnchor,distance=..8,limit=1,sort=nearest] run tp @s ~ ~1 ~
execute at @e[tag=PVEItemCollectorAnchor,distance=..8,limit=1,sort=nearest] unless entity @e[tag=PVEItemCollectorTube,distance=..2] run summon armor_stand ~ ~ ~ {Marker:1b,Invisible:1b,Tags:["PVEItemCollectorTube"]}
effect give @s minecraft:invisibility 10 0 true
effect give @s minecraft:resistance 2 1 true
scoreboard players add @s Cooldown 1
attribute @s generic.max_health base set 70
execute if entity @s[tag=PVEItemCollectorFresh] run data merge entity @s {Health:70f}
tag @s remove PVEItemCollectorFresh
execute if entity @s[nbt={HurtTime:10s}] run particle minecraft:block minecraft:stone_bricks ~ ~0.7 ~ 0.7 0.7 0.7 0.04 20 force
execute if entity @s[nbt={HurtTime:10s}] run playsound minecraft:block.hopper.place master @a[distance=..40] ~ ~ ~ 0.8 0.8
execute if score @s Cooldown matches 10.. run particle minecraft:composter ~ ~1 ~ 1.5 0.6 1.5 0.02 18 force
execute if score @s Cooldown matches 10.. run function rb:pve/buildings/item_collector_collect
execute if score @s Cooldown matches 10.. run scoreboard players set @s Cooldown 0
execute unless entity @e[tag=PVEItemCollectorAnchor,distance=..8] run kill @s
