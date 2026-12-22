tellraw @a {"text":"[!] Gatewright Workshop destroyed; gate maintenance has stopped.","color":"dark_red","bold":true}
playsound minecraft:block.anvil.destroy master @a ~ ~ ~ 2 0.65
particle block minecraft:iron_block ~ ~2 ~ 1.8 1.5 1.8 0.15 80 force
function rb:pve/buildings/gatewright_cleanup
kill @s
