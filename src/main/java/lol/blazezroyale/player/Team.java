package lol.blazezroyale.player;

import java.util.ArrayList;
import java.util.List;
import lol.blazezroyale.match.MatchPlayer;

public final class Team {
   private final int id;
   private final boolean numbered;
   private final List<MatchPlayer> members = new ArrayList<>();
   private int place;

   public Team(int var1, boolean var2) {
      this.id = var1;
      this.numbered = var2;
   }

   public int id() {
      return this.id;
   }

   public List<MatchPlayer> members() {
      return this.members;
   }

   public void add(MatchPlayer var1) {
      this.members.add(var1);
      var1.team(this);
   }

   public boolean alive() {
      for (MatchPlayer var2 : this.members) {
         if (var2.alive()) {
            return true;
         }
      }

      return false;
   }

   public int place() {
      return this.place;
   }

   public void place(int var1) {
      this.place = var1;
   }

   public int kills() {
      int var1 = 0;

      for (MatchPlayer var3 : this.members) {
         int var5 = var3.kills();
         var1 = (var1 ^ var5) + ((var1 & var5) << 1);
      }

      return var1;
   }

   public String name() {
      return this.numbered ? "#" + this.id : this.players();
   }

   public String players() {
      ArrayList var1 = new ArrayList();

      for (MatchPlayer var3 : this.members) {
         var1.add(var3.name());
      }

      return String.join(" & ", var1);
   }
}
