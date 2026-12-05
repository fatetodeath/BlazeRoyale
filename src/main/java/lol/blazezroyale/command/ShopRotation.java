package lol.blazezroyale.command;

import java.time.DateTimeException;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.cosmetic.CosmeticCategory;
import lol.blazezroyale.cosmetic.CosmeticItem;
import org.jetbrains.annotations.NotNull;

public final class ShopRotation {
   private final RoyalePlugin royalePlugin;

   public ShopRotation(@NotNull RoyalePlugin var1) {
      this.royalePlugin = var1;
   }

   @NotNull
   public List<CosmeticItem> today() {
      ArrayList var1 = new ArrayList();

      for (CosmeticItem var3 : this.royalePlugin.cosmetics().all(CosmeticCategory.HATS)) {
         if (this.forSale(var3)) {
            var1.add(var3);
         }
      }

      int var4 = Math.max(1, this.royalePlugin.config().getInt("hat-shop.size", 5));
      if (var1.size() <= var4) {
         return var1;
      } else {
         Collections.shuffle(var1, new Random(LocalDate.now(this.zone()).toEpochDay() * -7046029254386353131L));
         return new ArrayList<>(var1.subList(0, var4));
      }
   }

   public boolean inToday(@NotNull CosmeticItem var1) {
      for (CosmeticItem var3 : this.today()) {
         if (var3.id().equals(var1.id())) {
            return true;
         }
      }

      return false;
   }

   public boolean forSale(@NotNull CosmeticItem var1) {
      return var1.category() == CosmeticCategory.HATS && var1.price() > 0 && !var1.reward() && (var1.permission() == null || var1.permission().isBlank());
   }

   public int secondsUntilRefresh() {
      ZonedDateTime var1 = ZonedDateTime.now(this.zone());
      ZonedDateTime var2 = var1.toLocalDate().plusDays(1L).atStartOfDay(this.zone());
      return (int)Math.max(1L, Duration.between(var1, var2).getSeconds());
   }

   @NotNull
   private ZoneId zone() {
      String var1 = this.royalePlugin.config().getString("hat-shop.timezone", "UTC");

      try {
         return ZoneId.of(var1 != null && !var1.isBlank() ? var1.trim() : "UTC");
      } catch (DateTimeException var3) {
         return ZoneOffset.UTC;
      }
   }
}
