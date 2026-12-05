package lol.blazezroyale.party;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import lol.blazezroyale.command.Branding;
import lol.blazezroyale.command.TitleSequence;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.title.Title;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;

public final class ThemeColors {
   public static final TextColor BASE = TextColor.fromHexString("#FFAA00");
   public static final TextColor BRIGHT = TextColor.fromHexString("#FFD138");

   private ThemeColors() {
   }

   public static void show(Player var0, Component var1, Component var2, TitleTiming var3) {
      var0.showTitle(Title.title(Branding.forViewer(var0, var1), Branding.forViewer(var0, var2), var3.toAdventure()));
   }

   public static void show(Iterable<? extends Player> var0, Component var1, Component var2, TitleTiming var3) {
      for (Player var5 : var0) {
         var5.showTitle(Title.title(Branding.forViewer(var5, var1), Branding.forViewer(var5, var2), var3.toAdventure()));
      }
   }

   public static void pulse(
      Plugin var0,
      Supplier<List<Player>> var1,
      String var2,
      String var3,
      Supplier<Component> var4,
      int var5,
      TitleTiming var6,
      TitleTiming var7,
      TitleTiming var8,
      Runnable var9
   ) {
      ArrayList var10 = new ArrayList();

      for (int var11 = 0; var11 < var5; var11++) {
         boolean var12 = var11 % 2 == 1;
         TextColor var13 = BRIGHT;
         TextColor var14 = BASE;
         var10.add(
            ((TextComponent)((TextComponent)Component.empty().append(Component.text(var2).color(var13))).append(Component.text(var3).color(var14)))
               .append(Component.text(var2).color(var13))
         );
      }

      TitleSequence.play(var0, var1, var10, var4, 4, var6, var7, var8, var9);
   }

   public static void shine(Plugin var0, Supplier<List<Player>> var1, String var2, Supplier<Component> var3, TitleTiming var4, Runnable var5) {
      ArrayList var6 = new ArrayList();

      for (int var7 = 0; var7 < var2.length(); var7++) {
         int var8 = Math.max(0, var7 + -2 + 1);
         int var9 = Math.min(var2.length(), (var7 | 1) + (var7 & 1));
         var6.add(
            ((TextComponent)((TextComponent)Component.empty().append(Component.text(var2.substring(0, var8)).color(BASE)))
                  .append(Component.text(var2.substring(var8, var9)).color(BRIGHT)))
               .append(Component.text(var2.substring(var9)).color(BASE))
         );
      }

      TitleSequence.play(var0, var1, var6, var3, 2, var4, var4, var4, var5);
   }
}
