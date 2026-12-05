package lol.blazezroyale.server;

import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import lol.blazezroyale.command.Branding;
import lol.blazezroyale.minigame.NumberTrim;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

public final class TextFormat {
   private static final MiniMessage MINI = MiniMessage.builder()
      .tags(TagResolver.resolver(new TagResolver[]{TagResolver.standard(), Branding.resolver()}))
      .build();
   private static final String[] ROMAN = new String[]{"0", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};

   private TextFormat() {
   }

   public static String replace(String var0, String... var1) {
      if (var0 == null) {
         return "";
      } else {
         for (byte var2 = 0; (var2 ^ 1) + ((var2 & 1) << 1) < var1.length; var2 += 2) {
            var0 = var0.replace(var1[var2], var1[(var2 ^ 1) + ((var2 & 1) << 1)] == null ? "" : var1[(var2 ^ 1) + ((var2 & 1) << 1)]);
         }

         return var0;
      }
   }

   public static Component mini(String var0, String... var1) {
      return (Component)(var0 != null && !var0.isEmpty() ? MINI.deserialize(replace(var0, var1)) : Component.empty());
   }

   public static Component mini(String var0, TagResolver var1) {
      return (Component)(var0 != null && !var0.isEmpty() ? MINI.deserialize(var0, var1) : Component.empty());
   }

   public static int[] range(String var0, int var1) {
      if (var0 != null && !var0.isBlank()) {
         String[] var2 = var0.trim().split("-");

         try {
            int var3 = Integer.parseInt(var2[0].trim());
            int var4 = var2.length > 1 ? Integer.parseInt(var2[1].trim()) : var3;
            return new int[]{Math.min(var3, var4), Math.max(var3, var4)};
         } catch (NumberFormatException var5) {
            return new int[]{var1, var1};
         }
      } else {
         return new int[]{var1, var1};
      }
   }

   public static int roll(int[] var0) {
      if (var0[1] <= var0[0]) {
         return var0[0];
      } else {
         ThreadLocalRandom var10000 = ThreadLocalRandom.current();
         int var10001 = var0[0];
         int var1 = var0[1];
         return var10000.nextInt(var10001, (var1 | 1) + (var1 & 1));
      }
   }

   public static String time(int var0) {
      var0 = Math.max(0, var0);
      int var1 = var0 / 60;
      int var2 = var0 % 60;
      return var1 + ":" + (var2 < 10 ? "0" : "") + var2;
   }

   public static String duration(int var0) {
      if (var0 < 3600) {
         return time(var0);
      } else {
         int var1 = var0 / 3600;
         int var2 = var0 % 3600 / 60;
         return var1 + "h " + var2 + "m";
      }
   }

   public static String roman(int var0) {
      return var0 >= 0 && var0 < ROMAN.length ? ROMAN[var0] : String.valueOf(var0);
   }

   public static String shorten(long var0) {
      if (var0 >= 1000000000L) {
         return NumberTrim.trim((double)var0 / 1.0E9) + "B";
      } else if (var0 >= 1000000L) {
         return NumberTrim.trim((double)var0 / 1000000.0) + "M";
      } else {
         return var0 >= 10000L ? NumberTrim.trim((double)var0 / 1000.0) + "K" : String.format(Locale.ROOT, "%,d", var0);
      }
   }

   public static String compact(long var0) {
      if (var0 >= 1000000L) {
         return NumberTrim.trim((double)var0 / 1000000.0).toLowerCase(Locale.ROOT) + "m";
      } else {
         return var0 >= 1000L ? NumberTrim.trim((double)var0 / 1000.0) + "k" : String.valueOf(var0);
      }
   }

   public static String number(long var0) {
      return String.format(Locale.ROOT, "%,d", var0);
   }

   public static String capitalize(String var0) {
      if (var0 != null && !var0.isEmpty()) {
         String[] var1 = var0.replace('_', ' ').replace('-', ' ').toLowerCase(Locale.ROOT).split(" ");
         StringBuilder var2 = new StringBuilder();

         for (String var6 : var1) {
            if (!var6.isEmpty()) {
               if (var2.length() > 0) {
                  var2.append(' ');
               }

               var2.append(Character.toUpperCase(var6.charAt(0))).append(var6.substring(1));
            }
         }

         return var2.toString();
      } else {
         return "";
      }
   }

   public static String ordinal(int var0) {
      int var1 = var0 % 100;
      int var2 = var0 % 10;
      if (var1 >= 11 && var1 <= 13) {
         return var0 + "th";
      } else {
         return var0 + switch (var2) {
            case 1 -> "st";
            case 2 -> "nd";
            case 3 -> "rd";
            default -> "th";
         };
      }
   }
}
