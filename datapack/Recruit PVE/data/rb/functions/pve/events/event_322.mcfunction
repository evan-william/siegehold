title @a times 5 60 15
title @a title {"text":"CATACLYSM VANGUARD","color":"dark_red","bold":true}
title @a subtitle {"text":"Cataclysm soldiers and constructs answer the warhorn.","color":"gold"}
tellraw @a [{"text":"[Reference Event] ","color":"gold","bold":true},{"text":"CATACLYSM VANGUARD","color":"dark_red","bold":true},{"text":" - Cataclysm soldiers and constructs answer the warhorn.","color":"gray"}]
playsound minecraft:entity.wither.ambient master @a ~ ~ ~ 10000 0.75
function rb:pve/waves/pool_cataclysm_core_common
function rb:pve/waves/pool_cataclysm_core_common
function rb:pve/waves/pool_cataclysm_core_common
function rb:pve/waves/pool_cataclysm_core_common
function rb:pve/waves/pool_cataclysm_core_common
function rb:pve/waves/pool_cataclysm_core_common
function rb:pve/waves/pool_cataclysm_core_heavy
execute if score #Wave PVE matches 76.. if predicate rb:chance_20 run function rb:pve/waves/pool_cataclysm_core_rare
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
