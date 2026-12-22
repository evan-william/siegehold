tellraw @a {"text":"[!] Arcane Battery destroyed; its stored mana is lost.","color":"dark_red","bold":true}
playsound minecraft:block.beacon.deactivate master @a ~ ~ ~ 2 0.55
particle block minecraft:amethyst_block ~ ~1.5 ~ 1.5 1.5 1.5 0.16 90 force
function rb:pve/buildings/arcane_battery_cleanup
kill @s
