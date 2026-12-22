title @a times 10 100 20
title @a title {"text":"SIEGE PVE GUIDE","color":"gold","bold":true}
title @a subtitle {"text":"Setup markers, start waves, defend the king.","color":"yellow"}
tellraw @a [{"text":"\n========== ","color":"dark_gray"},{"text":"SIEGE PVE START GUIDE","color":"gold","bold":true},{"text":" ==========\n","color":"dark_gray"}]
tellraw @a [{"text":"1. Setup: ","color":"yellow","bold":true},{"text":"/reload","color":"aqua"},{"text":" then ","color":"gray"},{"text":"/function rb:rbsetup","color":"green"},{"text":" for setup + tools, or ","color":"gray"},{"text":"/function rb:setup","color":"green"},{"text":" for scoreboard only.","color":"gray"}]
tellraw @a [{"text":"2. Teams: ","color":"yellow","bold":true},{"text":"Players join ","color":"gray"},{"text":"Defender","color":"blue","bold":true},{"text":". Enemy waves use ","color":"gray"},{"text":"Attacker","color":"red","bold":true},{"text":".","color":"gray"}]
tellraw @a [{"text":"3. Marker tools: ","color":"yellow","bold":true},{"text":"/function rb:pve/tools/get_all_tools","color":"green"},{"text":" gives setup and merchant markers.","color":"gray"}]
tellraw @a [{"text":"3b. Armory markers: ","color":"yellow","bold":true},{"text":"/function rb:pve/tools/get_armory_master_box","color":"green"},{"text":" gives Armory Master A-H markers.","color":"gray"}]
tellraw @a [{"text":"4. Build map: ","color":"yellow","bold":true},{"text":"Place markers anywhere. This makes the mode portable to any castle map.","color":"gray"}]
tellraw @a [{"text":"5. Shops: ","color":"yellow","bold":true},{"text":"Quartermaster, Building Merchant, Tool Merchant, Supply Merchant, Trap Merchant, Milk Merchant, Siege Master, Armory, Enchanter, Chef, Alchemist, Horse, Fletcher, Magic Scroll, Mythic Forge, Goods, Alliance Envoy, Camp Master, and Specialist Merchant are available.","color":"gray"}]
tellraw @a [{"text":"6. Classes: ","color":"yellow","bold":true},{"text":"/function rb:classes/list","color":"gold"},{"text":" then choose a player kit. PVE class kits do not include recruit/name-tag boxes.","color":"gray"}]
tellraw @a [{"text":"6a. Difficulty: ","color":"yellow","bold":true},{"text":"/function rb:setdifficulty/easy|normal|hard|insane|profesional","color":"green"},{"text":" changes wave scaling.","color":"gray"}]
tellraw @a [{"text":"6b. Random events: ","color":"yellow","bold":true},{"text":"/function rb:randomevent/set_normal|set_fast|set_ultra|set_madness","color":"green"},{"text":" controls extra PVE events.","color":"gray"}]
tellraw @a [{"text":"6c. Random class draft: ","color":"yellow","bold":true},{"text":"When the 3-2-1 countdown ends, each Defender gets one random class kit box from the full class pool.","color":"gray"}]
tellraw @a [{"text":"6d. Neutral reinforcements: ","color":"green","bold":true},{"text":"Green allied armies can arrive from Spawn C. Higher waves unlock bigger companies.","color":"gray"}]
tellraw @a [{"text":"7. Enemy lure: ","color":"yellow","bold":true},{"text":"Mobs use target-lure AI toward defenders, the gate, then the king. Path markers are legacy/debug only and are not needed.","color":"gray"}]
tellraw @a [{"text":"8. Start: ","color":"red","bold":true},{"text":"/function rb:start_game","color":"red","bold":true},{"text":" begins 100 compressed siege waves.","color":"gray"}]
tellraw @a [{"text":"HUD: ","color":"aqua","bold":true},{"text":"Wave, MaxWave, GateHP, King, Emeralds, Threat, Alive, Enemies, and NextWave are shown in the sidebar.","color":"gray"}]
tellraw @a [{"text":"Sidebar fix: ","color":"aqua","bold":true},{"text":"/function rb:pve/status","color":"green"},{"text":" forces the SIEGE PVE scoreboard like PVP status commands.","color":"gray"}]
tellraw @a [{"text":"Enemy debug: ","color":"aqua","bold":true},{"text":"/function rb:pve/debug/enemies","color":"green"},{"text":" makes enemies glow longer. Enemy selector tag is ","color":"gray"},{"text":"PVEEnemy","color":"red"},{"text":".","color":"gray"}]
tellraw @a [{"text":"Gate combat: ","color":"aqua","bold":true},{"text":"Attackers break the gate first. After breach they hunt the King and can break common doors while pushing inside.","color":"gray"}]
tellraw @a [{"text":"============================================\n","color":"dark_gray"}]
execute as @a at @s run playsound minecraft:ui.toast.challenge_complete master @s ~ ~ ~ 10000 1.0
