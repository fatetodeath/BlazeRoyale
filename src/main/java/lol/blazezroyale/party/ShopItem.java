package lol.blazezroyale.party;

import org.bukkit.NamespacedKey;
import org.bukkit.plugin.Plugin;

public final class ShopItem {
   private final NamespacedKey item;
   private final NamespacedKey uses;
   private final NamespacedKey owner;
   private final NamespacedKey ownerName;
   private final NamespacedKey lobby;
   private final NamespacedKey soulbound;
   private final NamespacedKey entity;

   public ShopItem(Plugin var1) {
      this.item = new NamespacedKey(var1, "item");
      this.uses = new NamespacedKey(var1, "uses");
      this.owner = new NamespacedKey(var1, "owner");
      this.ownerName = new NamespacedKey(var1, "owner_name");
      this.lobby = new NamespacedKey(var1, "lobby");
      this.soulbound = new NamespacedKey(var1, "soulbound");
      this.entity = new NamespacedKey(var1, "entity");
   }

   public NamespacedKey item() {
      return this.item;
   }

   public NamespacedKey uses() {
      return this.uses;
   }

   public NamespacedKey owner() {
      return this.owner;
   }

   public NamespacedKey ownerName() {
      return this.ownerName;
   }

   public NamespacedKey lobby() {
      return this.lobby;
   }

   public NamespacedKey soulbound() {
      return this.soulbound;
   }

   public NamespacedKey entity() {
      return this.entity;
   }
}
