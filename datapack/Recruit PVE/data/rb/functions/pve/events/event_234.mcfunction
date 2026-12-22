title @a times 5 90 25
title @a title {"text":"MUTANT EXPERIMENT","color":"dark_purple","bold":true}
title @a subtitle {"text":"The newer mutant strain enters with careful caps.","color":"gray"}
tellraw @a [{"text":"[Random Event] ","color":"gold","bold":true},{"text":"MUTANT EXPERIMENT","color":"dark_purple","bold":true},{"text":" - The Mutant Mobs are joining the wave.","color":"gray"}]
execute as @a at @s run playsound minecraft:entity.wither.ambient master @s ~ ~ ~ 1.4 0.8
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run function rb:pve/waves/pool_themutantmobs_mid
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run function rb:pve/waves/pool_themutantmobs_mid
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run function rb:pve/waves/pool_themutantmobs_mid
execute at @e[type=armor_stand,tag=PVEEnemySpawn,sort=random,limit=1] run function rb:pve/waves/pool_themutantmobs_mid
execute if score #Wave PVE matches 51.. if predicate rb:chance_10 run function rb:pve/waves/pool_themutantmobs_heavy
execute if score #Wave PVE matches 81.. if predicate rb:chance_3 run function rb:pve/waves/pool_themutantmobs_rare
function rb:pve/events/tag_event_mobs
