package com.rabpitz.siegeeventcard;

import net.minecraft.util.RandomSource;

import java.util.List;
import java.util.Map;

final class CompanionDialogue {
    private static final Map<String, List<String>> OPENERS = Map.ofEntries(
            Map.entry("contact", List.of("Contact. %s.", "I've got eyes on %s.", "%s is moving up.", "Watch the approach. It's %s.", "I'm picking up %s.", "There goes %s.", "%s is out in the open.", "Heads up, %s is here.")),
            Map.entry("skill", List.of("Using %s.", "%s is up.", "This is a good spot for %s.", "Going in with %s.", "Got a line for %s.", "%s is ready to go.", "I'll start with %s.", "Here comes %s.")),
            Map.entry("king", List.of("I'm heading for %s.", "%s needs backup.", "They're pressing %s.", "Moving in to cover %s.", "Keep a route open to %s.", "I'm pulling back to %s.", "%s is under pressure.", "I need to get to %s.")),
            Map.entry("guard", List.of("I'm holding here, %s.", "Still on watch, %s.", "All quiet on my side, %s.", "I've got this lane, %s.", "I'm near the defenders, %s.", "I'll stay on the approach, %s.", "Keeping watch from here, %s.", "Route looks clear here, %s.")),
            Map.entry("follow", List.of("I'm with you, %s.", "Ready when you are, %s.", "I'll keep close, %s.", "Lead on, %s.", "I caught up, %s.", "I'll watch our back, %s.", "Still here, %s.", "I'll keep pace, %s.")),
            Map.entry("trade", List.of("I picked up %s.", "Bought %s.", "I got a deal on %s.", "%s is in my pack.", "Grabbed %s from the shop.", "Restocked with %s.", "They had %s in stock.", "That's %s sorted.")),
            Map.entry("build", List.of("Trying %s here.", "I've got a site for %s.", "Putting down %s.", "%s should cover this approach.", "Setting up %s.", "This patch will do for %s.", "Working on %s here.", "Got enough room for %s.")),
            Map.entry("supply", List.of("Sorting out %s.", "Took care of %s.", "I found a spot for %s.", "My pack's better set for %s.", "%s is ready now.", "I had time to deal with %s.", "I've been working on %s.", "I finished with %s.")),
            Map.entry("delivery", List.of("Here you go, %s.", "Got your request, %s.", "I brought it over, %s.", "It's at your feet, %s.", "That's the one you asked for, %s.", "Take it, %s.", "I made it back, %s.", "Handing it over, %s.")),
            Map.entry("kill", List.of("Got %s.", "%s is down.", "I stopped %s.", "That takes care of %s.", "%s is out of the fight.", "I finished %s.", "%s won't make it through.", "That was %s down.")));

    private static final List<String> BATTLE = List.of("", " Watch the left.", " Don't bunch up.", " Keep an exit clear.",
            " Mind the opening.", " Give me a little room.", " Watch the other flank.", " Keep the gate in sight.");
    private static final List<String> CAMP = List.of("", " Keeping some room in my pack.", " I'll check the lane next.",
            " Still watching the road.", " I'll stay within reach.", " We've got a little breathing room.", " I'll be back on watch.", " I'll keep moving after this.");
    private static final List<String> ENDINGS = List.of("", " Stay sharp.", " Keep an eye out.", " Ready when you are.");

    private CompanionDialogue() {}

    static String line(RandomSource random, String scene, String subject) {
        var openers = OPENERS.getOrDefault(scene, OPENERS.get("guard"));
        var notes = switch (scene) { case "contact", "skill", "king", "kill", "guard" -> BATTLE; default -> CAMP; };
        return take(random, openers).formatted(subject) + take(random, notes) + take(random, ENDINGS);
    }

    private static String take(RandomSource random, List<String> options) {
        return options.get(random.nextInt(options.size()));
    }
}
