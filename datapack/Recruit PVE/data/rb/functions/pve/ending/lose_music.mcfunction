# Minecraft sound volume mostly increases audible radius, so this is layered per-player
# across multiple channels to make the defeat track hit much harder.
execute as @a at @s run stopsound @s master battlemusic:battle_lost
execute as @a at @s run stopsound @s music battlemusic:battle_lost
execute as @a at @s run stopsound @s record battlemusic:battle_lost
execute as @a at @s run stopsound @s player battlemusic:battle_lost
execute as @a at @s run stopsound @s ambient battlemusic:battle_lost
execute as @a at @s run stopsound @s voice battlemusic:battle_lost
execute as @a at @s run playsound battlemusic:battle_lost master @s ~ ~ ~ 1000000 0.5
execute as @a at @s run playsound battlemusic:battle_lost music @s ~ ~ ~ 1000000 0.5
execute as @a at @s run playsound battlemusic:battle_lost record @s ~ ~ ~ 1000000 0.5
execute as @a at @s run playsound battlemusic:battle_lost player @s ~ ~ ~ 1000000 0.5
execute as @a at @s run playsound battlemusic:battle_lost ambient @s ~ ~ ~ 1000000 0.5
execute as @a at @s run playsound battlemusic:battle_lost voice @s ~ ~ ~ 1000000 0.5
