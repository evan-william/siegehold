execute if score #Wave PVE matches 41..50 if predicate rb:chance_1 run function rb:pve/waves/spawn_pumpkin_lord_single
execute if score #Wave PVE matches 100 run function rb:pve/waves/spawn_pumpkin_lord_wave_100
execute if score #Wave PVE matches 51..75 if predicate rb:chance_1 run function rb:pve/waves/spawn_pumpkin_lord_single
execute if score #Wave PVE matches 76.. if predicate rb:chance_3 run function rb:pve/waves/spawn_pumpkin_lord_single
