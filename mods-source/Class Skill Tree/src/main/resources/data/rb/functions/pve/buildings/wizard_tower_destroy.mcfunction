tellraw @a {"text":"[!] Wizard Tower destroyed!","color":"dark_red","bold":true}
playsound minecraft:entity.zombie.break_wooden_door master @a ~ ~ ~ 10000 0.75
playsound minecraft:block.stone.break master @a ~ ~ ~ 10000 0.7
playsound minecraft:entity.blaze.death master @a ~ ~ ~ 10000 0.7
particle minecraft:block minecraft:polished_blackstone ~ ~3 ~ 1.7 2.4 1.7 0.2 90 force
kill @e[tag=PVEWizardGuard,distance=..12]
kill @e[tag=PVEWizardTowerGuard,distance=..12]
kill @e[tag=PVEWizardTowerLabel,distance=..8]
function rb:pve/buildings/wizard_tower_cleanup
kill @s
