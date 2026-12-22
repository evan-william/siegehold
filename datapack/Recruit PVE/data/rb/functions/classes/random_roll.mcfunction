# Equal-chance random class picker. Rolls 1..512, rerolls anything above the current class count.
scoreboard players set @s RNG 1
execute if predicate rb:chance_50 run scoreboard players add @s RNG 1
execute if predicate rb:chance_50 run scoreboard players add @s RNG 2
execute if predicate rb:chance_50 run scoreboard players add @s RNG 4
execute if predicate rb:chance_50 run scoreboard players add @s RNG 8
execute if predicate rb:chance_50 run scoreboard players add @s RNG 16
execute if predicate rb:chance_50 run scoreboard players add @s RNG 32
execute if predicate rb:chance_50 run scoreboard players add @s RNG 64
execute if predicate rb:chance_50 run scoreboard players add @s RNG 128
execute if predicate rb:chance_50 run scoreboard players add @s RNG 256
execute if score @s RNG matches 288.. run function rb:classes/random_roll
execute unless entity @s[tag=PVERandomClassResolved] if score @s RNG matches 1..287 run function rb:classes/random_dispatch
execute if score @s RNG matches 1..287 run tag @s add PVERandomClassResolved
