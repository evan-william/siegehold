function rb:pve/waves/pool_custom_recruit_enemy_roll
execute if score #CustomRecruitPick RNG matches 0..529 run function rb:pve/waves/recruits_custom/dispatch
