scoreboard players set #EventPick RB_Event 1
execute if predicate rb:chance_50 run scoreboard players add #EventPick RB_Event 1
execute if predicate rb:chance_50 run scoreboard players add #EventPick RB_Event 2
execute if predicate rb:chance_50 run scoreboard players add #EventPick RB_Event 4
execute if predicate rb:chance_50 run scoreboard players add #EventPick RB_Event 8
execute if predicate rb:chance_50 run scoreboard players add #EventPick RB_Event 16
execute if predicate rb:chance_50 run scoreboard players add #EventPick RB_Event 32
execute if predicate rb:chance_50 run scoreboard players add #EventPick RB_Event 64
execute if predicate rb:chance_50 run scoreboard players add #EventPick RB_Event 128
execute if predicate rb:chance_50 run scoreboard players add #EventPick RB_Event 256
execute if score #EventPick RB_Event matches 326.. run function rb:pve/events/pick_roll
