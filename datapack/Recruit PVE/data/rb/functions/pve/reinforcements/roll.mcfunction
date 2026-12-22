scoreboard players set #ReinforcementPick RNG 1
execute if predicate rb:chance_50 run scoreboard players add #ReinforcementPick RNG 1
execute if score #Wave PVE matches 1..4 run function rb:pve/reinforcements/small_a
execute if score #Wave PVE matches 5..10 if score #ReinforcementPick RNG matches 1 run function rb:pve/reinforcements/medium_a
execute if score #Wave PVE matches 5..10 if score #ReinforcementPick RNG matches 2 run function rb:pve/reinforcements/medium_b
execute if score #Wave PVE matches 11..25 if score #ReinforcementPick RNG matches 1 run function rb:pve/reinforcements/large_a
execute if score #Wave PVE matches 11..25 if score #ReinforcementPick RNG matches 2 run function rb:pve/reinforcements/large_b
execute if score #Wave PVE matches 26..50 if score #ReinforcementPick RNG matches 1 run function rb:pve/reinforcements/very_large_a
execute if score #Wave PVE matches 26..50 if score #ReinforcementPick RNG matches 2 run function rb:pve/reinforcements/very_large_b
execute if score #Wave PVE matches 51..75 if score #ReinforcementPick RNG matches 1 run function rb:pve/reinforcements/very_large_plus
execute if score #Wave PVE matches 51..75 if score #ReinforcementPick RNG matches 2 run function rb:pve/reinforcements/arcane_company
execute if score #Wave PVE matches 76.. run function rb:pve/reinforcements/royal_host