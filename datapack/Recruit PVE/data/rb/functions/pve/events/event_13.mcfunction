title @a times 5 55 15
title @a title {"text":"GATE BLESSING","color":"blue","bold":true}
title @a subtitle {"text":"Defender structures harden.","color":"gray"}
tellraw @a [{"text":"[Random Event] ","color":"dark_gray"},{"text":"GATE BLESSING","color":"blue","bold":true},{"text":" - Defender structures harden.","color":"gray"}]
effect give @e[tag=UmpanGate] minecraft:resistance 70 4 true
effect give @e[tag=Barricade_Entity] minecraft:resistance 70 2 true
effect give @e[tag=ArcherTower_Entity] minecraft:resistance 70 2 true
execute at @e[name="Gate 1",limit=1] run particle minecraft:end_rod ~ ~2 ~ 1 1 1 0.02 80 normal
playsound minecraft:block.anvil.use master @a ~ ~ ~ 10000 0.7
# Impact upgrade: 75-event expansion
effect give @e[tag=UmpanGate] born_in_chaos_v1:stone_persistence 80 0 true
execute at @e[name="Gate 2",limit=1] run particle minecraft:end_rod ~ ~2 ~ 1 1 1 0.02 80 normal
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
