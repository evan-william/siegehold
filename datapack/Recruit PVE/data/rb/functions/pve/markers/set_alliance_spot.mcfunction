kill @e[type=armor_stand,tag=PVEAllianceSpot]
summon armor_stand ~ ~ ~ {Tags:["PVEAllianceSpot"],Invisible:1b,Marker:1b,NoGravity:1b,Invulnerable:1b,PersistenceRequired:1b,CustomName:'{"text":"Alliance Spot","color":"green","bold":true}',CustomNameVisible:1b}
particle minecraft:happy_villager ~ ~1 ~ 0.7 1.0 0.7 0.04 45 normal
playsound minecraft:block.beacon.activate master @a ~ ~ ~ 1.2 1.15
tellraw @a [{"text":"[Siege PVE] ","color":"gold","bold":true},{"text":"Alliance Spot set. Allied reinforcements and their structures will deploy here.","color":"green"}]
kill @s
