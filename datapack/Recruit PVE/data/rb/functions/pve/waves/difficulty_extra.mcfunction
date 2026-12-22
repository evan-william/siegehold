execute if score #Difficulty PVE matches 5.. run function rb:pve/waves/spawn_basic_small
execute if score #Wave PVE matches 2.. if score #Difficulty PVE matches 4.. run function rb:pve/waves/spawn_basic_small
execute if score #Wave PVE matches 3.. if score #Difficulty PVE matches 3.. run function rb:pve/waves/spawn_basic_small
execute if score #Wave PVE matches 4.. if score #Difficulty PVE matches 2.. run function rb:pve/waves/spawn_basic_small
execute if score #Wave PVE matches 5.. if score #Difficulty PVE matches 4.. run function rb:pve/waves/spawn_modded_mix
execute if score #Wave PVE matches 6.. if score #Difficulty PVE matches 5.. run function rb:pve/waves/spawn_modded_mix
execute if score #Wave PVE matches 8.. if score #Difficulty PVE matches 2.. run function rb:pve/waves/spawn_basic_small
execute if score #Wave PVE matches 10.. if score #Difficulty PVE matches 3.. run function rb:pve/waves/spawn_modded_mix
execute if score #Wave PVE matches 12.. if score #Difficulty PVE matches 4.. run function rb:pve/waves/spawn_modded_mix
execute if score #Wave PVE matches 35.. if score #Difficulty PVE matches 3.. if predicate rb:chance_10 run function rb:pve/waves/spawn_mowzie_rare
execute if score #Wave PVE matches 15.. if score #Difficulty PVE matches 5.. run function rb:pve/waves/spawn_modded_mix
execute if score #Wave PVE matches 18.. if score #Difficulty PVE matches 4.. run function rb:pve/waves/spawn_elite
execute if score #Wave PVE matches 23.. run function rb:pve/waves/spawn_basic_small
execute if score #Wave PVE matches 35.. if score #Difficulty PVE matches 4.. run function rb:pve/waves/pool_iceandfire_all
execute if score #Wave PVE matches 35.. if score #Difficulty PVE matches 4.. run function rb:pve/waves/pool_born_in_chaos_all
execute if score #Wave PVE matches 36.. if score #Difficulty PVE matches 5.. run function rb:pve/waves/pool_irons_spells_all
execute if score #Wave PVE matches 41.. if score #Difficulty PVE matches 4.. run function rb:pve/waves/pool_mowzie_all
# Pumpkin Lords are handled as rare Spawn C bosses in spawn_pumpkin_lord_rare.
execute if score #Wave PVE matches 61.. run function rb:pve/waves/spawn_modded_mix
execute if score #Wave PVE matches 71.. if score #Difficulty PVE matches 5.. run function rb:pve/waves/pool_everything_all
execute if score #Wave PVE matches 81.. if score #Difficulty PVE matches 4.. run function rb:pve/waves/pool_iceandfire_all
execute if score #Wave PVE matches 91.. run function rb:pve/waves/spawn_elite
execute if score #Wave PVE matches 96.. if score #Difficulty PVE matches 5.. run function rb:pve/waves/pool_everything_all
execute if score #Wave PVE matches 5.. if predicate rb:chance_10 run function rb:pve/waves/pool_irons_spells_all
execute if score #Wave PVE matches 13.. if predicate rb:chance_20 run function rb:pve/waves/pool_irons_spells_all
execute if score #Wave PVE matches 11.. run function rb:pve/waves/spawn_armored_undead_high
# Extra knightly pressure, kept rare so common waves still feel like the baseline.
execute if score #Wave PVE matches 2.. if predicate rb:chance_10 run function rb:pve/waves/pool_reference_knightly_tier_01
execute if score #Wave PVE matches 4.. if predicate rb:chance_10 run function rb:pve/waves/pool_reference_knightly_tier_02
execute if score #Wave PVE matches 7.. if predicate rb:chance_15 run function rb:pve/waves/pool_reference_knightly_tier_03
execute if score #Wave PVE matches 16.. if predicate rb:chance_15 run function rb:pve/waves/pool_reference_knightly_tier_04
execute if score #Wave PVE matches 23.. if predicate rb:chance_10 run function rb:pve/waves/pool_reference_knightly_tier_05
execute if score #Wave PVE matches 36.. if predicate rb:chance_10 run function rb:pve/waves/pool_reference_knightly_tier_07
execute if score #Wave PVE matches 51.. if predicate rb:chance_8 run function rb:pve/waves/pool_reference_knightly_tier_11
execute if score #Wave PVE matches 66.. if predicate rb:chance_8 run function rb:pve/waves/pool_reference_knightly_tier_13
execute if score #Wave PVE matches 81.. if predicate rb:chance_5 run function rb:pve/waves/pool_reference_knightly_tier_16
execute if score #Wave PVE matches 96.. if predicate rb:chance_5 run function rb:pve/waves/pool_reference_knightly_tier_19
execute if score #Wave PVE matches 56.. if score #Difficulty PVE matches 4.. if predicate rb:chance_5 run function rb:pve/waves/pool_specialmobs_heavy
execute if score #Wave PVE matches 66.. if score #Difficulty PVE matches 5.. if predicate rb:chance_5 run function rb:pve/waves/pool_slayersbeasts_rare
execute if score #Wave PVE matches 76.. if score #Difficulty PVE matches 5.. if predicate rb:chance_5 run function rb:pve/waves/pool_thegraveyard_rare
