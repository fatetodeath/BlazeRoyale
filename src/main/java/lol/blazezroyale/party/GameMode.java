package lol.blazezroyale.party;

import java.util.List;

public record GameMode(String id, String name, int teamSize, List<String> pool) {
   public boolean random() {
      return !this.pool.isEmpty();
   }
}
