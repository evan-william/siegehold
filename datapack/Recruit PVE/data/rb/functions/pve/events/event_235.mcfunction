title @a times 5 90 25
title @a title {"text":"REVAMPED UNDEAD","color":"dark_gray","bold":true}
title @a subtitle {"text":"New undead variants push the siege lines.","color":"gray"}
tellraw @a [{"text":"[Random Event] ","color":"gold","bold":true},{"text":"REVAMPED UNDEAD","color":"dark_gray","bold":true},{"text":" - The Undead Revamped pack is attacking.","color":"gray"}]
execute as @a at @s run playsound minecraft:entity.zombie.ambient master @s ~ ~ ~ 2.0 0.65
function rb:pve/waves/pool_undead_revamped_common
function rb:pve/waves/pool_undead_revamped_common
execute if score #Wave PVE matches 31.. if predicate rb:chance_20 run function rb:pve/waves/pool_undead_revamped_heavy
function rb:pve/events/tag_event_mobs
