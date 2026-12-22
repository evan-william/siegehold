execute if score #Wave PVE matches 2.. run function rb:pve/waves/pool_specialmobs_common
execute if score #Wave PVE matches 2.. if predicate rb:chance_25 run function rb:pve/waves/pool_specialmobs_common
execute if score #Wave PVE matches 2.. if predicate rb:chance_30 run function rb:pve/waves/pool_specialmobs_mid
execute if score #Wave PVE matches 3.. if predicate rb:chance_20 run function rb:pve/waves/pool_specialmobs_flying
execute if score #Wave PVE matches 3.. if predicate rb:chance_10 run function rb:pve/waves/pool_specialmobs_heavy
execute if score #Wave PVE matches 5.. if predicate rb:chance_15 run function rb:pve/waves/pool_specialmobs_heavy
execute if score #Wave PVE matches 7.. if predicate rb:chance_20 run function rb:pve/waves/pool_specialmobs_all
