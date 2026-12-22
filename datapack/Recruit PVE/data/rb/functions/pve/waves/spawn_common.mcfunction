function rb:pve/waves/spawn_common_variety
function rb:pve/waves/spawn_common_variety
execute if predicate rb:chance_50 run function rb:pve/waves/spawn_common_variety
execute if predicate rb:chance_50 run function rb:pve/waves/spawn_common_variety
execute if predicate rb:chance_25 run function rb:pve/waves/spawn_common_variety
execute if score #Wave PVE matches 1.. if predicate rb:chance_25 run function rb:pve/waves/spawn_early_modded_variety
execute if score #Wave PVE matches 2.. if predicate rb:chance_25 run function rb:pve/waves/spawn_early_modded_variety
execute if score #Wave PVE matches 4.. if predicate rb:chance_15 run function rb:pve/waves/spawn_early_modded_variety
