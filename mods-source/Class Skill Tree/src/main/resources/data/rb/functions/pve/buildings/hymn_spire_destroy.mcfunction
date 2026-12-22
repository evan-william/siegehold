tellraw @a {"text":"[!] Battle Hymn Spire destroyed!","color":"dark_red","bold":true}
playsound minecraft:entity.zombie.break_wooden_door master @a ~ ~ ~ 10000 0.75
playsound minecraft:block.amethyst_block.break master @a ~ ~ ~ 10000 0.65
playsound minecraft:block.note_block.bass master @a ~ ~ ~ 10000 0.5
particle minecraft:block minecraft:amethyst_block ~ ~3 ~ 1.5 2.4 1.5 0.18 90 force
function rb:pve/buildings/hymn_spire_cleanup
kill @s