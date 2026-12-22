playsound minecraft:entity.wither.death master @a ~ ~ ~ 10000 0.45
playsound minecraft:block.beacon.deactivate master @a ~ ~ ~ 10000 0.6
execute at @a run particle minecraft:campfire_cosy_smoke ~ ~1.4 ~ 12 2 12 0.02 120 force @a
tellraw @a [{"text":"[Siege Lost] ","color":"dark_red","bold":true},{"text":"The final horn fades. Reset or rebuild when ready.","color":"gray"}]
