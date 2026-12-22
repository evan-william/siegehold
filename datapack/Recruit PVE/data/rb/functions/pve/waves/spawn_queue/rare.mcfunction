function rb:pve/specialist/try_spawn_battleram_wave
function rb:pve/waves/spawn_wither_rare
function rb:pve/waves/spawn_dragon_slayer_rare
function rb:pve/waves/spawn_fantasy_rare
execute if score #Wave PVE matches 41..70 if predicate rb:chance_4 run function rb:pve/waves/spawn_fill/generated/boss_for_wave
execute if score #Wave PVE matches 71..85 if predicate rb:chance_6 run function rb:pve/waves/spawn_fill/generated/boss_for_wave
execute if score #Wave PVE matches 86..100 if predicate rb:chance_9 run function rb:pve/waves/spawn_fill/generated/boss_for_wave
execute if score #Wave PVE matches 99 if predicate rb:chance_26 run function rb:pve/waves/spawn_mutant_wither_wave99
execute if score #Wave PVE matches 100 if predicate rb:chance_26 run function rb:pve/waves/spawn_mutant_ender_dragon_wave100
execute if score #Wave PVE matches 100 run function rb:pve/waves/tier_07_final
function rb:pve/waves/spawn_queue/finish
