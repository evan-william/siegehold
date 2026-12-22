execute as @p[team=Defender,distance=..7,limit=1] run scoreboard players add @s PVE_EmeraldSpent 170
summon sniffer ~ ~1 ~-1.35 {CustomName:'{"text":"Battle Hymn Spire Lvl 3","color":"gold","bold":true}',CustomNameVisible:1b,Tags:["PVEHymnSpire","PVEHymnSpireLv3","PVEHymnSpireFresh","PVEBuilding","PVEDefender"],Team:"Defender",NoAI:1b,Silent:1b,NoGravity:1b,DeathLootTable:"minecraft:empty",ActiveEffects:[{Id:14,Amplifier:0,Duration:999999,ShowParticles:0b},{Id:12,Amplifier:0,Duration:999999,ShowParticles:0b}]}
summon armor_stand ~ ~ ~ {Marker:1b,Invisible:1b,Tags:["PVEHymnSpireAnchor"]}
function rb:pve/buildings/hymn_spire_build
function rb:pve/buildings/hymn_spire_lvl2_build
defenderstructure legacy_capture 8 2 18
function rb:pve/buildings/hymn_spire_lvl3_build
defenderstructure legacy_bind
tellraw @a {"text":"[DEFENSE] Battle Hymn Spire Lvl 3 is singing.","color":"gold","bold":true}
playsound war_horns:hornofhope master @a ~ ~ ~ 10000 0.95
playsound minecraft:block.amethyst_block.chime master @a ~ ~ ~ 10000 0.9
kill @s
