title @a title {"text":"SPECIAL HORDE","color":"gray","bold":true}
tellraw @a [{"text":"[Random Event] ","color":"gold","bold":true},{"text":"Special Mobs variants break into the wave mix.","color":"gray"}]
playsound minecraft:entity.evoker.prepare_attack master @a ~ ~ ~ 10000 0.75
function rb:pve/waves/pool_specialmobs_common
execute if score #Wave PVE matches 15.. run function rb:pve/waves/pool_specialmobs_mid
execute if score #Wave PVE matches 28.. if predicate rb:chance_50 run function rb:pve/waves/pool_specialmobs_flying
execute if score #Wave PVE matches 46.. if predicate rb:chance_30 run function rb:pve/waves/pool_specialmobs_heavy