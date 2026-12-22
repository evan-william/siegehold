scoreboard players reset #ResumeOnJoin PVE
function rb:pve/music/stop
function rb:pve/events/cancel_roll
scoreboard players set #Active PVE 0
execute as @e[tag=PVEEnemy] run data merge entity @s {NoAI:1b}
execute as @e[tag=PVEDefender] run data merge entity @s {NoAI:1b}
