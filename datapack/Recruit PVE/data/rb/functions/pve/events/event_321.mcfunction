title @a times 5 60 15
title @a title {"text":"ALEX CAVES BREACH","color":"dark_red","bold":true}
title @a subtitle {"text":"Deep cave horrors tunnel into the battlefield.","color":"gold"}
tellraw @a [{"text":"[Reference Event] ","color":"gold","bold":true},{"text":"ALEX CAVES BREACH","color":"dark_red","bold":true},{"text":" - Deep cave horrors tunnel into the battlefield.","color":"gray"}]
playsound minecraft:entity.warden.roar master @a ~ ~ ~ 10000 0.75
function rb:pve/waves/pool_alexcaves_common
function rb:pve/waves/pool_alexcaves_common
function rb:pve/waves/pool_alexcaves_common
function rb:pve/waves/pool_alexcaves_common
function rb:pve/waves/pool_alexcaves_common
function rb:pve/waves/pool_alexcaves_common
function rb:pve/waves/pool_alexcaves_heavy
execute if score #Wave PVE matches 61.. if predicate rb:chance_20 run function rb:pve/waves/pool_alexcaves_rare
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
