execute as @p[team=Defender,distance=..7,limit=1] run scoreboard players add @s PVE_EmeraldSpent 216
summon sniffer ~ ~ ~-4 {CustomName:'{"text":"Giant Xbow Support","color":"dark_green","bold":true}',CustomNameVisible:1b,Tags:["PVEXbow","PVEXbowFresh","PVEBuilding","PVEDefender"],Team:"Defender",NoAI:1b,Silent:1b,NoGravity:1b,DeathLootTable:"minecraft:empty",ActiveEffects:[{Id:14,Amplifier:0,Duration:999999,ShowParticles:0b},{Id:12,Amplifier:0,Duration:999999,ShowParticles:0b}]}
summon armor_stand ~ ~ ~ {Marker:1b,Invisible:1b,Tags:["PVEXbowAnchor"]}
summon armor_stand ~ ~3.15 ~ {Marker:1b,Invisible:1b,NoGravity:1b,Tags:["PVEXbowVisual"]}
summon armor_stand ~ ~4.2 ~ {Marker:1b,Invisible:1b,CustomName:'{"text":"Giant Xbow","color":"dark_green","bold":true}',CustomNameVisible:1b,Tags:["PVEXbowLabel"]}
defenderstructure legacy_capture 8 2 18
function rb:pve/buildings/xbow_build
defenderstructure legacy_bind
tellraw @a [{"text":"[Defense] ","color":"blue","bold":true},{"text":"Giant Xbow deployed.","color":"dark_green"}]
playsound war_horns:hornofhope master @a ~ ~ ~ 10000 0.95
playsound minecraft:item.crossbow.loading_end master @a ~ ~ ~ 10000 0.8
kill @s
