package lol.blazezroyale.world;

import io.papermc.paper.datacomponent.DataComponentTypes;

public final class AvailabilityCheck {
   private AvailabilityCheck() {
   }

   public static boolean available() {
      try {
         Class.forName("io.papermc.paper.datacomponent.DataComponentTypes");
         DataComponentTypes.class.getField("GLIDER");
         DataComponentTypes.class.getField("EQUIPPABLE");
         return true;
      } catch (Throwable var1) {
         return false;
      }
   }
}
