function rb:pve/specialist/spawn_battleram_unit_c
playsound minecraft:entity.zombie.attack_wooden_door master @a ~ ~ ~ 10000 0.55
tellraw @a [{"text":"[Special Unit] ","color":"gold","bold":true},{"text":"Siege Battleram","color":"dark_red","bold":true},{"text":" is pushing from Spawn C.","color":"gray"}]
