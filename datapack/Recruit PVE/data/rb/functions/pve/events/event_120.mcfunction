title @a times 5 60 15
title @a title {"text":"ARCANE SUPPLY MIRACLE","color":"aqua","bold":true}
title @a subtitle {"text":"One army receives a rare magic surge.","color":"white"}
tellraw @a [{"text":"[Random Event] ","color":"dark_gray"},{"text":"ARCANE SUPPLY MIRACLE","color":"aqua","bold":true},{"text":" - One army receives a rare magic surge.","color":"white"}]
execute if score #EventSide RB_Event matches 1 run effect give @e[tag=PVEEnemy] irons_spellbooks:vigor 45 1 false
execute if score #EventSide RB_Event matches 1 run effect give @e[tag=PVEEnemy] irons_spellbooks:hastened 35 1 false
execute if score #EventSide RB_Event matches 1 run effect give @e[tag=PVEEnemy] minecraft:regeneration 20 1 false
execute if score #EventSide RB_Event matches 2 run effect give @e[team=Defender] irons_spellbooks:vigor 45 1 false
execute if score #EventSide RB_Event matches 2 run effect give @e[team=Defender] irons_spellbooks:hastened 35 1 false
execute if score #EventSide RB_Event matches 2 run effect give @e[team=Defender] minecraft:regeneration 20 1 false
playsound minecraft:block.amethyst_block.chime master @a ~ ~ ~ 10000 1.35
function rb:pve/waves/boost_dragons
function rb:pve/events/tag_event_mobs
