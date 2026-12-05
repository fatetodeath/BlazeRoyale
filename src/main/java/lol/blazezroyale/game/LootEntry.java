package lol.blazezroyale.game;

import java.util.List;

public record LootEntry(String item, int[] amount, int weight, int max, List<String> enchants) {
}
