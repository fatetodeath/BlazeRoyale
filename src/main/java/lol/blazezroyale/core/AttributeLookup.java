package lol.blazezroyale.core;

import org.bukkit.NamespacedKey;
import org.bukkit.Registry;
import org.bukkit.attribute.Attribute;

public final class AttributeLookup {
   private AttributeLookup() {
   }

   public static Attribute maxHealthAttribute() {
      Attribute var0 = (Attribute)Registry.ATTRIBUTE.get(NamespacedKey.minecraft("max_health"));
      return var0 != null ? var0 : (Attribute)Registry.ATTRIBUTE.get(NamespacedKey.minecraft("generic.max_health"));
   }
}
