scoreboard players set #EventValid RB_Event 1
execute if score #Wave PVE matches ..9 if score #EventPick RB_Event matches 233..234 run scoreboard players set #EventValid RB_Event 0
execute if score #Wave PVE matches ..50 if score #EventPick RB_Event matches 95 run scoreboard players set #EventValid RB_Event 0
execute if score #EventValid RB_Event matches 0 run function rb:pve/events/pick_roll
execute if score #EventValid RB_Event matches 0 run function rb:pve/events/validate_pick
