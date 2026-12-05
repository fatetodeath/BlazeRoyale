package lol.blazezroyale.menu;

import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.game.NameNormalizer;
import lol.blazezroyale.npc.TextCollapse;
import org.bukkit.configuration.ConfigurationSection;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class ChatFilter {
   public static final Map<Character, Character> LEET = Map.of(
      '0', 'o', '1', 'i', '3', 'e', '4', 'a', '5', 's', '7', 't', '@', 'a', '$', 's', '!', 'i', '|', 'i'
   );
   private static final List<String> SUFFIXES = List.of("s", "es", "ed", "er", "ers", "ing", "y");
   private final RoyalePlugin royalePlugin;
   private final Map<UUID, Long> lastMessage = new ConcurrentHashMap<>();
   private final Map<UUID, String> lastText = new ConcurrentHashMap<>();
   private volatile boolean paused;
   private final Set<String> words = new HashSet<>();
   private final Set<String> contains = new HashSet<>();
   private final Set<String> whitelist = new HashSet<>();

   public ChatFilter(@NotNull RoyalePlugin var1) {
      this.royalePlugin = var1;
      this.reload();
   }

   public void reload() {
      this.words.clear();
      this.contains.clear();
      this.whitelist.clear();
      ConfigurationSection var1 = this.royalePlugin.config().getConfigurationSection("chat.filter");
      if (var1 != null) {
         for (String var3 : var1.getStringList("words")) {
            this.words.add(TextCollapse.collapse(NameNormalizer.normalize(var3)));
         }

         for (String var6 : var1.getStringList("contains")) {
            this.contains.add(TextCollapse.collapse(NameNormalizer.normalize(var6)));
         }

         for (String var7 : var1.getStringList("whitelist")) {
            this.whitelist.add(var7.toLowerCase(Locale.ROOT));
         }
      }
   }

   public boolean paused() {
      return this.paused;
   }

   public void paused(boolean var1) {
      this.paused = var1;
   }

   public boolean enabled() {
      return this.royalePlugin.config().getBoolean("chat.filter.enabled", false);
   }

   public void forget(@NotNull UUID var1) {
      this.lastMessage.remove(var1);
      this.lastText.remove(var1);
   }

   @Nullable
   public String spam(@NotNull UUID var1, @NotNull String var2) {
      long var3 = System.currentTimeMillis();
      long var5 = this.royalePlugin.config().getLong("chat.filter.spam-delay-ms", 1200L);
      Long var7 = this.lastMessage.put(var1, var3);
      String var8 = this.lastText.put(var1, var2.toLowerCase(Locale.ROOT));
      if (var7 != null && var3 - var7 < var5) {
         return "chat-filter-slow";
      } else {
         return this.royalePlugin.config().getBoolean("chat.filter.block-repeats", true)
               && var2.toLowerCase(Locale.ROOT).equals(var8)
               && var3 - (var7 == null ? 0L : var7) < 15000L
            ? "chat-filter-repeat"
            : null;
      }
   }

   @NotNull
   public FilterResult check(@NotNull String var1) {
      String var2 = var1.toLowerCase(Locale.ROOT);
      char[] var3 = var1.toCharArray();
      boolean[] var4 = new boolean[var3.length];
      boolean var5 = false;
      int var6 = -1;

      for (int var7 = 0; var7 <= var3.length; var7++) {
         if (var7 >= var3.length || !Character.isLetterOrDigit(var3[var7]) && !LEET.containsKey(var3[var7])) {
            boolean var15 = false;
         } else {
            boolean var10000 = true;
         }

         if (var6 < 0) {
            var6 = var7;
         }
      }

      String var14 = TextCollapse.collapse(NameNormalizer.normalize(var2));
      String var8 = var14.replace(" ", "");
      char var10 = this.royalePlugin.config().getString("chat.filter.censor-char", "*").charAt(0);
      char[] var11 = (char[])var3.clone();

      for (int var13 = 0; var13 < var11.length; var13++) {
         if (var4[var13]) {
            var11[var13] = var10;
         }
      }

      String var9 = new String(var11);
      return new FilterResult(var5, var9);
   }

   public boolean caps(@NotNull String var1) {
      if (!this.royalePlugin.config().getBoolean("chat.filter.caps.enabled", true)) {
         return false;
      } else {
         int var2 = 0;
         int var3 = 0;

         for (char var7 : var1.toCharArray()) {
            if (Character.isLetter(var7)) {
               var2++;
               if (Character.isUpperCase(var7)) {
                  var3++;
               }
            }
         }

         return var2 >= this.royalePlugin.config().getInt("chat.filter.caps.min-length", 8)
            && var3 * 100 / var2 >= this.royalePlugin.config().getInt("chat.filter.caps.max-percent", 70);
      }
   }
}
