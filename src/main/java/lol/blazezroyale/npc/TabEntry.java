package lol.blazezroyale.npc;

import java.util.UUID;
import net.kyori.adventure.text.Component;

public record TabEntry(UUID uuid, String name, String teamName, Component prefix, Component suffix, Component listName, String signature, int matchTeam) {
}
