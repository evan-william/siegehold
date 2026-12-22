title @a title {"text":"PILLAGE LEGION","color":"gold","bold":true}
tellraw @a [{"text":"[Random Event] ","color":"gold","bold":true},{"text":"A Bastille warband from Takes A Pillage joins the assault.","color":"yellow"}]
playsound minecraft:event.raid.horn master @a ~ ~ ~ 10000 0.7
function rb:pve/waves/pool_takesapillage_all
function rb:pve/waves/pool_takesapillage_all
function rb:pve/waves/pool_takesapillage_all
execute if score #Wave PVE matches 21.. if predicate rb:chance_30 run function rb:pve/waves/pool_takesapillage_all
