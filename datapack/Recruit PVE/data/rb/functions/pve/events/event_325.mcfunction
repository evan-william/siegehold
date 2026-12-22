title @a times 5 60 15
title @a title {"text":"GRAND REFERENCE BREACH","color":"dark_red","bold":true}
title @a subtitle {"text":"Every new reference pack bleeds into one ugly push.","color":"gold"}
tellraw @a [{"text":"[Reference Event] ","color":"gold","bold":true},{"text":"GRAND REFERENCE BREACH","color":"dark_red","bold":true},{"text":" - Every new reference pack bleeds into one ugly push.","color":"gray"}]
playsound minecraft:entity.ender_dragon.growl master @a ~ ~ ~ 10000 0.75
function rb:pve/waves/pool_alexmobs_common
function rb:pve/waves/pool_alexcaves_common
function rb:pve/waves/pool_cataclysm_core_common
function rb:pve/waves/pool_cataclysm_spellbooks_common
function rb:pve/waves/pool_traveloptics_common
function rb:pve/waves/pool_alexmobs_common
function rb:pve/waves/pool_alexcaves_common
function rb:pve/waves/pool_cataclysm_core_common
function rb:pve/waves/pool_cataclysm_spellbooks_common
function rb:pve/waves/pool_traveloptics_common
function rb:pve/waves/recruit_raid/hexbound/unit_16
function rb:pve/waves/recruit_raid/hexbound/unit_16
execute if score #Wave PVE matches 61.. if predicate rb:chance_20 run function rb:pve/waves/pool_alexcaves_rare
execute if score #Wave PVE matches 76.. if predicate rb:chance_20 run function rb:pve/waves/pool_cataclysm_core_rare
execute if score #Wave PVE matches 71.. if predicate rb:chance_20 run function rb:pve/waves/pool_traveloptics_rare
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
