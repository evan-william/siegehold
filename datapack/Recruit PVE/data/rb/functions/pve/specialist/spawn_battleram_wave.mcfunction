function rb:pve/specialist/spawn_battleram_unit_c
execute if predicate rb:chance_50 run function rb:pve/specialist/spawn_battleram_unit_c
execute if predicate rb:chance_50 run function rb:pve/specialist/spawn_battleram_unit_c
playsound minecraft:entity.zombie.attack_wooden_door master @a ~ ~ ~ 10000 0.55
tellraw @a [{"text":"[Special Unit] ","color":"gold","bold":true},{"text":"1-3 Siege Battlerams","color":"dark_red","bold":true},{"text":" are pushing from Spawn C.","color":"gray"}]
