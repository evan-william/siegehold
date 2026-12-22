tag @a remove PVEFearPulse
execute as @a[team=Defender] at @s if entity @e[tag=PVELord,distance=..70] run tag @s add PVEFearPulse
execute as @a[team=Defender] at @s if entity @e[tag=PVEBoss,tag=!PVELord,distance=..58] run tag @s add PVEFearPulse
execute as @a[team=Defender] at @s if entity @e[tag=PVEElite,distance=..40] run tag @s add PVEFearPulse
execute as @a[team=Defender] at @s if entity @e[tag=PVEBattleRam,distance=..42] run tag @s add PVEFearPulse
execute as @a[team=Defender] at @s if entity @e[type=ravager,tag=PVEEnemy,distance=..45] run tag @s add PVEFearPulse
execute as @a[tag=PVEFearPulse] at @s run function rb:pve/atmosphere/fear_pulse
tag @a remove PVEFearPulse
