package lol.blazezroyale.party;

import java.util.LinkedHashSet;
import java.util.Set;
import java.util.UUID;

public final class Party {
   public UUID leader;
   public final int number;
   public final LinkedHashSet<UUID> members = new LinkedHashSet<>();

   public Party(UUID var1, int var2) {
      this.leader = var1;
      this.number = var2;
      this.members.add(var1);
   }

   public UUID leader() {
      return this.leader;
   }

   public int number() {
      return this.number;
   }

   public Set<UUID> members() {
      return this.members;
   }
}