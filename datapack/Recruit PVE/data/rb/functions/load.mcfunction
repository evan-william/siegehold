# Initialize a new map only. Saved scores, schedules and chunk tickets survive reloads.
scoreboard objectives add PVE dummy
execute unless score #Active PVE = #Active PVE run function rb:setup
