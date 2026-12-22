scoreboard players set #ResumeOnJoin PVE 1
scoreboard players set #Active PVE 0
execute as @e[tag=PVEEnemy] run data merge entity @s {NoAI:1b}
execute as @e[tag=PVEDefender] run data merge entity @s {NoAI:1b}
