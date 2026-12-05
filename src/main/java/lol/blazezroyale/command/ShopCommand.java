package lol.blazezroyale.command;

import java.util.List;
import lol.blazez.royale.RoyalePlugin;
import lol.blazez.royale.libs.command.minecraft.command.annotation.Command;
import lol.blazez.royale.libs.command.minecraft.command.annotation.Completer;
import lol.blazez.royale.libs.command.minecraft.command.command.Context;
import lol.blazez.royale.libs.command.minecraft.command.target.CommandTarget;
import lol.blazezroyale.animation.StoreMenu;
import lol.blazezroyale.cosmetic.CosmeticCategory;
import lol.blazezroyale.menu.LayoutMenu;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class ShopCommand {
   private final RoyalePlugin royalePlugin;

   public ShopCommand(@NotNull RoyalePlugin var1) {
      this.royalePlugin = var1;
   }

   @Command(
      name = "shop",
      aliases = {"dailyshop", "itemshop"},
      target = CommandTarget.PLAYER
   )
   public void handleShopCommand(@NotNull Context<Player> var1) {
      new LayoutMenu(this.royalePlugin).open((Player)var1.getSender());
   }

   @Command(
      name = "hats",
      aliases = {"hat"},
      target = CommandTarget.PLAYER
   )
   public void handleHatsCommand(@NotNull Context<Player> var1) {
      new StoreMenu(this.royalePlugin, CosmeticCategory.HATS, 0).open((Player)var1.getSender());
   }

   @Completer(
      name = "shop"
   )
   public List<String> completeShopCommand(@NotNull Context<Player> var1) {
      return List.of();
   }

   @Completer(
      name = "hats"
   )
   public List<String> completeHatsCommand(@NotNull Context<Player> var1) {
      return List.of();
   }
}
