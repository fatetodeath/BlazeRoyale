package lol.blazezroyale.player;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;

public final class PlayerAccount {
   private final UUID uuid;
   private String name;
   private int coins;
   private int rating;
   private int wins;
   private int kills;
   private int deaths;
   private int games;
   private int reboots;
   private int xp;
   private final Set<String> owned = new HashSet<>();
   private final Map<String, String> selected = new HashMap<>();
   private boolean loaded;

   public PlayerAccount(UUID var1, String var2) {
      this.uuid = var1;
      this.name = var2;
   }

   public UUID uuid() {
      return this.uuid;
   }

   public String name() {
      return this.name;
   }

   public void name(String var1) {
      this.name = var1;
   }

   public int coins() {
      return this.coins;
   }

   public void coins(int var1) {
      this.coins = Math.max(0, var1);
   }

   public void addCoins(int var1) {
      int var2 = this.coins;
      this.coins((var2 ^ var1) + ((var2 & var1) << 1));
   }

   public int rating() {
      return this.rating;
   }

   public void rating(int var1) {
      this.rating = var1;
   }

   public int xp() {
      return this.xp;
   }

   public void addXp(int var1) {
      int var2 = this.xp;
      this.xp = Math.max(0, (var2 ^ var1) + ((var2 & var1) << 1));
   }

   public int wins() {
      return this.wins;
   }

   public void addWin() {
      int var1 = this.wins;
      this.wins = (var1 ^ 1) + ((var1 & 1) << 1);
   }

   public int kills() {
      return this.kills;
   }

   public void addKills(int var1) {
      int var2 = this.kills;
      this.kills = (var2 ^ var1) + ((var2 & var1) << 1);
   }

   public int deaths() {
      return this.deaths;
   }

   public void addDeath() {
      int var1 = this.deaths;
      this.deaths = (var1 | 1) + (var1 & 1);
   }

   public int games() {
      return this.games;
   }

   public void addGame() {
      int var1 = this.games;
      this.games = (var1 | 1) + (var1 & 1);
   }

   public int reboots() {
      return this.reboots;
   }

   public void addReboot() {
      int var1 = this.reboots;
      this.reboots = (var1 | 1) + (var1 & 1);
   }

   public double kdr() {
      return this.deaths == 0 ? (double)this.kills : (double)this.kills / (double)this.deaths;
   }

   public Set<String> owned() {
      return this.owned;
   }

   public boolean owns(String var1, String var2) {
      return this.owned.contains(var1 + ":" + var2);
   }

   public void own(String var1, String var2) {
      this.owned.add(var1 + ":" + var2);
   }

   public String selected(String var1) {
      return this.selected.get(var1);
   }

   public void select(String var1, String var2) {
      if (var2 == null) {
         this.selected.remove(var1);
      } else {
         this.selected.put(var1, var2);
      }
   }

   public Map<String, String> selections() {
      return this.selected;
   }

   public boolean loaded() {
      return this.loaded;
   }

   public void loaded(boolean var1) {
      this.loaded = var1;
   }

   public void set(int var1, int var2, int var3, int var4, int var5, int var6, int var7, int var8, String var9, String var10) {
      this.coins = var1;
      this.xp = var8;
      this.rating = var2;
      this.wins = var3;
      this.kills = var4;
      this.deaths = var5;
      this.games = var6;
      this.reboots = var7;
      this.owned.clear();
      if (var9 != null && !var9.isBlank()) {
         for (String var14 : var9.split(",")) {
            if (!var14.isBlank()) {
               this.owned.add(var14.trim());
            }
         }
      }

      this.selected.clear();
      if (var10 != null) {
         if (!var10.isBlank()) {
            for (String var20 : var10.split(",")) {
               int var15 = var20.indexOf(61);
               if (var15 > 0) {
                  this.selected.put(var20.substring(0, var15).trim(), var20.substring((var15 ^ 1) + ((var15 & 1) << 1)).trim());
               }
            }
         }
      }
   }

   public String ownedString() {
      return String.join(",", this.owned);
   }

   public String selectedString() {
      StringBuilder var1 = new StringBuilder();

      for (Entry var3 : this.selected.entrySet()) {
         if (var1.length() > 0) {
            var1.append(',');
         }

         var1.append((String)var3.getKey()).append('=').append((String)var3.getValue());
      }

      return var1.toString();
   }

   public PlayerStatsSummary snapshot() {
      return new PlayerStatsSummary(
         this.uuid,
         this.name,
         this.coins,
         this.rating,
         this.wins,
         this.kills,
         this.deaths,
         this.games,
         this.reboots,
         this.xp,
         this.ownedString(),
         this.selectedString()
      );
   }
}
