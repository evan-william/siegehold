tag @e[tag=RandomEventMob,tag=PVEAllyEvent] remove PVEEnemy
tag @e[tag=RandomEventMob,tag=PVEDefender] remove PVEEnemy
team join Defender @e[tag=RandomEventMob,tag=PVEAllyEvent]
team join Defender @e[tag=RandomEventMob,tag=PVEDefender]
tag @e[tag=RandomEventMob,tag=!PVEAllyEvent,tag=!PVEDefender,type=!minecraft:item,type=!minecraft:armor_stand,type=!minecraft:area_effect_cloud,type=!minecraft:arrow,type=!minecraft:evoker_fangs,type=!minecraft:fireball,type=!minecraft:snowball,type=!minecraft:wither_skull] add PVEEnemy
tag @e[tag=RandomEventMob,tag=PVEEnemy] add PVESiege
team join Attacker @e[tag=RandomEventMob,tag=PVEEnemy,tag=!PVEAllyEvent,tag=!PVEDefender]
tag @e[tag=RandomEventMob,type=minecraft:armor_stand] remove PVEEnemy
tag @e[tag=RandomEventMob,type=minecraft:area_effect_cloud] remove PVEEnemy
tag @e[tag=RandomEventMob,type=minecraft:arrow] remove PVEEnemy
tag @e[tag=RandomEventMob,type=minecraft:evoker_fangs] remove PVEEnemy
tag @e[tag=RandomEventMob,type=minecraft:fireball] remove PVEEnemy
tag @e[tag=RandomEventMob,type=minecraft:snowball] remove PVEEnemy
tag @e[tag=RandomEventMob,type=minecraft:wither_skull] remove PVEEnemy
tag @e[tag=RandomEventMob,type=iceandfire:hydra_breath] remove PVEEnemy
tag @e[tag=RandomEventMob,type=irons_spellbooks:poison_cloud] remove PVEEnemy
execute as @e[tag=RandomEventMob,tag=PVEEnemy,tag=!PVEAllyEvent,tag=!PVEDefender] run data merge entity @s {PersistenceRequired:1b}
