scoreboard players reset #ResumeOnJoin PVE
scoreboard players set #Active PVE 1
execute as @e[tag=PVEEnemy] run data merge entity @s {NoAI:0b}
execute as @e[tag=PVEDefender] run data merge entity @s {NoAI:0b}
team join Attacker @e[tag=PVEEnemy]
team join Defender @e[tag=PVEDefender]
team join Defender @e[tag=PVEKing]
team join Defender @e[tag=PVEGate]
team join Defender @e[tag=PVEGateLure]
team join Defender @e[tag=PVESideGate]
team join Defender @e[tag=PVESideGateLure]
