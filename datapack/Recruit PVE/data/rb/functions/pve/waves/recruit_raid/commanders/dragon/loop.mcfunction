execute if score #DragonBarrageCD PVE matches 1.. run scoreboard players remove #DragonBarrageCD PVE 1
execute if score #DragonDashCD PVE matches 1.. run scoreboard players remove #DragonDashCD PVE 1
execute if score #DragonBuffCD PVE matches 1.. run scoreboard players remove #DragonBuffCD PVE 1
execute if score #DragonUltDelay PVE matches 1.. run scoreboard players remove #DragonUltDelay PVE 1
execute as @e[tag=PVEDragonMarshal,tag=!SECAllianceCommander,limit=1] at @s if score #DragonUltDelay PVE matches ..0 run function rb:pve/waves/recruit_raid/commanders/dragon/ultimate
execute as @e[tag=PVEDragonMarshal,tag=!SECAllianceCommander,limit=1] at @s if score #DragonDashCD PVE matches ..0 if entity @e[team=Defender,distance=..16] run function rb:pve/waves/recruit_raid/commanders/dragon/dash
execute as @e[tag=PVEDragonMarshal,tag=!SECAllianceCommander,limit=1] at @s if score #DragonBarrageCD PVE matches ..0 run function rb:pve/waves/recruit_raid/commanders/dragon/barrage_start
execute as @e[tag=PVEDragonMarshal,tag=!SECAllianceCommander,limit=1] at @s if score #DragonBuffCD PVE matches ..0 run function rb:pve/waves/recruit_raid/commanders/dragon/buff
