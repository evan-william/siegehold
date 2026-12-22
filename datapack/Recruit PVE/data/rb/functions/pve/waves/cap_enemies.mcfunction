# Cap calculation only. Wave generation consumes this as a spawn budget; it never trims live mobs.
function rb:pve/waves/cap_enemies_final_table
execute if score #SEC_TotalWar PVE matches 1.. run scoreboard players operation #MainEnemyCap PVE *= #Two PVE
execute if score #SEC_TotalWar PVE matches 1.. run scoreboard players operation #SideEnemyCap PVE *= #Two PVE
scoreboard players operation #SideBaseEnemyCap PVE = #SideEnemyCap PVE
function rb:pve/waves/apply_side_extra_cap
# If this map has no Side D anchor, transfer only the base side budget to main lane.
# Explicit side-extra markers keep their own budget and spawn path.
execute unless entity @e[type=armor_stand,tag=PVEEnemySpawnD,limit=1] run scoreboard players operation #MainEnemyCap PVE += #SideBaseEnemyCap PVE
execute unless entity @e[type=armor_stand,tag=PVEEnemySpawnD,limit=1] run scoreboard players operation #SideEnemyCap PVE -= #SideBaseEnemyCap PVE
execute if score #SEC_WaveCapBonus PVE matches 1.. run scoreboard players operation #MainEnemyCap PVE += #SEC_WaveCapBonus PVE
scoreboard players operation #EnemyCap PVE = #MainEnemyCap PVE
scoreboard players operation #EnemyCap PVE += #SideEnemyCap PVE
scoreboard players operation EnemyCap PVE = #EnemyCap PVE
function rb:pve/waves/limit_wroughtnauts
execute store result score #MainEnemyCount PVE run execute if entity @e[tag=PVEEnemy,tag=!PVERaidExtraBudget,tag=!SECOldWave,tag=!PVESideEnemy]
execute store result score #SideEnemyCount PVE run execute if entity @e[tag=PVEEnemy,tag=!PVERaidExtraBudget,tag=!SECOldWave,tag=PVESideEnemy]
execute store result score #EnemyCount PVE run execute if entity @e[tag=PVEEnemy,tag=!SECOldWave]
