title @a times 5 90 25
title @a title {"text":"UNDEAD UNLEASHED","color":"dark_purple","bold":true}
title @a subtitle {"text":"Flamebreathers, shadewraiths, and dreadknights enter the field.","color":"gray"}
tellraw @a [{"text":"[Random Event] ","color":"gold","bold":true},{"text":"UNDEAD UNLEASHED","color":"dark_purple","bold":true},{"text":" - Undead Unleashed entities join the wave.","color":"gray"}]
execute as @a at @s run playsound minecraft:entity.phantom.ambient master @s ~ ~ ~ 2.0 0.75
function rb:pve/waves/pool_undead_unleashed_common
function rb:pve/waves/pool_undead_unleashed_common
function rb:pve/waves/pool_undead_unleashed_common
execute if score #Wave PVE matches 41.. if predicate rb:chance_20 run function rb:pve/waves/pool_undead_unleashed_common
function rb:pve/events/tag_event_mobs
