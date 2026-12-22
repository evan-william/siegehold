# Uniform binary rejection sampler for 1 entries.
scoreboard players set #FillBossB14 RNG 1
execute if score #FillBossB14 RNG matches 2.. run function rb:pve/waves/spawn_fill/generated/boss_b14_roll
