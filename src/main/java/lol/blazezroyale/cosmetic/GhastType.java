package lol.blazezroyale.cosmetic;

import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.entity.EntityType;

public final class GhastType {
   private GhastType() {
   }

   public static EntityType happyGhastType() {
      try {
         return (EntityType)Registry.ENTITY_TYPE.get(NamespacedKey.minecraft("happy_ghast"));
      } catch (Throwable var1) {
         return null;
      }
   }
}
