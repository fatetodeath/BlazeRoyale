package lol.blazezroyale.player;

import java.util.UUID;
import org.bukkit.Location;

public record Placement(Location location, UUID user, int tick) {
}
