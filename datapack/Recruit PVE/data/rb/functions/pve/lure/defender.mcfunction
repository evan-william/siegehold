summon minecraft:snowball ~ ~4 ~ {Tags:["PVELureSnowball"],Silent:1b,Motion:[0.0d,-3.0d,0.0d]}
data modify entity @e[type=snowball,tag=PVELureSnowball,tag=!PVELureSet,limit=1,sort=nearest] Owner set from entity @e[tag=PVEDefender,type=!player,type=!armor_stand,type=!pig,type=!sheep,type=!sniffer,limit=1,sort=nearest] UUID
tag @e[type=snowball,tag=PVELureSnowball,tag=!PVELureSet,limit=1,sort=nearest] add PVELureSet
tag @s add PVELured
