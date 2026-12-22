execute at @s run playsound minecraft:entity.shulker.shoot master @a[distance=..48] ~ ~ ~ 1.0 1.25
execute at @s run playsound minecraft:block.amethyst_block.chime master @a[distance=..48] ~ ~ ~ 1.0 1.55
execute at @s run particle minecraft:happy_villager ~ ~1.4 ~ 0.8 0.8 0.8 0.03 35 force
execute at @s run particle minecraft:totem_of_undying ~ ~1.5 ~ 0.7 0.7 0.7 0.04 20 force
execute if entity @s[tag=PVEEmeraldGeneratorLv1] at @s run summon item ~ ~1.3 ~ {Item:{id:"minecraft:emerald",Count:1b},PickupDelay:10s,Motion:[0.0d,0.18d,0.0d]}
execute if entity @s[tag=PVEEmeraldGeneratorLv2] at @s run summon item ~ ~1.5 ~ {Item:{id:"minecraft:emerald",Count:1b},PickupDelay:10s,Motion:[0.0d,0.2d,0.0d]}
execute if entity @s[tag=PVEEmeraldGeneratorLv3] at @s run summon item ~ ~1.7 ~ {Item:{id:"minecraft:emerald",Count:2b},PickupDelay:10s,Motion:[0.0d,0.22d,0.0d]}
scoreboard players set @s Cooldown 0
