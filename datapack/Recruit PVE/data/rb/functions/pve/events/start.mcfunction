execute unless score #EventRolling RB_Event matches 0 run tellraw @a [{"text":"[Random Event] ","color":"dark_gray"},{"text":"An event is already rolling.","color":"gray"}]
execute if score #EventRolling RB_Event matches 0 run function rb:pve/events/start_force
