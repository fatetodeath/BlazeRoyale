package lol.blazezroyale.mapart;

import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.party.PartyStatus;
import org.bukkit.entity.Player;

public final class PartyReport {
   private PartyReport() {
   }

   // $VF: Unable to simplify switch on enum
   // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
   public static boolean report(RoyalePlugin var0, Player var1, PartyStatus var2, String var3) {
      switch (var2) {
         case OK:
            return true;
         case CLOSED:
            var0.messages().send(var1, "team-closed");
            break;
         case SOLO:
            var0.messages().send(var1, "team-solo");
            break;
         case FULL:
            var0.messages().send(var1, "team-full");
            break;
         case ALREADY:
            var0.messages().send(var1, "team-already");
            break;
         case SELF:
            var0.messages().send(var1, "team-self");
            break;
         case NO_INVITE:
            var0.messages().send(var1, "team-no-invite", "{player}", var3);
            break;
         case NOT_LEADER:
            var0.messages().send(var1, "team-not-leader");
            break;
         case NONE:
            var0.messages().send(var1, "team-none");
      }

      return false;
   }
}
