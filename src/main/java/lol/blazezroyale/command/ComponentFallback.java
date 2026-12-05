package lol.blazezroyale.command;

import java.util.ArrayList;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.jetbrains.annotations.NotNull;

public final class ComponentFallback {
   private ComponentFallback() {
   }

   @NotNull
   public static Component fallback(@NotNull Component var0) {
      Component var1 = var0;
      Key var2 = var0.style().font();
      if (var2 != null && "royale".equals(var2.namespace())) {
         String var3 = var2.value();
         if (var3.startsWith("wordmark_")) {
            return ((TextComponent)Component.text(Branding.logoText).color(TextColor.fromHexString("#FF55FF"))).decorate(TextDecoration.BOLD);
         }

         if (var0 instanceof TextComponent var4) {
            Glyph var5 = Branding.FALLBACKS.get(var2.asString() + "|" + var4.content());
            if (var5 != null) {
               boolean var6 = var5.font().equals(Branding.BADGES);
               String var7 = Branding.TIERS_MAP.containsValue(var5) ? "[" + var5.fallback() + "]" : var5.fallback();
               var1 = Component.text(var7).color(var5.color());
               var1 = var1.decorate(TextDecoration.BOLD);
            } else {
               var1 = var0.style(var0.style().font(null));
            }
         } else {
            var1 = var0.style(var0.style().font(null));
         }
      }

      ArrayList var9 = new ArrayList();

      for (Component var11 : var1.children()) {
         var9.add(fallback(var11));
      }

      return var1.children(var9);
   }
}
