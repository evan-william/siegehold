title @a title {"text":"BEAST SWARM","color":"dark_green","bold":true}
tellraw @a [{"text":"[Random Event] ","color":"gold","bold":true},{"text":"Slayers Beasts push through the battlefield.","color":"green"}]
playsound minecraft:entity.spider.ambient master @a ~ ~ ~ 10000 0.6
function rb:pve/waves/pool_slayersbeasts_common
function rb:pve/waves/pool_slayersbeasts_common
execute if score #Wave PVE matches 23.. run function rb:pve/waves/pool_slayersbeasts_heavy
execute if score #Wave PVE matches 51.. if predicate rb:chance_30 run function rb:pve/waves/pool_slayersbeasts_rare
