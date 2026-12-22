execute as @e[tag=PVESideEnemy,tag=!PVERanged,tag=!PVEFlying] at @s if entity @e[tag=PVESideGate,distance=..5,limit=1] facing entity @e[tag=PVESideGate,distance=..5,limit=1] eyes run tp @s ~ ~ ~ ~ ~
execute as @e[tag=PVESideEnemy,tag=!PVERanged,tag=!PVEFlying] at @s if entity @e[tag=PVESideGate,distance=..5,limit=1] run effect give @s minecraft:slowness 2 4 true
execute as @e[tag=PVESideEnemy,tag=!PVERanged,tag=!PVEFlying] at @s if entity @e[tag=PVESideGate,distance=..5,limit=1] run playsound minecraft:entity.zombie.attack_wooden_door master @a[distance=..55] ~ ~ ~ 1.4 0.8
execute as @e[tag=PVESideEnemy,tag=!PVERanged,tag=!PVESiege,tag=!PVEBoss,tag=!PVEFlying] at @s if entity @e[tag=PVESideGate,distance=..5,limit=1] run damage @e[tag=PVESideGate,distance=..5,limit=1,sort=nearest] 3 minecraft:generic by @s
execute as @e[tag=PVESideEnemy,tag=PVESiege,tag=!PVEBoss,tag=!PVEFlying] at @s if entity @e[tag=PVESideGate,distance=..6,limit=1] run damage @e[tag=PVESideGate,distance=..6,limit=1,sort=nearest] 7 minecraft:generic by @s
execute as @e[tag=PVESideEnemy,tag=PVERanged] at @s if entity @e[tag=PVESideGate,distance=..22,limit=1] facing entity @e[tag=PVESideGate,distance=..22,limit=1] eyes run tp @s ~ ~ ~ ~ ~
execute as @e[tag=PVESideEnemy,tag=PVERanged,tag=!PVEBoss] at @s if entity @e[tag=PVESideGate,distance=..22,limit=1] run damage @e[tag=PVESideGate,distance=..22,limit=1,sort=nearest] 2 minecraft:arrow by @s
execute as @e[tag=PVESideEnemy,tag=PVEFlying] at @s if entity @e[tag=PVESideGate,distance=..30,limit=1] run damage @e[tag=PVESideGate,distance=..30,limit=1,sort=nearest] 12 minecraft:magic by @s

execute as @e[tag=PVEFlankerExtraEnemy,tag=!PVERanged,tag=!PVEFlying] at @s if entity @e[tag=PVEKing,distance=..3,limit=1] facing entity @e[tag=PVEKing,distance=..3,limit=1] eyes run tp @s ~ ~ ~ ~ ~
execute as @e[tag=PVEFlankerExtraEnemy,tag=!PVERanged,tag=!PVESiege,tag=!PVEBoss,tag=!PVEFlying] at @s if entity @e[tag=PVEKing,distance=..3,limit=1] run damage @e[tag=PVEKing,distance=..3,limit=1,sort=nearest] 3 minecraft:mob_attack by @s
execute as @e[tag=PVEFlankerExtraEnemy,tag=PVESiege,tag=!PVEBoss,tag=!PVEFlying] at @s if entity @e[tag=PVEKing,distance=..4,limit=1] run damage @e[tag=PVEKing,distance=..4,limit=1,sort=nearest] 6 minecraft:mob_attack by @s
execute as @e[tag=PVEFlankerExtraEnemy,tag=PVERanged,tag=!PVEBoss] at @s if entity @e[tag=PVEKing,distance=5..24,limit=1] facing entity @e[tag=PVEKing,distance=5..24,limit=1] eyes run tp @s ~ ~ ~ ~ ~
execute as @e[tag=PVEFlankerExtraEnemy,tag=PVERanged,tag=!PVEBoss] at @s if entity @e[tag=PVEKing,distance=5..24,limit=1] run damage @e[tag=PVEKing,distance=5..24,limit=1,sort=nearest] 2 minecraft:arrow by @s

execute as @e[tag=PVEEnemy,tag=!PVERanged,tag=!PVEFlying] at @s if entity @e[tag=PVEGate,distance=..5,limit=1] facing entity @e[tag=PVEGate,distance=..5,limit=1] eyes run tp @s ~ ~ ~ ~ ~
execute as @e[tag=PVEEnemy,tag=!PVERanged,tag=!PVEFlying] at @s if entity @e[tag=PVEGate,distance=..5,limit=1] run effect give @s minecraft:slowness 2 4 true
execute as @e[tag=PVEEnemy,tag=!PVERanged,tag=!PVEFlying] at @s if entity @e[tag=PVEGate,distance=..5,limit=1] run playsound minecraft:entity.zombie.attack_wooden_door master @a[distance=..55] ~ ~ ~ 1.5 0.75
execute as @e[tag=PVEEnemy,tag=!PVERanged,tag=!PVEFlying] at @s if entity @e[tag=PVEGate,distance=..5,limit=1] run particle block minecraft:oak_planks ~ ~1 ~ 0.6 0.8 0.6 0.08 18 normal
execute as @e[tag=PVEEnemy,tag=!PVERanged,tag=!PVESiege,tag=!PVEBoss,tag=!PVEFlying] at @s if entity @e[tag=PVEGate,distance=..5,limit=1] run damage @e[tag=PVEGate,distance=..5,limit=1,sort=nearest] 3 minecraft:generic by @s
execute as @e[tag=PVEEnemy,tag=PVESiege,tag=!PVEBoss,tag=!PVEFlying] at @s if entity @e[tag=PVEGate,distance=..6,limit=1] run damage @e[tag=PVEGate,distance=..6,limit=1,sort=nearest] 8 minecraft:generic by @s
execute as @e[tag=PVEEnemy,tag=PVEBoss,tag=!PVEFlying] at @s if entity @e[tag=PVEGate,distance=..7,limit=1] run damage @e[tag=PVEGate,distance=..7,limit=1,sort=nearest] 15 minecraft:generic by @s

execute as @e[tag=PVEEnemy,tag=!PVERanged,tag=!PVEFlying] at @s if entity @e[tag=PVEDefender,tag=!PVEBuilding,tag=!PVEKing,distance=..3,limit=1] run playsound minecraft:entity.player.attack.strong master @a[distance=..45] ~ ~ ~ 1.1 0.8
execute as @e[tag=PVEEnemy,tag=!PVERanged,tag=!PVESiege,tag=!PVEBoss,tag=!PVEFlying] at @s if entity @e[tag=PVEDefender,tag=!PVEBuilding,tag=!PVEKing,distance=..3,limit=1] run damage @e[tag=PVEDefender,tag=!PVEBuilding,tag=!PVEKing,distance=..3,limit=1,sort=nearest] 3 minecraft:mob_attack by @s
execute as @e[tag=PVEEnemy,tag=PVESiege,tag=!PVEBoss,tag=!PVEFlying] at @s if entity @e[tag=PVEDefender,tag=!PVEBuilding,tag=!PVEKing,distance=..4,limit=1] run damage @e[tag=PVEDefender,tag=!PVEBuilding,tag=!PVEKing,distance=..4,limit=1,sort=nearest] 6 minecraft:mob_attack by @s
execute as @e[tag=PVEEnemy,tag=PVEBoss,tag=!PVEFlying] at @s if entity @e[tag=PVEDefender,tag=!PVEBuilding,tag=!PVEKing,distance=..5,limit=1] run damage @e[tag=PVEDefender,tag=!PVEBuilding,tag=!PVEKing,distance=..5,limit=1,sort=nearest] 10 minecraft:mob_attack by @s

execute as @e[tag=PVEEnemy,tag=PVERanged] at @s if entity @e[tag=PVEGate,distance=..22,limit=1] facing entity @e[tag=PVEGate,distance=..22,limit=1] eyes run tp @s ~ ~ ~ ~ ~
execute as @e[tag=PVEEnemy,tag=PVERanged] at @s if entity @e[tag=PVEGate,distance=..22,limit=1] run effect give @s minecraft:slowness 2 3 true
execute as @e[tag=PVEEnemy,tag=PVERanged] at @s if entity @e[tag=PVEGate,distance=..22,limit=1] run playsound minecraft:entity.skeleton.shoot master @a[distance=..55] ~ ~ ~ 1.1 0.9
execute as @e[tag=PVEEnemy,tag=PVERanged] at @s if entity @e[tag=PVEGate,distance=..22,limit=1] run particle minecraft:crit ^ ^1.4 ^1.4 0.15 0.15 0.15 0.08 16 normal
execute as @e[tag=PVEEnemy,tag=PVERanged,tag=!PVEBoss] at @s if entity @e[tag=PVEGate,distance=..22,limit=1] run damage @e[tag=PVEGate,distance=..22,limit=1,sort=nearest] 2 minecraft:arrow by @s
execute as @e[tag=PVEEnemy,tag=PVERanged,tag=PVEBoss] at @s if entity @e[tag=PVEGate,distance=..28,limit=1] run damage @e[tag=PVEGate,distance=..28,limit=1,sort=nearest] 10 minecraft:magic by @s
execute as @e[tag=PVEEnemy,tag=PVERanged] at @s if entity @e[tag=PVEDefender,tag=!PVEBuilding,tag=!PVEKing,distance=4..24,limit=1] facing entity @e[tag=PVEDefender,tag=!PVEBuilding,tag=!PVEKing,distance=4..24,limit=1,sort=nearest] eyes run tp @s ~ ~ ~ ~ ~
execute as @e[tag=PVEEnemy,tag=PVERanged] at @s if entity @e[tag=PVEDefender,tag=!PVEBuilding,tag=!PVEKing,distance=4..24,limit=1] run playsound minecraft:entity.skeleton.shoot master @a[distance=..55] ~ ~ ~ 1.0 1.05
execute as @e[tag=PVEEnemy,tag=PVERanged] at @s if entity @e[tag=PVEDefender,tag=!PVEBuilding,tag=!PVEKing,distance=4..24,limit=1] run particle minecraft:crit ^ ^1.4 ^1.4 0.15 0.15 0.15 0.08 12 normal
execute as @e[tag=PVEEnemy,tag=PVERanged,tag=!PVEBoss] at @s if entity @e[tag=PVEDefender,tag=!PVEBuilding,tag=!PVEKing,distance=4..24,limit=1] run damage @e[tag=PVEDefender,tag=!PVEBuilding,tag=!PVEKing,distance=4..24,limit=1,sort=nearest] 3 minecraft:arrow by @s
execute as @e[tag=PVEEnemy,tag=PVERanged,tag=PVEBoss] at @s if entity @e[tag=PVEDefender,tag=!PVEBuilding,tag=!PVEKing,distance=4..30,limit=1] run damage @e[tag=PVEDefender,tag=!PVEBuilding,tag=!PVEKing,distance=4..30,limit=1,sort=nearest] 8 minecraft:magic by @s

execute as @e[tag=PVEEnemy,tag=PVEFlying] at @s if entity @e[tag=PVEGate,distance=..35,limit=1] run playsound minecraft:entity.ender_dragon.growl master @a[distance=..80] ~ ~ ~ 1.4 0.7
execute as @e[tag=PVEEnemy,tag=PVEFlying] at @s if entity @e[tag=PVEGate,distance=..35,limit=1] run damage @e[tag=PVEGate,distance=..35,limit=1,sort=nearest] 18 minecraft:magic by @s
execute as @e[tag=PVEEnemy,tag=PVEFlying] at @s if entity @e[tag=PVEDefender,tag=!PVEBuilding,distance=..35,limit=1] run damage @e[tag=PVEDefender,tag=!PVEBuilding,distance=..35,limit=1,sort=nearest] 12 minecraft:magic by @s

# Wave mobs can also break Defender buildings and camps.
execute as @e[tag=PVEEnemy,tag=!PVERanged,tag=!PVEFlying] at @s if entity @e[tag=PVEBuilding,distance=..3,limit=1] run playsound minecraft:entity.zombie.attack_wooden_door master @a[distance=..55] ~ ~ ~ 1.2 0.85
execute as @e[tag=PVEEnemy,tag=!PVERanged,tag=!PVEFlying] at @s if entity @e[tag=PVEBuilding,distance=..3,limit=1] run particle block minecraft:oak_planks ~ ~1 ~ 0.45 0.45 0.45 0.08 16 normal
execute as @e[tag=PVEEnemy,tag=!PVERanged,tag=!PVESiege,tag=!PVEBoss,tag=!PVEFlying] at @s if entity @e[tag=PVEBuilding,distance=..3,limit=1] run damage @e[tag=PVEBuilding,distance=..3,limit=1,sort=nearest] 2 minecraft:generic by @s
execute as @e[tag=PVEEnemy,tag=PVESiege,tag=!PVEBoss,tag=!PVEFlying] at @s if entity @e[tag=PVEBuilding,distance=..4,limit=1] run damage @e[tag=PVEBuilding,distance=..4,limit=1,sort=nearest] 5 minecraft:generic by @s
execute as @e[tag=PVEEnemy,tag=PVEBoss,tag=!PVEFlying] at @s if entity @e[tag=PVEBuilding,distance=..5,limit=1] run damage @e[tag=PVEBuilding,distance=..5,limit=1,sort=nearest] 8 minecraft:generic by @s

# After the gate falls, attackers focus the King wherever he is inside the loaded castle.
execute as @e[tag=PVEEnemy,tag=!PVESideEnemy,tag=PVEMainGateReached,tag=!PVERanged,tag=!PVEFlying] at @s unless entity @e[tag=PVEGate,limit=1] if entity @e[tag=PVEKing,distance=..3,limit=1] run playsound minecraft:entity.player.attack.strong master @a[distance=..45] ~ ~ ~ 1.3 0.75
execute as @e[tag=PVEEnemy,tag=!PVESideEnemy,tag=PVEMainGateReached,tag=!PVERanged,tag=!PVESiege,tag=!PVEBoss,tag=!PVEFlying] at @s unless entity @e[tag=PVEGate,limit=1] if entity @e[tag=PVEKing,distance=..3,limit=1] run damage @e[tag=PVEKing,distance=..3,limit=1,sort=nearest] 4 minecraft:mob_attack by @s
execute as @e[tag=PVEEnemy,tag=!PVESideEnemy,tag=PVEMainGateReached,tag=PVESiege,tag=!PVEBoss,tag=!PVEFlying] at @s unless entity @e[tag=PVEGate,limit=1] if entity @e[tag=PVEKing,distance=..4,limit=1] run damage @e[tag=PVEKing,distance=..4,limit=1,sort=nearest] 9 minecraft:mob_attack by @s
execute as @e[tag=PVEEnemy,tag=!PVESideEnemy,tag=PVEMainGateReached,tag=PVEBoss,tag=!PVEFlying] at @s unless entity @e[tag=PVEGate,limit=1] if entity @e[tag=PVEKing,distance=..5,limit=1] run damage @e[tag=PVEKing,distance=..5,limit=1,sort=nearest] 14 minecraft:mob_attack by @s
execute as @e[tag=PVEEnemy,tag=!PVESideEnemy,tag=PVEMainGateReached,tag=PVERanged,tag=!PVEBoss] at @s unless entity @e[tag=PVEGate,limit=1] if entity @e[tag=PVEKing,distance=5..28,limit=1] run playsound minecraft:entity.skeleton.shoot master @a[distance=..55] ~ ~ ~ 1.1 1.0
execute as @e[tag=PVEEnemy,tag=!PVESideEnemy,tag=PVEMainGateReached,tag=PVERanged,tag=!PVEBoss] at @s unless entity @e[tag=PVEGate,limit=1] if entity @e[tag=PVEKing,distance=5..28,limit=1] run particle minecraft:crit ^ ^1.4 ^1.4 0.15 0.15 0.15 0.08 14 normal
execute as @e[tag=PVEEnemy,tag=!PVESideEnemy,tag=PVEMainGateReached,tag=PVERanged,tag=!PVEBoss] at @s unless entity @e[tag=PVEGate,limit=1] if entity @e[tag=PVEKing,distance=5..28,limit=1] run damage @e[tag=PVEKing,distance=5..28,limit=1,sort=nearest] 3 minecraft:arrow by @s
execute as @e[tag=PVEEnemy,tag=!PVESideEnemy,tag=PVEMainGateReached,tag=PVEBoss] at @s unless entity @e[tag=PVEGate,limit=1] if entity @e[tag=PVEKing,distance=5..35,limit=1] run damage @e[tag=PVEKing,distance=5..35,limit=1,sort=nearest] 10 minecraft:magic by @s
execute as @e[tag=PVESideEnemy,tag=!PVERanged,tag=!PVESiege,tag=!PVEBoss,tag=!PVEFlying] at @s unless entity @e[tag=PVESideGate,limit=1] if entity @e[tag=PVEKing,distance=..3,limit=1] run damage @e[tag=PVEKing,distance=..3,limit=1,sort=nearest] 3 minecraft:mob_attack by @s
execute as @e[tag=PVESideEnemy,tag=PVESiege,tag=!PVEBoss,tag=!PVEFlying] at @s unless entity @e[tag=PVESideGate,limit=1] if entity @e[tag=PVEKing,distance=..4,limit=1] run damage @e[tag=PVEKing,distance=..4,limit=1,sort=nearest] 7 minecraft:mob_attack by @s
execute as @e[tag=PVESideEnemy,tag=PVERanged,tag=!PVEBoss] at @s unless entity @e[tag=PVESideGate,limit=1] if entity @e[tag=PVEKing,distance=5..24,limit=1] run damage @e[tag=PVEKing,distance=5..24,limit=1,sort=nearest] 2 minecraft:arrow by @s
