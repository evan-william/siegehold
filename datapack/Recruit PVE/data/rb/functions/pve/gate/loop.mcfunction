execute as @e[type=pig,tag=PVEGate,limit=1] store result score Gate GateTracker run data get entity @s Health
execute at @e[type=pig,tag=PVEGate,limit=1] unless entity @e[type=sheep,tag=PVEGate,distance=..1,limit=1] run summon sheep ~ ~ ~ {CustomName:'{"text":"Castle Gate","color":"aqua","bold":true}',CustomNameVisible:0b,Tags:["PVEGate","PVEGateMigrated"],NoAI:1b,Invisible:1b,Silent:1b,DeathLootTable:"minecraft:empty",Health:1000f,Attributes:[{Name:"generic.max_health",Base:1000.0d}]}
execute as @e[type=sheep,tag=PVEGate,tag=PVEGateMigrated,tag=!PVEGateReady,limit=1] store result entity @s Health float 1 run scoreboard players get Gate GateTracker
kill @e[type=pig,tag=PVEGate]
execute as @e[type=pig,tag=PVESideGate,limit=1] store result score SideGate GateTracker run data get entity @s Health
execute at @e[type=pig,tag=PVESideGate,limit=1] unless entity @e[type=sheep,tag=PVESideGate,distance=..1,limit=1] run summon sheep ~ ~ ~ {CustomName:'{"text":"Side Gate","color":"aqua","bold":true}',CustomNameVisible:0b,Tags:["PVESideGate","PVESideGateMigrated"],NoAI:1b,Invisible:1b,Silent:1b,DeathLootTable:"minecraft:empty",Health:750f,Attributes:[{Name:"generic.max_health",Base:750.0d}]}
execute as @e[type=sheep,tag=PVESideGate,tag=PVESideGateMigrated,tag=!PVESideGateReady,limit=1] store result entity @s Health float 1 run scoreboard players get SideGate GateTracker
kill @e[type=pig,tag=PVESideGate]
kill @e[type=pig,tag=PVEGateLure]
kill @e[type=pig,tag=PVESideGateLure]
tag @e[tag=PVEGate] add PVEGateActive
execute as @e[type=sheep,tag=PVEGate,tag=!PVEGateReady] run attribute @s minecraft:generic.max_health base set 1000
execute as @e[type=sheep,tag=PVEGate,tag=!PVEGateReady] run data merge entity @s {NoAI:1b,Invisible:1b,CustomNameVisible:0b,Silent:1b,DeathLootTable:"minecraft:empty"}
execute at @e[type=sheep,tag=PVEGate,tag=!PVEGateReady] run kill @e[type=armor_stand,tag=PVEGateAnchor,distance=..2]
execute at @e[type=sheep,tag=PVEGate,tag=!PVEGateReady] run summon armor_stand ~ ~ ~ {Marker:1b,Invisible:1b,Tags:["PVEGateAnchor"],CustomName:'{"text":"Castle Gate"}'}
execute at @e[type=sheep,tag=PVEGate,tag=!PVEGateReady] unless entity @e[tag=PVEGateLure,distance=..2,limit=1] run summon sheep ~ ~ ~ {CustomName:'{"text":"Castle Gate Lure","color":"aqua"}',CustomNameVisible:0b,Tags:["PVEGateLure"],NoAI:1b,Invisible:1b,Silent:1b,DeathLootTable:"minecraft:empty",Health:1000f,Attributes:[{Name:"generic.max_health",Base:1000.0d}]}
tag @e[type=sheep,tag=PVEGate,tag=!PVEGateReady] add PVEGateReady
execute at @e[type=sheep,tag=PVEGate,limit=1] unless entity @e[type=sheep,tag=PVEGateLure,distance=..2,limit=1] run summon sheep ~ ~ ~ {CustomName:'{"text":"Castle Gate Lure","color":"aqua"}',CustomNameVisible:0b,Tags:["PVEGateLure"],NoAI:1b,Invisible:1b,Silent:1b,DeathLootTable:"minecraft:empty",Health:1000f,Attributes:[{Name:"generic.max_health",Base:1000.0d}]}
team join Defender @e[type=sheep,tag=PVEGate]
execute unless score #GateBreached PVE matches 1.. run team join Defender @e[type=sheep,tag=PVEGateLure]
execute if score #GateBreached PVE matches 1.. if entity @e[type=sheep,tag=PVEGateLure,team=Defender,limit=1] run team leave @e[type=sheep,tag=PVEGateLure,team=Defender]
execute as @e[type=sheep,tag=PVEGateLure] run attribute @s minecraft:generic.max_health base set 1000
execute as @e[type=sheep,tag=PVEGateLure] run data merge entity @s {Invulnerable:0b,Invisible:1b,NoAI:1b,Silent:1b}
effect give @e[type=sheep,tag=PVEGate] minecraft:invisibility 10 0 true
effect give @e[type=sheep,tag=PVEGateLure] minecraft:invisibility 10 0 true
effect give @e[type=sheep,tag=PVEGate] minecraft:resistance 2 3 true
effect give @e[type=sheep,tag=PVEGateLure] minecraft:resistance 2 4 true
execute as @e[type=sheep,tag=PVEGate,limit=1] store result score Gate GateTracker run data get entity @s Health
execute as @e[type=sheep,tag=PVEGate,limit=1] at @s if score #GateBreached PVE matches 0 if score Gate GateTracker matches ..1 run function rb:pve/gate/breached
execute as @e[type=sheep,tag=PVEGateLure,limit=1] store result score #GateLureHealth PVE run data get entity @s Health
execute as @e[type=sheep,tag=PVEGateLure,limit=1] at @s if score #GateBreached PVE matches 0 if score #GateLureHealth PVE matches ..1 run function rb:pve/gate/breached
execute as @e[type=sheep,tag=PVESideGate,tag=!PVESideGateReady] run attribute @s minecraft:generic.max_health base set 750
execute as @e[type=sheep,tag=PVESideGate,tag=!PVESideGateReady] run data merge entity @s {NoAI:1b,Invisible:1b,CustomNameVisible:0b,Silent:1b,DeathLootTable:"minecraft:empty"}
execute at @e[type=sheep,tag=PVESideGate,tag=!PVESideGateReady] run kill @e[type=armor_stand,tag=PVESideGateAnchor,distance=..2]
execute at @e[type=sheep,tag=PVESideGate,tag=!PVESideGateReady] run summon armor_stand ~ ~ ~ {Marker:1b,Invisible:1b,Tags:["PVESideGateAnchor"],CustomName:'{"text":"Side Gate"}'}
execute at @e[type=sheep,tag=PVESideGate,tag=!PVESideGateReady] unless entity @e[tag=PVESideGateLure,distance=..2,limit=1] run summon sheep ~ ~ ~ {CustomName:'{"text":"Side Gate Lure","color":"aqua"}',CustomNameVisible:0b,Tags:["PVESideGateLure"],NoAI:1b,Invisible:1b,Silent:1b,DeathLootTable:"minecraft:empty",Health:1000f,Attributes:[{Name:"generic.max_health",Base:1000.0d}]}
tag @e[type=sheep,tag=PVESideGate,tag=!PVESideGateReady] add PVESideGateReady
team join Defender @e[type=sheep,tag=PVESideGate]
team join Defender @e[type=sheep,tag=PVESideGateLure]
execute as @e[type=sheep,tag=PVESideGateLure] run attribute @s minecraft:generic.max_health base set 1000
execute as @e[type=sheep,tag=PVESideGateLure] run data merge entity @s {Invulnerable:0b,Invisible:1b,NoAI:1b,Silent:1b}
effect give @e[type=sheep,tag=PVESideGate] minecraft:invisibility 10 0 true
effect give @e[type=sheep,tag=PVESideGateLure] minecraft:invisibility 10 0 true
effect give @e[type=sheep,tag=PVESideGate] minecraft:resistance 2 3 true
effect give @e[type=sheep,tag=PVESideGateLure] minecraft:resistance 2 4 true
execute as @e[type=sheep,tag=PVESideGate,limit=1] store result score SideGate GateTracker run data get entity @s Health
execute as @e[type=sheep,tag=PVESideGate,limit=1] at @s if score #SideGateBreached PVE matches 0 if score SideGate GateTracker matches ..1 run function rb:pve/gate/side_breached
execute as @e[type=sheep,tag=PVESideGateLure,limit=1] store result score #SideGateLureHealth PVE run data get entity @s Health
execute as @e[type=sheep,tag=PVESideGateLure,limit=1] at @s if score #SideGateBreached PVE matches 0 if score #SideGateLureHealth PVE matches ..1 run function rb:pve/gate/side_breached
execute if entity @e[tag=PVEGate,limit=1] run psbossbar set rb:pve_gate players @a
execute if entity @e[tag=PVEGate,limit=1] run psbossbar set rb:pve_gate visible true
execute unless entity @e[tag=PVEGate,limit=1] run psbossbar set rb:pve_gate visible false
execute at @e[type=sheep,tag=PVEGate,nbt={HurtTime:10s}] run playsound minecraft:entity.zombie.attack_wooden_door master @a ~ ~ ~ 2.0 1.0
execute at @e[type=sheep,tag=PVEGate,nbt={HurtTime:10s}] run playsound minecraft:block.wood.hit master @a ~ ~ ~ 1.5 0.7
execute at @e[type=sheep,tag=PVEGate,nbt={HurtTime:10s}] run particle block minecraft:stripped_oak_log ~ ~1 ~ 1.3 1.1 1.3 0.12 80 normal
execute at @e[type=sheep,tag=PVESideGate,nbt={HurtTime:10s}] run playsound minecraft:entity.zombie.attack_wooden_door master @a ~ ~ ~ 1.8 0.95
execute at @e[type=sheep,tag=PVESideGate,nbt={HurtTime:10s}] run particle block minecraft:stripped_oak_log ~ ~1 ~ 1.1 0.9 1.1 0.1 55 normal
execute as @e[type=armor_stand,tag=PVEGateAnchor,limit=1] at @s if score #GateBreached PVE matches 0 unless entity @e[type=sheep,tag=PVEGate,distance=..2,limit=1] run function rb:pve/gate/breached
execute as @e[type=armor_stand,tag=PVESideGateAnchor,limit=1] at @s if score #SideGateBreached PVE matches 0 unless entity @e[type=sheep,tag=PVESideGate,distance=..2,limit=1] run function rb:pve/gate/side_breached
execute if score #GateBreached PVE matches 1 unless entity @e[type=sheep,tag=PVEGateLure,limit=1] unless score #GateRespawnDelay PVE_Timer matches 1.. run scoreboard players set #GateRespawnDelay PVE_Timer 1
execute if score #GateRespawnDelay PVE_Timer matches 1.. run scoreboard players add #GateRespawnDelay PVE_Timer 1
execute if score #GateRespawnDelay PVE_Timer matches 40.. as @e[type=armor_stand,tag=PVEGateAnchor,limit=1] at @s run function rb:pve/gate/respawn_main_lure
execute if score #GateRespawnDelay PVE_Timer matches 40.. run scoreboard players set #GateRespawnDelay PVE_Timer 0
execute if score #SideGateBreached PVE matches 1 unless entity @e[type=sheep,tag=PVESideGateLure,limit=1] unless score #SideGateRespawnDelay PVE_Timer matches 1.. run scoreboard players set #SideGateRespawnDelay PVE_Timer 1
execute if score #SideGateRespawnDelay PVE_Timer matches 1.. run scoreboard players add #SideGateRespawnDelay PVE_Timer 1
execute if score #SideGateRespawnDelay PVE_Timer matches 40.. as @e[type=armor_stand,tag=PVESideGateAnchor,limit=1] at @s run function rb:pve/gate/respawn_side_lure
execute if score #SideGateRespawnDelay PVE_Timer matches 40.. run scoreboard players set #SideGateRespawnDelay PVE_Timer 0
execute if score #GateBreached PVE matches 1 run scoreboard players add #GateHandoffTick PVE_Timer 1
execute if score #GateBreached PVE matches 1 if score #GateHandoffTick PVE_Timer matches 5.. at @e[type=sheep,tag=PVEGateLure,limit=1] if entity @e[tag=PVEEnemy,tag=!PVESideEnemy,tag=!PVEFlankerExtraEnemy,tag=!PVEMainGateRelayed,distance=..12,limit=1] run function rb:pve/gate/handoff_main_lure
execute if score #GateBreached PVE matches 1 if score #GateHandoffTick PVE_Timer matches 5.. run scoreboard players set #GateHandoffTick PVE_Timer 0
execute if score #SideGateBreached PVE matches 1 run scoreboard players add #SideGateHandoffTick PVE_Timer 1
execute if score #SideGateBreached PVE matches 1 if score #SideGateHandoffTick PVE_Timer matches 80.. run function rb:pve/gate/handoff_side_lure
execute if score #SideGateBreached PVE matches 1 if score #SideGateHandoffTick PVE_Timer matches 80.. run scoreboard players set #SideGateHandoffTick PVE_Timer 0
execute as @e[tag=PVEEnemy,tag=!PVESideEnemy,tag=PVEMainGateReached,tag=PVERanged] at @s unless entity @e[tag=PVEGate,limit=1] if entity @e[tag=PVEKing,distance=5..30,limit=1] facing entity @e[tag=PVEKing,limit=1,sort=nearest] eyes run tp @s ~ ~ ~ ~ ~
execute as @e[tag=PVESideEnemy,tag=PVESideGateReached,tag=PVERanged] at @s unless entity @e[tag=PVESideGate,limit=1] if entity @e[tag=PVEKing,distance=5..30,limit=1] facing entity @e[tag=PVEKing,limit=1,sort=nearest] eyes run tp @s ~ ~ ~ ~ ~
execute as @e[tag=PVEEnemy,tag=!PVESideEnemy,tag=PVEMainGateReached,tag=!PVEFlying] at @s unless entity @e[tag=PVEGate,limit=1] if block ^ ^ ^1 minecraft:oak_door run setblock ^ ^ ^1 air destroy
execute as @e[tag=PVEEnemy,tag=!PVESideEnemy,tag=PVEMainGateReached,tag=!PVEFlying] at @s unless entity @e[tag=PVEGate,limit=1] if block ^ ^ ^1 minecraft:spruce_door run setblock ^ ^ ^1 air destroy
execute as @e[tag=PVEEnemy,tag=!PVESideEnemy,tag=PVEMainGateReached,tag=!PVEFlying] at @s unless entity @e[tag=PVEGate,limit=1] if block ^ ^ ^1 minecraft:dark_oak_door run setblock ^ ^ ^1 air destroy
execute as @e[tag=PVESideEnemy,tag=PVESideGateReached,tag=!PVEFlying] at @s unless entity @e[tag=PVESideGate,limit=1] if block ^ ^ ^1 minecraft:oak_door run setblock ^ ^ ^1 air destroy
execute as @e[tag=PVESideEnemy,tag=PVESideGateReached,tag=!PVEFlying] at @s unless entity @e[tag=PVESideGate,limit=1] if block ^ ^ ^1 minecraft:spruce_door run setblock ^ ^ ^1 air destroy
execute as @e[tag=PVESideEnemy,tag=PVESideGateReached,tag=!PVEFlying] at @s unless entity @e[tag=PVESideGate,limit=1] if block ^ ^ ^1 minecraft:dark_oak_door run setblock ^ ^ ^1 air destroy
scoreboard players add #GateAttackTick PVE_Timer 1
execute if score #GateAttackTick PVE_Timer matches 20.. run function rb:pve/gate/attack_tick
execute if score #GateAttackTick PVE_Timer matches 20.. run scoreboard players set #GateAttackTick PVE_Timer 0
