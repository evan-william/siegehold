# Count active match time once per second, including time spent in protected phases.
# A due event waits for normal combat without restarting the timer.
execute if score #EventTimer RB_Event < #EventInterval RB_EventInterval run scoreboard players add #EventTimer RB_Event 20
execute if score #EventTimer RB_Event >= #EventInterval RB_EventInterval unless score #RecruitRaidActive PVE matches 1 if score #EnemyPresent PVE matches 1 run function rb:pve/events/start_elapsed
