scoreboard players set #SEC_CanStart PVE 1
siegeeventcard checkpoint
execute if score #Wave PVE matches 100.. run function rb:pve/win
execute if score #SEC_CanStart PVE matches 1 if score #Wave PVE matches ..99 run function rb:pve/waves/start_next_actual
