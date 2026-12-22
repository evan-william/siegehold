# Uniform 1..11 rejection roll. Invalid values reroll instead of creating an empty queue tick.
scoreboard players set #AncientGolemPick RNG 1
execute if predicate rb:chance_50 run scoreboard players add #AncientGolemPick RNG 1
execute if predicate rb:chance_50 run scoreboard players add #AncientGolemPick RNG 2
execute if predicate rb:chance_50 run scoreboard players add #AncientGolemPick RNG 4
execute if predicate rb:chance_50 run scoreboard players add #AncientGolemPick RNG 8
execute if score #AncientGolemPick RNG matches 12.. run function rb:pve/waves/pool_ancient_golems_curated_roll
