title @a title {"text":"REFERENCE ONSLAUGHT","color":"red","bold":true}
tellraw @a [{"text":"[Random Event] ","color":"gold","bold":true},{"text":"New reference monsters reinforce every lane.","color":"red"}]
playsound minecraft:entity.warden.roar master @a ~ ~ ~ 10000 0.45
function rb:pve/waves/pool_thegraveyard_common
function rb:pve/waves/pool_takesapillage_all
function rb:pve/waves/pool_slayersbeasts_common
function rb:pve/waves/pool_specialmobs_common
execute if score #Wave PVE matches 38.. if predicate rb:chance_50 run function rb:pve/waves/pool_specialmobs_heavy