# Uniform binary rejection sampler for 1 entries.
scoreboard players set #FillBossB16 RNG 1
execute if score #FillBossB16 RNG matches 2.. run function rb:pve/waves/spawn_fill/generated/boss_b16_roll
