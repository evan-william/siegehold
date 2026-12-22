team join Defender @s
effect give @s minecraft:invisibility 10 0 true
effect give @s minecraft:resistance 2 1 true
execute if entity @s[tag=PVEWizardTowerLv1] run attribute @s generic.max_health base set 140
execute if entity @s[tag=PVEWizardTowerLv2] run attribute @s generic.max_health base set 200
execute if entity @s[tag=PVEWizardTowerLv3] run attribute @s generic.max_health base set 270
execute if entity @s[tag=PVEWizardTowerFresh,tag=PVEWizardTowerLv1] run data merge entity @s {Health:140f}
execute if entity @s[tag=PVEWizardTowerFresh,tag=PVEWizardTowerLv2] run data merge entity @s {Health:200f}
execute if entity @s[tag=PVEWizardTowerFresh,tag=PVEWizardTowerLv3] run data merge entity @s {Health:270f}
tag @s remove PVEWizardTowerFresh
effect give @e[tag=PVEWizardGuard,distance=..14] minecraft:slowness 2 255 true
effect give @e[tag=PVEWizardGuard,distance=..14] minecraft:fire_resistance 2 0 true
effect give @e[tag=PVEWizardGuard,distance=..14] minecraft:resistance 2 0 true
execute as @e[tag=PVEWizardGuard,distance=..14] at @s unless entity @e[tag=PVEWizardTowerAnchor,distance=..8] at @e[tag=PVEWizardTowerAnchor,limit=1,sort=nearest] run tp @s ~ ~5 ~
execute if entity @s[nbt={HurtTime:10s}] run particle block stone_bricks ~ ~1 ~ 0.8 0.8 0.8 0.09 45 normal
execute if entity @s[nbt={HurtTime:10s}] run playsound minecraft:block.stone.hit master @a ~ ~ ~ 2 0.8
execute unless entity @e[tag=PVEWizardTowerAnchor,distance=..8] run kill @s
