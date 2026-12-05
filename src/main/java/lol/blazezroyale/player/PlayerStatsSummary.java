package lol.blazezroyale.player;

import java.util.UUID;

public record PlayerStatsSummary(
   UUID uuid, String name, int coins, int rating, int wins, int kills, int deaths, int games, int reboots, int xp, String owned, String selected
) {
}
