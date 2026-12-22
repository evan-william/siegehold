execute as @p[team=Defender,distance=..7,limit=1] run scoreboard players add @s PVE_EmeraldSpent 55
defenderstructure legacy_capture 8 2 18
function rb:pve/buildings/item_collector_build
defenderstructure legacy_bind
summon sniffer ~ ~1 ~ {CustomName:'{"text":"Field Item Collector","color":"green","bold":true}',CustomNameVisible:0b,Tags:["PVEItemCollector","PVEItemCollectorFresh","PVEBuilding","PVEDefender"],Team:"Defender",NoAI:1b,Silent:1b,NoGravity:1b,DeathLootTable:"minecraft:empty",ActiveEffects:[{Id:14,Amplifier:0,Duration:999999,ShowParticles:0b},{Id:12,Amplifier:0,Duration:999999,ShowParticles:0b}]}
summon armor_stand ~ ~ ~ {Marker:1b,Invisible:1b,Tags:["PVEItemCollectorAnchor"]}
summon armor_stand ~ ~ ~ {Marker:1b,Invisible:1b,Tags:["PVEItemCollectorTube"]}
summon armor_stand ~ ~3.5 ~ {Marker:1b,Invisible:1b,CustomName:'{"text":"Field Item Collector","color":"green","bold":true}',CustomNameVisible:1b,Tags:["PVEItemCollectorLabel"]}
tellraw @a [{"text":"[Defense] ","color":"blue","bold":true},{"text":"Field Item Collector deployed.","color":"green"}]
playsound minecraft:block.hopper.place master @a ~ ~ ~ 10000 0.9
playsound minecraft:block.amethyst_block.chime master @a ~ ~ ~ 10000 1.2
kill @s
