title @a times 5 60 15
title @a title {"text":"SUMMONED LEGION","color":"dark_red","bold":true}
title @a subtitle {"text":"Spellbook summons break free and fight as raiders.","color":"gold"}
tellraw @a [{"text":"[Reference Event] ","color":"gold","bold":true},{"text":"SUMMONED LEGION","color":"dark_red","bold":true},{"text":" - Spellbook summons break free and fight as raiders.","color":"gray"}]
playsound minecraft:entity.evoker.prepare_summon master @a ~ ~ ~ 10000 0.75
function rb:pve/waves/pool_cataclysm_spellbooks_common
function rb:pve/waves/pool_cataclysm_spellbooks_common
function rb:pve/waves/pool_cataclysm_spellbooks_common
function rb:pve/waves/pool_traveloptics_common
function rb:pve/waves/pool_traveloptics_common
function rb:pve/waves/pool_traveloptics_common
function rb:pve/waves/pool_cataclysm_spellbooks_heavy
execute if score #Wave PVE matches 71.. if predicate rb:chance_20 run function rb:pve/waves/pool_traveloptics_rare
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
