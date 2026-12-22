title @a times 5 55 15
title @a title {"text":"WITHERING CURSE","color":"dark_purple","bold":true}
title @a subtitle {"text":"One army is chosen by the curse.","color":"gray"}
tellraw @a [{"text":"[Random Event] ","color":"dark_gray"},{"text":"WITHERING CURSE","color":"dark_purple","bold":true},{"text":" - One army is chosen by the curse.","color":"gray"}]
execute if score #EventSide RB_Event matches 1 run effect give @e[tag=PVEEnemy] minecraft:weakness 60 1 true
execute if score #EventSide RB_Event matches 1 run effect give @e[tag=PVEEnemy] minecraft:slowness 35 0 true
execute if score #EventSide RB_Event matches 2 run effect give @e[team=Defender] minecraft:weakness 60 1 true
execute if score #EventSide RB_Event matches 2 run effect give @e[team=Defender] minecraft:slowness 35 0 true
playsound minecraft:entity.witch.celebrate master @a ~ ~ ~ 10000 0.7
# Impact upgrade: 75-event expansion
execute if score #EventSide RB_Event matches 1 run effect give @e[tag=PVEEnemy] born_in_chaos_v1:bad_feeling 50 0 true
execute if score #EventSide RB_Event matches 2 run effect give @e[team=Defender] born_in_chaos_v1:bad_feeling 50 0 true
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
