title @a title {"text":"GRAVEYARD RISING","color":"dark_purple","bold":true}
tellraw @a [{"text":"[Random Event] ","color":"gold","bold":true},{"text":"The Graveyard dead crawl into the siege lanes.","color":"dark_purple"}]
playsound minecraft:entity.wither.spawn master @a ~ ~ ~ 10000 0.8
function rb:pve/waves/pool_thegraveyard_common
function rb:pve/waves/pool_thegraveyard_common
execute if score #Wave PVE matches 18.. run function rb:pve/waves/pool_thegraveyard_heavy
execute if score #Wave PVE matches 46.. if predicate rb:chance_30 run function rb:pve/waves/pool_thegraveyard_rare
