execute if score #Wave PVE matches 1..10 if predicate rb:chance_30 run function rb:pve/waves/pool_custom_recruit_enemy
execute if score #Wave PVE matches 11..30 if predicate rb:chance_50 run function rb:pve/waves/pool_custom_recruit_enemy
execute if score #Wave PVE matches 31..60 if predicate rb:chance_50 run function rb:pve/waves/pool_custom_recruit_enemy
execute if score #Wave PVE matches 31..60 if predicate rb:chance_15 run function rb:pve/waves/pool_custom_recruit_enemy
execute if score #Wave PVE matches 61..100 run function rb:pve/waves/pool_custom_recruit_enemy
execute if score #Wave PVE matches 76..100 if predicate rb:chance_50 run function rb:pve/waves/pool_custom_recruit_enemy
