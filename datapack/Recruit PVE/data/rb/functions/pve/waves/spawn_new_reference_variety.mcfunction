# New reference mobs: Mutant Monsters, The Mutant Mobs, The Undead Revamped, Undead Unleashed.
# Main mutant pressure is A/B/C only. Side D only receives lighter undead variants.
execute if score #Wave PVE matches 10.. if predicate rb:chance_10 run function rb:pve/waves/pool_mutantmonsters_common
execute if score #Wave PVE matches 2.. if predicate rb:chance_20 run function rb:pve/waves/pool_undead_revamped_common
execute if score #Wave PVE matches 2.. if predicate rb:chance_20 run function rb:pve/waves/pool_undead_unleashed_common
execute if score #Wave PVE matches 18.. if predicate rb:chance_8 run function rb:pve/waves/pool_themutantmobs_mid
execute if score #Wave PVE matches 21.. if predicate rb:chance_5 run function rb:pve/waves/pool_mutantmonsters_common
execute if score #Wave PVE matches 5.. if predicate rb:chance_10 run function rb:pve/waves/pool_undead_revamped_heavy
execute if score #Wave PVE matches 46.. if predicate rb:chance_3 run function rb:pve/waves/pool_themutantmobs_heavy
execute if score #Wave PVE matches 76.. if predicate rb:chance_1 run function rb:pve/waves/pool_themutantmobs_rare
execute if score #Wave PVE matches 98..100 if predicate rb:chance_5 run function rb:pve/waves/pool_themutantmobs_endgame
execute if score #Difficulty PVE matches 4.. if score #Wave PVE matches 18.. if predicate rb:chance_10 run function rb:pve/waves/pool_undead_revamped_common
execute if score #Difficulty PVE matches 5.. if score #Wave PVE matches 21.. if predicate rb:chance_5 run function rb:pve/waves/pool_mutantmonsters_common
execute if score #Difficulty PVE matches 5.. if score #Wave PVE matches 31.. if predicate rb:chance_5 run function rb:pve/waves/pool_themutantmobs_mid
function rb:pve/waves/spawn_pumpkin_lord_rare
# Extra early common variety. This adds light reference mobs without replacing the normal wave pool.
execute if score #Wave PVE matches 2.. if predicate rb:chance_25 run function rb:pve/waves/pool_specialmobs_common
execute if score #Wave PVE matches 2.. if predicate rb:chance_30 run function rb:pve/waves/pool_thegraveyard_common
execute if score #Wave PVE matches 3.. if predicate rb:chance_30 run function rb:pve/waves/pool_takesapillage_all
execute if score #Wave PVE matches 3.. if predicate rb:chance_30 run function rb:pve/waves/pool_illagerrevolution_common
execute if score #Wave PVE matches 3.. if predicate rb:chance_30 run function rb:pve/waves/pool_savageandravage_common
execute if score #Wave PVE matches 3.. if predicate rb:chance_30 run function rb:pve/waves/pool_slayersbeasts_common
execute if score #Wave PVE matches 5.. if predicate rb:chance_15 run function rb:pve/waves/pool_born_in_chaos_early
# New 2026 reference mobs: The Graveyard, Takes A Pillage, Slayers Beasts, Special Mobs.
# These are layered by wave/chance so they add variety without replacing existing spawns.
execute if score #Wave PVE matches 3.. if predicate rb:chance_10 run function rb:pve/waves/pool_specialmobs_common
execute if score #Wave PVE matches 5.. if predicate rb:chance_15 run function rb:pve/waves/pool_thegraveyard_common
execute if score #Wave PVE matches 7.. if predicate rb:chance_10 run function rb:pve/waves/pool_takesapillage_all
execute if score #Wave PVE matches 9.. if predicate rb:chance_10 run function rb:pve/waves/pool_slayersbeasts_common
execute if score #Wave PVE matches 11.. if predicate rb:chance_10 run function rb:pve/waves/pool_born_in_chaos_early
execute if score #Wave PVE matches 15.. if predicate rb:chance_10 run function rb:pve/waves/pool_specialmobs_mid
execute if score #Wave PVE matches 19.. if predicate rb:chance_8 run function rb:pve/waves/pool_thegraveyard_heavy
execute if score #Wave PVE matches 23.. if predicate rb:chance_8 run function rb:pve/waves/pool_slayersbeasts_heavy
execute if score #Wave PVE matches 28.. if predicate rb:chance_8 run function rb:pve/waves/pool_specialmobs_flying
execute if score #Wave PVE matches 38.. if predicate rb:chance_5 run function rb:pve/waves/pool_specialmobs_heavy
execute if score #Wave PVE matches 46.. if predicate rb:chance_5 run function rb:pve/waves/pool_thegraveyard_rare
execute if score #Wave PVE matches 51.. if predicate rb:chance_5 run function rb:pve/waves/pool_slayersbeasts_rare
execute if score #Difficulty PVE matches 4.. if score #Wave PVE matches 16.. if predicate rb:chance_8 run function rb:pve/waves/pool_specialmobs_common
execute if score #Difficulty PVE matches 5.. if score #Wave PVE matches 31.. if predicate rb:chance_8 run function rb:pve/waves/pool_thegraveyard_heavy
# New illager reference mobs: Illager Revolution and Savage and Ravage.
execute if score #Wave PVE matches 4.. if predicate rb:chance_15 run function rb:pve/waves/pool_illagerrevolution_common
execute if score #Wave PVE matches 4.. if predicate rb:chance_15 run function rb:pve/waves/pool_savageandravage_common
execute if score #Wave PVE matches 17.. if predicate rb:chance_10 run function rb:pve/waves/pool_illagerrevolution_heavy
execute if score #Wave PVE matches 19.. if predicate rb:chance_10 run function rb:pve/waves/pool_savageandravage_heavy
execute if score #Wave PVE matches 43.. if predicate rb:chance_5 run function rb:pve/waves/pool_illagerrevolution_rare
execute if score #Wave PVE matches 48.. if predicate rb:chance_5 run function rb:pve/waves/pool_savageandravage_rare
execute if score #Difficulty PVE matches 5.. if score #Wave PVE matches 26.. if predicate rb:chance_8 run function rb:pve/waves/pool_illagerrevolution_heavy
execute if score #Difficulty PVE matches 5.. if score #Wave PVE matches 31.. if predicate rb:chance_8 run function rb:pve/waves/pool_savageandravage_heavy
function rb:pve/waves/spawn_dynasty_rare

# 2026 large reference packs: Alex's Mobs, Alex's Caves, L_Ender's Cataclysm, Cataclysm Spellbooks, TravelOptics, IAS Spellbooks.
# Common reference mobs are deliberately front-loaded into wave 1-40 as extra variety layers.
execute if score #Wave PVE matches 1..20 if predicate rb:chance_30 run function rb:pve/waves/pool_alexmobs_common
execute if score #Wave PVE matches 3..20 if predicate rb:chance_30 run function rb:pve/waves/pool_alexcaves_common
execute if score #Wave PVE matches 6..20 if predicate rb:chance_25 run function rb:pve/waves/pool_cataclysm_spellbooks_common
execute if score #Wave PVE matches 7..20 if predicate rb:chance_20 run function rb:pve/waves/pool_ias_spellbooks_common
execute if score #Wave PVE matches 8..20 if predicate rb:chance_20 run function rb:pve/waves/pool_cataclysm_core_common
execute if score #Wave PVE matches 10..20 if predicate rb:chance_20 run function rb:pve/waves/pool_traveloptics_common
execute if score #Wave PVE matches 21.. if predicate rb:chance_10 run function rb:pve/waves/pool_alexmobs_common
execute if score #Wave PVE matches 21.. if predicate rb:chance_10 run function rb:pve/waves/pool_alexcaves_common
execute if score #Wave PVE matches 21.. if predicate rb:chance_8 run function rb:pve/waves/pool_cataclysm_spellbooks_common
execute if score #Wave PVE matches 21.. if predicate rb:chance_8 run function rb:pve/waves/pool_ias_spellbooks_common
execute if score #Wave PVE matches 21.. if predicate rb:chance_8 run function rb:pve/waves/pool_cataclysm_core_common
execute if score #Wave PVE matches 21.. if predicate rb:chance_8 run function rb:pve/waves/pool_traveloptics_common
execute if score #Wave PVE matches 21.. if predicate rb:chance_8 run function rb:pve/waves/pool_alexmobs_heavy
execute if score #Wave PVE matches 28.. if predicate rb:chance_5 run function rb:pve/waves/pool_alexcaves_heavy
execute if score #Wave PVE matches 36.. if predicate rb:chance_5 run function rb:pve/waves/pool_cataclysm_spellbooks_heavy
execute if score #Wave PVE matches 41.. if predicate rb:chance_5 run function rb:pve/waves/pool_ias_spellbooks_heavy
execute if score #Wave PVE matches 43.. if predicate rb:chance_5 run function rb:pve/waves/pool_cataclysm_core_heavy
execute if score #Wave PVE matches 46.. if predicate rb:chance_5 run function rb:pve/waves/pool_traveloptics_heavy
execute if score #Wave PVE matches 56.. if predicate rb:chance_3 run function rb:pve/waves/pool_alexmobs_rare
execute if score #Wave PVE matches 61.. if predicate rb:chance_3 run function rb:pve/waves/pool_alexcaves_rare
execute if score #Wave PVE matches 66.. if predicate rb:chance_1 run function rb:pve/waves/pool_cataclysm_spellbooks_rare
execute if score #Wave PVE matches 71.. if predicate rb:chance_1 run function rb:pve/waves/pool_ias_spellbooks_rare
execute if score #Wave PVE matches 76.. if predicate rb:chance_1 run function rb:pve/waves/pool_cataclysm_core_rare
execute if score #Wave PVE matches 81.. if predicate rb:chance_1 run function rb:pve/waves/pool_traveloptics_rare
