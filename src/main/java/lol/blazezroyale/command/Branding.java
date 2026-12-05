package lol.blazezroyale.command;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Predicate;
import lol.blazezroyale.animation.BedrockCheck;
import lol.blazezroyale.cosmetic.BadgeRegister;
import lol.blazezroyale.match.MapArtWordmark;
import lol.blazezroyale.menu.IconRegister;
import lol.blazezroyale.party.GemRegister;
import lol.blazezroyale.server.GlyphComponent;
import lol.blazezroyale.van.FontTag;
import lol.blazezroyale.van.TierRegister;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.Style;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class Branding {
   public static final Key ICONS = Key.key("royale", "icons");
   public static final Key BADGES = Key.key("royale", "badges");
   public static final Key GEMS = Key.key("royale", "gems");
   public static final Key SMALL = Key.key("royale", "small");
   public static final Map<String, MapArtRender> WORDMARKS = new ConcurrentHashMap<>();
   public static volatile String wordmarkVariant = "stacked";
   public static final Map<String, Glyph> ICONS_MAP = new LinkedHashMap<>();
   public static final Map<String, Glyph> BADGES_MAP = new LinkedHashMap<>();
   public static final Map<String, Glyph> TIERS_MAP = new LinkedHashMap<>();
   public static final Map<String, Glyph> GEMS_MAP = new LinkedHashMap<>();
   public static final Map<String, Glyph> FALLBACKS = new ConcurrentHashMap<>();
   public static volatile boolean pack = true;
   public static volatile String logoText = "CRYSTAL ROYALE";
   private static volatile Predicate<Player> gate;

   private Branding() {
   }

   public static void logoText(String var0) {
      logoText = var0 != null && !var0.isBlank() ? var0.trim() : "CRYSTAL ROYALE";
   }

   public static void gate(Predicate<Player> var0) {
      gate = var0;
   }

   @NotNull
   public static Component forViewer(@NotNull Player var0, @NotNull Component var1) {
      Predicate var2 = gate;
      if (pack && (BedrockCheck.bedrock(var0) || var2 != null && var2.test(var0))) {
         if (FALLBACKS.isEmpty()) {
            for (Map var4 : List.of(ICONS_MAP, BADGES_MAP, TIERS_MAP, GEMS_MAP)) {
               for (Glyph var6 : (java.util.Collection<Glyph>) (var4.values())) {
                  FALLBACKS.putIfAbsent(var6.font().asString() + "|" + var6.character(), var6);
               }
            }
         }

         return ComponentFallback.fallback(var1);
      } else {
         return var1;
      }
   }

   public static void pack(boolean var0) {
      pack = var0;
   }

   public static void wordmarks(Map<String, int[]> var0) {
      WORDMARKS.clear();

      for (Entry var2 : var0.entrySet()) {
         WORDMARKS.put((String)var2.getKey(), new MapArtRender(((int[])var2.getValue())[0], ((int[])var2.getValue())[1]));
      }
   }

   public static void wordmarkVariant(String var0) {
      wordmarkVariant = var0 != null && !var0.isBlank() ? var0.trim().toLowerCase(Locale.ROOT).replace('-', '_') : "stacked";
   }

   public static Component wordmark(boolean var0) {
      MapArtRender var1 = MapArtWordmark.wordmarkInfo(var0);
      if (var1 != null && var1.tiles() > 0) {
         StringBuilder var2 = new StringBuilder();

         for (int var3 = 0; var3 < var1.tiles(); var3++) {
            if (var3 > 0) {
               var2.append('\ue2ff');
            }

            char var4 = '\ue200';
            var2.append((char)((var4 | var3) + (var4 & var3)));
         }

         Key var6 = Key.key("royale", "wordmark_" + wordmarkVariant + "_title");
         return Component.text(var2.toString()).style(Style.style().font(var6).color(TextColor.color(16777215)).build());
      } else {
         return ((TextComponent)Component.text("CRYSTAL ROYALE").color(TextColor.fromHexString("#FF55FF"))).decorate(TextDecoration.BOLD);
      }
   }

   public static int wordmarkHeight(boolean var0) {
      MapArtRender var1 = MapArtWordmark.wordmarkInfo(var0);
      return var1 == null ? 9 : var1.height();
   }

   public static boolean pack() {
      return pack;
   }

   public static Component icon(String var0) {
      return GlyphComponent.render(ICONS_MAP.get(var0.toLowerCase(Locale.ROOT)), false);
   }

   public static Component badge(String var0) {
      return GlyphComponent.render(BADGES_MAP.get(var0.toLowerCase(Locale.ROOT)), true);
   }

   public static Component tier(String var0) {
      Glyph var1 = TIERS_MAP.get(var0.toLowerCase(Locale.ROOT));
      if (var1 == null) {
         return Component.empty();
      } else {
         return pack
            ? Component.text(var1.character()).style(Style.style().font(var1.font()).color(TextColor.color(16777215)).build())
            : ((TextComponent)Component.text("[" + var1.fallback() + "]").color(var1.color())).decorate(TextDecoration.BOLD);
      }
   }

   public static Component gem(String var0) {
      return GlyphComponent.render(GEMS_MAP.get(var0.toLowerCase(Locale.ROOT)), false);
   }

   public static boolean badgeExists(String var0) {
      if (var0 != null) {
         if (BADGES_MAP.containsKey(var0.toLowerCase(Locale.ROOT))) {
            return true;
         }
      }

      return false;
   }

   public static boolean tierExists(String var0) {
      return var0 != null && TIERS_MAP.containsKey(var0.toLowerCase(Locale.ROOT));
   }

   public static TagResolver resolver() {
      return TagResolver.resolver(
         new TagResolver[]{
            TagResolver.resolver("icon", (var0, var1) -> Tag.selfClosingInserting(icon(var0.popOr("icon name").value()))),
            TagResolver.resolver("badge", (var0, var1) -> Tag.selfClosingInserting(badge(var0.popOr("badge name").value()))),
            TagResolver.resolver("tier", (var0, var1) -> Tag.selfClosingInserting(tier(var0.popOr("tier letter").value()))),
            TagResolver.resolver("gem", (var0, var1) -> Tag.selfClosingInserting(gem(var0.popOr("gem tier").value()))),
            TagResolver.resolver("wordmark", (var0, var1) -> Tag.selfClosingInserting(wordmark(var0.hasNext() && var0.pop().value().equalsIgnoreCase("title")))),
            FontTag.font("small", SMALL)
         }
      );
   }

   static {
      IconRegister.icon("level", '\ue000', "⬆", "#55FF55");
      IconRegister.icon("crown", '\ue001', "♛", "#FFAA00");
      IconRegister.icon("sword", '\ue002', "\ud83d\udde1", "#AAAAAA");
      IconRegister.icon("coins", '\ue003', "⛃", "#FFAA00");
      IconRegister.icon("clock", '\ue004', "⌚", "#FFFF55");
      IconRegister.icon("alive", '\ue005', "☻", "#55FF55");
      IconRegister.icon("skull", '\ue006', "☠", "#FFFFFF");
      IconRegister.icon("star", '\ue007', "★", "#FFAA00");
      IconRegister.icon("totem", '\ue008', "⛨", "#FFFF55");
      IconRegister.icon("heart", '\ue009', "❤", "#FF5555");
      BadgeRegister.badge("owner", '\ue100', "OWNER", "#E3262E");
      BadgeRegister.badge("admin", '\ue101', "ADMIN", "#9B59D0");
      BadgeRegister.badge("mod", '\ue102', "MOD", "#1FB5C9");
      BadgeRegister.badge("staff", '\ue103', "STAFF", "#2F6BEA");
      BadgeRegister.badge("host", '\ue104', "HOST", "#F0345A");
      BadgeRegister.badge("builder", '\ue105', "BUILDER", "#F28C28");
      BadgeRegister.badge("media", '\ue106', "MEDIA", "#9B4DFF");
      BadgeRegister.badge("vip", '\ue107', "VIP", "#7ED321");
      BadgeRegister.badge("mvp", '\ue108', "MVP", "#22C7E8");
      BadgeRegister.badge("elite", '\ue109', "ELITE", "#F5B800");
      BadgeRegister.badge("helper", '\ue10a', "HELPER", "#E8C12A");
      BadgeRegister.badge("dev", '\ue10b', "DEV", "#14A38B");
      BADGES_MAP.put("blue", new Glyph(BADGES, "\ue110", "✔", TextColor.fromHexString("#2F7BEA")));
      BADGES_MAP.put("green", new Glyph(BADGES, "\ue111", "✔", TextColor.fromHexString("#2FB54A")));
      TierRegister.tier("s", '\ue120', "#E3262E");
      TierRegister.tier("a", '\ue121', "#F28C28");
      TierRegister.tier("b", '\ue122', "#9B4DFF");
      TierRegister.tier("c", '\ue123', "#2F6BEA");
      TierRegister.tier("d", '\ue124', "#3CB043");
      TierRegister.tier("e", '\ue125', "#8A8A8A");
      TierRegister.tier("f", '\ue126', "#5D6068");
      GemRegister.gem("1", '\ue130', "#55FF55");
      GemRegister.gem("2", '\ue131', "#55AAFF");
      GemRegister.gem("3", '\ue132', "#FFAA00");
      GemRegister.gem("4", '\ue133', "#AA55FF");
   }
}
