execute as @p[team=Defender,distance=..7,limit=1] run scoreboard players add @s PVE_EmeraldSpent 216
summon sniffer ~ ~1 ~ {CustomName:'{"text":"Arcane Battery","color":"light_purple","bold":true}',CustomNameVisible:1b,Tags:["PVEArcaneBattery","PVEAdvancedBuilding","PVEBuilding","PVEDefender"],Team:"Defender",NoAI:1b,Silent:1b,NoGravity:1b,DeathLootTable:"minecraft:empty",ActiveEffects:[{Id:14,Amplifier:0,Duration:999999,ShowParticles:0b},{Id:12,Amplifier:0,Duration:999999,ShowParticles:0b}]}
summon armor_stand ~ ~ ~ {Marker:1b,Invisible:1b,Tags:["PVEArcaneBatteryAnchor"]}
function rb:pve/buildings/arcane_battery_build
tellraw @a [{"text":"[Defense] ","color":"blue","bold":true},{"text":"Arcane Battery deployed. Crouch-interact empty-handed to discharge stored mana.","color":"light_purple"}]
playsound minecraft:block.beacon.activate master @a ~ ~ ~ 2 1.1
playsound minecraft:block.amethyst_block.chime master @a ~ ~ ~ 1.8 0.65
kill @s
