team join Defender @s
effect give @s minecraft:invisibility 10 0 true
effect give @s minecraft:resistance 2 1 true
execute unless entity @s[tag=PVEXbowFire] unless entity @s[tag=PVEXbowIce] run attribute @s generic.max_health base set 240
execute if entity @s[tag=PVEXbowFire] run attribute @s generic.max_health base set 285
execute if entity @s[tag=PVEXbowIce] run attribute @s generic.max_health base set 285
execute if entity @s[tag=PVEXbowFresh] run data merge entity @s {Health:240f}
execute if entity @s[tag=PVEXbowFresh,tag=PVEXbowFire] run data merge entity @s {Health:285f}
execute if entity @s[tag=PVEXbowFresh,tag=PVEXbowIce] run data merge entity @s {Health:285f}
tag @s remove PVEXbowFresh
scoreboard players add @s Cooldown 1
tag @e[tag=PVEXbowTarget,distance=..65] remove PVEXbowTarget
execute at @s unless entity @e[tag=PVEXbowTarget,distance=..51] run tag @e[type=phantom,tag=!PVEDefender,distance=..51,limit=1,sort=nearest] add PVEXbowTarget
execute at @s unless entity @e[tag=PVEXbowTarget,distance=..51] run tag @e[type=iceandfire:fire_dragon,tag=!PVEDefender,distance=..51,limit=1,sort=nearest] add PVEXbowTarget
execute at @s unless entity @e[tag=PVEXbowTarget,distance=..51] run tag @e[type=iceandfire:ice_dragon,tag=!PVEDefender,distance=..51,limit=1,sort=nearest] add PVEXbowTarget
execute at @s unless entity @e[tag=PVEXbowTarget,distance=..51] run tag @e[type=iceandfire:lightning_dragon,tag=!PVEDefender,distance=..51,limit=1,sort=nearest] add PVEXbowTarget
execute at @s unless entity @e[tag=PVEXbowTarget,distance=..51] run tag @e[tag=PVEEnemy,tag=PVEFlying,distance=..51,limit=1,sort=nearest] add PVEXbowTarget
execute at @s unless entity @e[tag=PVEXbowTarget,distance=..51] run tag @e[tag=PVEEnemy,distance=..51,type=!item,type=!armor_stand,limit=1,sort=nearest] add PVEXbowTarget
execute at @e[tag=PVEXbowAnchor,distance=..10,limit=1,sort=nearest] if entity @e[tag=PVEXbowTarget,distance=..58,limit=1] facing entity @e[tag=PVEXbowTarget,distance=..58,limit=1,sort=nearest] eyes run tp @e[tag=PVEXbowVisual,distance=..4,limit=1,sort=nearest] ~ ~3.15 ~ ~ ~
execute if entity @e[tag=PVEXbowTarget,distance=..51,limit=1] run function rb:pve/buildings/xbow_laser
execute if score @s Cooldown matches 5.. if entity @e[tag=PVEXbowTarget,distance=..51,limit=1] run function rb:pve/buildings/xbow_shoot
execute if entity @s[nbt={HurtTime:10s}] run particle block oak_planks ~ ~1 ~ 0.8 0.8 0.8 0.09 45 normal
execute if entity @s[nbt={HurtTime:10s}] run playsound minecraft:block.wood.hit master @a[distance=..55] ~ ~ ~ 2 0.8
execute unless entity @e[tag=PVEXbowAnchor,distance=..10] run kill @s

