execute if score #ResumeOnJoin PVE matches 1 run schedule function rb:pve/events/pick 20t replace
execute unless score #ResumeOnJoin PVE matches 1 run function rb:pve/events/resolve_roll
