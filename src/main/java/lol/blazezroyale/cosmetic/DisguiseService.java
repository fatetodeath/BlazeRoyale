package lol.blazezroyale.cosmetic;

import com.destroystokyo.paper.profile.PlayerProfile;
import com.destroystokyo.paper.profile.ProfileProperty;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.game.FakeIdentity;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class DisguiseService {
   private static final String[] STARTS = new String[]{
      "Ka",
      "Lu",
      "Mi",
      "To",
      "Ze",
      "Ry",
      "Ja",
      "No",
      "Vi",
      "Fe",
      "Da",
      "Ro",
      "Sa",
      "Ty",
      "Ki",
      "Le",
      "Ma",
      "Ni",
      "Pa",
      "Ra",
      "Ve",
      "Xa",
      "Yo",
      "Bo",
      "Ca",
      "El",
      "Ha",
      "Jo",
      "Lo",
      "Mo",
      "Su",
      "Za"
   };
   private static final String[] MIDDLES = new String[]{"ke", "ri", "no", "ra", "ly", "mi", "ze", "lo", "va", "sh", "nd", "rk", "lt", "ne", "di", "to"};
   private static final String[] ENDS = new String[]{"n", "x", "y", "o", "er", "ix", "us", "an", "ie", "ox", "en", "el", "ar", "is", "ko", "zy"};
   private static final String[] PREFIXES = new String[]{"", "", "", "", "x", "Mr", "itz", "The", "its", "Lil"};
   private static final String[] SUFFIXES = new String[]{"", "", "", "_", "x", "YT", "TV", "MC"};
   private final RoyalePlugin royalePlugin;
   private final Map<UUID, FakeIdentity> disguises = new ConcurrentHashMap<>();

   public DisguiseService(@NotNull RoyalePlugin var1) {
      this.royalePlugin = var1;
   }

   public boolean contains(@NotNull UUID var1) {
      return this.disguises.containsKey(var1);
   }

   @Nullable
   public FakeIdentity getDisguise(@NotNull UUID var1) {
      return this.disguises.get(var1);
   }

   @NotNull
   public String disguise(@NotNull Player var1) {
      FakeIdentity var2 = this.disguises.get(var1.getUniqueId());
      PlayerProfile var3 = var2 == null ? var1.getPlayerProfile() : var2.originalProfile();
      String var4 = var2 == null ? var1.getName() : var2.originalName();
      String var5 = this.pickName();
      PlayerProfile var6 = Bukkit.createProfileExact(var1.getUniqueId(), var5);
      List var7 = this.royalePlugin.config().getStringList("disguise.skins");
      if (!var7.isEmpty()) {
         String[] var8 = ((String)var7.get(ThreadLocalRandom.current().nextInt(var7.size()))).split(";", 2);
         var6.setProperty(new ProfileProperty("textures", var8[0].trim(), var8.length > 1 ? var8[1].trim() : null));
      }

      this.disguises.put(var1.getUniqueId(), new FakeIdentity(var4, var5, var3));
      var1.setPlayerProfile(var6);
      var1.displayName(Component.text(var5));
      return var5;
   }

   public boolean undisguise(@NotNull Player var1) {
      FakeIdentity var2 = this.disguises.remove(var1.getUniqueId());
      if (var2 == null) {
         return false;
      } else {
         var1.setPlayerProfile(var2.originalProfile());
         var1.displayName(null);
         return true;
      }
   }

   public void remove(@NotNull UUID var1) {
      this.disguises.remove(var1);
   }

   @NotNull
   public String pickName() {
      HashSet var1 = new HashSet();

      for (Player var3 : Bukkit.getOnlinePlayers()) {
         var1.add(var3.getName().toLowerCase());
      }

      List<String> var8 = new ArrayList<>(this.royalePlugin.config().getStringList("disguise.names"));
      var8.removeIf(var1x -> var1.contains(var1x.toLowerCase()) || !var1x.matches("[A-Za-z0-9_]{3,16}"));
      ThreadLocalRandom var9 = ThreadLocalRandom.current();
      if (!var8.isEmpty()) {
         return (String)var8.get(var9.nextInt(var8.size()));
      } else {
         for (int var4 = 0; var4 < 50; var4++) {
            String var5 = this.m181(var9);
            if (var5.length() >= 4 && var5.length() <= 16 && !var1.contains(var5.toLowerCase())) {
               return var5;
            }
         }

         int var7 = var9.nextInt(9000);
         short var6 = 1000;
         return "Player" + ((var6 | var7) + (var6 & var7));
      }
   }

   @NotNull
   private String m181(@NotNull ThreadLocalRandom var1) {
      StringBuilder var2 = new StringBuilder();
      var2.append(PREFIXES[var1.nextInt(PREFIXES.length)]);
      var2.append(STARTS[var1.nextInt(STARTS.length)]);
      if (var1.nextBoolean()) {
         var2.append(MIDDLES[var1.nextInt(MIDDLES.length)]);
      }

      var2.append(ENDS[var1.nextInt(ENDS.length)]);
      var2.append(SUFFIXES[var1.nextInt(SUFFIXES.length)]);
      if (var1.nextInt(3) == 0) {
         var2.append(var1.nextInt(100));
      }

      return var2.toString();
   }
}
