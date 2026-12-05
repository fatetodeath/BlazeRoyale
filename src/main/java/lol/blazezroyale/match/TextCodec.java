package lol.blazezroyale.match;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import org.bukkit.ChatColor;

public final class TextCodec {
   private static final Pattern HEX = Pattern.compile("&?#([A-Fa-f0-9]{6})");
   private static final LegacyComponentSerializer LEGACY = LegacyComponentSerializer.builder()
      .character('§')
      .hexColors()
      .useUnusualXRepeatedCharacterHexFormat()
      .build();

   private TextCodec() {
   }

   public static String translate(String var0) {
      if (var0 == null) {
         return "";
      } else {
         Matcher var1 = HEX.matcher(var0);
         StringBuilder var2 = new StringBuilder();

         while (var1.find()) {
            StringBuilder var3 = new StringBuilder("§x");

            for (char var7 : var1.group(1).toCharArray()) {
               var3.append('§').append(var7);
            }

            var1.appendReplacement(var2, Matcher.quoteReplacement(var3.toString()));
         }

         var1.appendTail(var2);
         return ChatColor.translateAlternateColorCodes('&', var2.toString());
      }
   }

   public static Component component(String var0) {
      return var0 != null && !var0.isEmpty() ? LEGACY.deserialize(translate(var0)) : Component.empty();
   }

   public static Component item(String var0) {
      return component(var0).decoration(TextDecoration.ITALIC, false);
   }

   public static List<Component> itemLines(List<String> var0) {
      ArrayList var1 = new ArrayList(var0.size());

      for (String var3 : var0) {
         var1.add(item(var3));
      }

      return var1;
   }

   public static Component lines(List<String> var0) {
      Component var1 = Component.empty();

      for (int var2 = 0; var2 < var0.size(); var2++) {
         if (var2 > 0) {
            var1 = var1.append(Component.newline());
         }

         var1 = var1.append(component((String)var0.get(var2)));
      }

      return var1;
   }

   public static String legacy(Component var0) {
      return LEGACY.serialize(var0);
   }

   public static String strip(String var0) {
      return ChatColor.stripColor(translate(var0));
   }
}
