scoreboard players set #Alive PVE 0
scoreboard players set #Enemies PVE 0
scoreboard players set #TeamEmeralds PVE_Bank 0
scoreboard players set #EmeraldBlocks PVE_Bank 0
execute as @a[team=Defender,gamemode=!spectator] run scoreboard players add #Alive PVE 1
execute as @e[tag=PVEDefender] run scoreboard players add #Alive PVE 1
execute as @e[tag=PVEEnemy] run scoreboard players add #Enemies PVE 1
execute as @a[team=Defender] store result score @s PVE_Buy run clear @s minecraft:emerald 0
execute as @a[team=Defender] run scoreboard players operation #TeamEmeralds PVE_Bank += @s PVE_Buy
execute as @a[team=Defender] store result score @s PVE_Buy run clear @s minecraft:emerald_block 0
execute as @a[team=Defender] run scoreboard players operation #EmeraldBlocks PVE_Bank += @s PVE_Buy
scoreboard players operation #EmeraldBlocks PVE_Bank *= #Nine PVE
scoreboard players operation #TeamEmeralds PVE_Bank += #EmeraldBlocks PVE_Bank

execute if entity @e[tag=PVEKing] run scoreboard players set #KingStatus PVE 3
execute as @e[tag=PVEKing,limit=1] store result score #KingHealth PVE run data get entity @s Health
execute if score #KingHealth PVE matches ..30 run scoreboard players set #KingStatus PVE 1
execute if score #KingHealth PVE matches 31..70 run scoreboard players set #KingStatus PVE 2
execute unless entity @e[tag=PVEKing] run scoreboard players set #KingStatus PVE 0

scoreboard players operation Wave PVE = #Wave PVE
scoreboard players operation MaxWave PVE = #MaxWave PVE
scoreboard players operation GateHP PVE = Gate GateTracker
scoreboard players set SideGateHP PVE 0
execute if entity @e[tag=PVEEnemySpawnD] run scoreboard players operation SideGateHP PVE = SideGate GateTracker
scoreboard players operation Emeralds PVE = #TeamEmeralds PVE_Bank
scoreboard players operation Alive PVE = #Alive PVE
scoreboard players operation Enemies PVE = #Enemies PVE
scoreboard players operation NextWave PVE = #NextWave PVE
scoreboard players operation Threat PVE = #Threat PVE
scoreboard players operation King PVE = #KingStatus PVE
scoreboard players operation Difficulty PVE = #Difficulty PVE
scoreboard players operation EnemyCap PVE = #EnemyCap PVE
execute if score #RecruitRaidActive PVE matches 1 run scoreboard players operation RaidCap PVE = #RecruitRaidCap PVE
execute unless score #RecruitRaidActive PVE matches 1 run scoreboard players reset RaidCap PVE
scoreboard objectives setdisplay sidebar PVE
