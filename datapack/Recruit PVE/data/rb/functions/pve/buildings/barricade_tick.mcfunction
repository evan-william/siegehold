team join Defender @s
effect give @s minecraft:resistance 2 0 true
attribute @s generic.max_health base set 150
execute if entity @s[tag=!PVEBarricadeActive] run data merge entity @s {Health:150f}
tag @s add PVEBarricadeActive
execute if entity @s[tag=PVESpikedBarricade] at @s as @e[tag=PVEEnemy,distance=..2,limit=4,sort=nearest] run damage @s 3 minecraft:thorns
execute if entity @s[nbt={HurtTime:10s}] run particle block spruce_planks ~ ~1 ~ 0.5 0.5 0.5 0.1 18 normal
execute if entity @s[nbt={HurtTime:10s}] run playsound minecraft:entity.zombie.attack_wooden_door master @a[distance=..50] ~ ~ ~ 1.5 1.2
