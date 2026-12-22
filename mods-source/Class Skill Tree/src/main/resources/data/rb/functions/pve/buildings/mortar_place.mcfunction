execute as @p[team=Defender,distance=..7,limit=1] run scoreboard players add @s PVE_EmeraldSpent 100
summon sniffer ~ ~1 ~ {CustomName:'{"text":"Mortar Lvl 1","color":"gold","bold":true}',CustomNameVisible:1b,Tags:["PVEMortar","PVEMortarLv1","PVEMortarFresh","PVEBuilding","PVEDefender"],Team:"Defender",NoAI:1b,Silent:1b,NoGravity:1b,DeathLootTable:"minecraft:empty",ActiveEffects:[{Id:14,Amplifier:0,Duration:999999,ShowParticles:0b},{Id:12,Amplifier:0,Duration:999999,ShowParticles:0b}]}
summon armor_stand ~ ~ ~ {Marker:1b,Invisible:1b,Tags:["PVEMortarAnchor"]}
summon armor_stand ~ ~1 ~ {Marker:1b,Invisible:1b,Tags:["PVEMortarVisual"]}
defenderstructure legacy_capture 8 2 18
function rb:pve/buildings/mortar_build
defenderstructure legacy_bind
tellraw @a {"text":"[DEFENSE] Mortar Lvl 1 armed.","color":"gold","bold":true}
playsound war_horns:hornofhope master @a ~ ~ ~ 10000 0.95
playsound minecraft:block.anvil.place master @a ~ ~ ~ 10000 0.45
kill @s
