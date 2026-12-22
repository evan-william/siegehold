execute as @p[team=Defender,distance=..7,limit=1] run scoreboard players add @s PVE_EmeraldSpent 180
summon sniffer ~ ~1 ~ {CustomName:'{"text":"Siege Observatory","color":"gold","bold":true}',CustomNameVisible:1b,Tags:["PVESiegeObservatory","PVEAdvancedBuilding","PVEBuilding","PVEDefender"],Team:"Defender",NoAI:1b,Silent:1b,NoGravity:1b,DeathLootTable:"minecraft:empty",ActiveEffects:[{Id:14,Amplifier:0,Duration:999999,ShowParticles:0b},{Id:12,Amplifier:0,Duration:999999,ShowParticles:0b}]}
summon armor_stand ~ ~ ~ {Marker:1b,Invisible:1b,Tags:["PVESiegeObservatoryAnchor"]}
function rb:pve/buildings/siege_observatory_build
tellraw @a [{"text":"[Defense] ","color":"blue","bold":true},{"text":"Siege Observatory online. Interact with the core to open tactical intel.","color":"gold"}]
playsound minecraft:block.beacon.activate master @a ~ ~ ~ 2 0.85
playsound minecraft:item.spyglass.use master @a ~ ~ ~ 1.4 0.75
kill @s
