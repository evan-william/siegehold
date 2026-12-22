# Uniform rejection roll for 13 Petrichor combat entries. This function never summons entities.
scoreboard players set #PetrichorPick RNG 1
execute if predicate rb:chance_50 run scoreboard players add #PetrichorPick RNG 1
execute if predicate rb:chance_50 run scoreboard players add #PetrichorPick RNG 2
execute if predicate rb:chance_50 run scoreboard players add #PetrichorPick RNG 4
execute if predicate rb:chance_50 run scoreboard players add #PetrichorPick RNG 8
execute if score #PetrichorPick RNG matches 14.. run function rb:pve/waves/pool_petrichor_curated_roll
