tellraw @a {"text":"[!] Field Hospital destroyed; medical support has stopped.","color":"dark_red","bold":true}
playsound minecraft:block.wool.break master @a ~ ~ ~ 2 0.65
particle block minecraft:white_wool ~ ~2 ~ 2.0 1.6 1.5 0.13 90 force
function rb:pve/buildings/field_hospital_cleanup
kill @s
