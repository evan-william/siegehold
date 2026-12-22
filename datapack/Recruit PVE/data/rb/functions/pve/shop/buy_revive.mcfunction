scoreboard players set #ReviveFound PVE 0
tag @a[team=Defender,tag=PVEDead,limit=1,sort=random] add PVEReviveTarget
execute if entity @a[tag=PVEReviveTarget] run scoreboard players set #ReviveFound PVE 1
execute if score #ReviveFound PVE matches 1 as @p[team=Defender,distance=..7,limit=1] run scoreboard players add @s PVE_Revives 1
execute if score #ReviveFound PVE matches 1 as @p[team=Defender,distance=..7,limit=1] run scoreboard players add @s PVE_EmeraldSpent 250
execute if score #ReviveFound PVE matches 1 run tellraw @a [{"text":"[Revive Merchant] ","color":"dark_purple","bold":true},{"selector":"@p[team=Defender,distance=..7,limit=1]","color":"aqua","bold":true},{"text":" paid 250 emerald value for a revive.","color":"gray"}]
execute if score #ReviveFound PVE matches 1 as @a[tag=PVEReviveTarget] run function rb:pve/players/revived
execute if score #ReviveFound PVE matches 0 run tellraw @a [{"text":"[Revive Merchant] ","color":"dark_purple","bold":true},{"text":"No dead defender is available to revive.","color":"gray"}]
kill @s
