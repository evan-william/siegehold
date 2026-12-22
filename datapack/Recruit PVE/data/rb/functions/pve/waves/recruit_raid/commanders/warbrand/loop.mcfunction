effect give @e[tag=PVEWarbrandCommander,tag=!SECAllianceCommander] minecraft:strength 4 1 true
effect give @e[tag=PVEWarbrandCommander,tag=!SECAllianceCommander] minecraft:slowness 4 0 true
execute if score #WarbrandBackupCD PVE matches 1.. run scoreboard players remove #WarbrandBackupCD PVE 1
execute if score #WarbrandBarrageCD PVE matches 1.. run scoreboard players remove #WarbrandBarrageCD PVE 1
execute if score #WarbrandUltCD PVE matches 1.. run scoreboard players remove #WarbrandUltCD PVE 1
kill @e[type=arrow,tag=PVEWarbrandArrow,nbt={inGround:1b}]
kill @e[type=arrow,tag=PVEWarbrandQuakeArrow,nbt={inGround:1b}]
execute as @e[tag=PVEWarbrandCommander,tag=!SECAllianceCommander,limit=1] at @s if score #WarbrandUltActive PVE matches 0 if score #WarbrandUltCD PVE matches ..0 if entity @e[team=Defender,distance=..20] run function rb:pve/waves/recruit_raid/commanders/warbrand/ultimate_start
execute as @e[tag=PVEWarbrandCommander,tag=!SECAllianceCommander,limit=1] at @s if score #WarbrandUltActive PVE matches 0 if score #WarbrandBarrageCD PVE matches ..0 if entity @a[team=Defender] run function rb:pve/waves/recruit_raid/commanders/warbrand/barrage_start
execute as @e[tag=PVEWarbrandCommander,tag=!SECAllianceCommander,limit=1] at @s if score #WarbrandUltActive PVE matches 0 if score #WarbrandBackupActive PVE matches 0 if score #WarbrandBackupCD PVE matches ..0 run function rb:pve/waves/recruit_raid/commanders/warbrand/backup
