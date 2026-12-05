package lol.blazezroyale.command;

import java.util.Locale;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.core.Database;
import lol.blazezroyale.core.StatValue;
import lol.blazezroyale.match.Match;
import lol.blazezroyale.match.MatchManager;
import lol.blazezroyale.match.MatchPlayer;
import lol.blazezroyale.match.TextCodec;
import lol.blazezroyale.npc.Rank;
import lol.blazezroyale.player.PlayerAccount;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

public final class RoyalePlaceholders extends PlaceholderExpansion {
   private final RoyalePlugin plugin;

   public RoyalePlaceholders(RoyalePlugin var1) {
      this.plugin = var1;
   }

   public String getIdentifier() {
      return "royale";
   }

   public String getAuthor() {
      return "BlazeZ";
   }

   public String getVersion() {
      return this.plugin.getPluginMeta().getVersion();
   }

   public boolean persist() {
      return true;
   }

   public String onRequest(OfflinePlayer var1, String var2) {
      String var3 = var2.toLowerCase(Locale.ROOT);
      MatchManager var4 = this.plugin.game();
      Match var5 = var4.match();
      int var7 = -1;
      switch (var3.hashCode()) {
         case -1401199356:
            if (var3.equals("teams_alive")) {
               var7 = 5;
            }
            break;
         case 107868:
            if (var3.equals("map")) {
               var7 = 2;
            }
            break;
         case 3357091:
            if (var3.equals("mode")) {
               var7 = 1;
            }
            break;
         case 3744684:
            if (var3.equals("zone")) {
               var7 = 6;
            }
            break;
         case 92903629:
            if (var3.equals("alive")) {
               var7 = 4;
            }
            break;
         case 109757585:
            if (var3.equals("state")) {
               var7 = 0;
            }
            break;
         case 1352226353:
            if (var3.equals("countdown")) {
               var7 = 3;
            }
      }

      switch (var7) {
         case 0:
            return var4.statusText();
         case 1:
            return var4.mode() == null ? "" : var4.mode().name();
         case 2:
            return var4.map() == null ? "" : var4.map().id();
         case 3:
            return String.valueOf(var4.countdown());
         case 4:
            return var5 == null ? "0" : String.valueOf(var5.aliveCount());
         case 5:
            return var5 == null ? "0" : String.valueOf(var5.aliveTeams());
         case 6:
            return var5 == null ? "" : this.plugin.hud().zoneText(var5.zone());
         default:
            if (var3.startsWith("top_")) {
               String[] var12 = var3.split("_");
               if (var12.length == 4) {
                  if (Database.COLUMNS.contains(var12[1])) {
                     try {
                        var7 = Integer.parseInt(var12[2]);
                     } catch (NumberFormatException var11) {
                        return "";
                     }

                     StatValue var16 = this.plugin.leaderboards().entry(var12[1], var7);
                     if (var16 == null) {
                        return "";
                     }

                     return var12[3].equals("name") ? var16.name() : String.valueOf(var16.value());
                  }
               }

               return "";
            } else if (var1 == null) {
               return "";
            } else {
               Player var6 = var1.getPlayer();
               if (var3.equals("match_kills")) {
                  MatchPlayer var14 = var5 == null ? null : var5.player(var1.getUniqueId());
                  return var14 == null ? "0" : String.valueOf(var14.kills());
               } else {
                  PlayerAccount var13 = var6 == null ? this.plugin.data().cached(var1.getUniqueId()) : this.plugin.data().get(var6);
                  if (var13 == null) {
                     return "";
                  } else {
                     Rank var8 = this.plugin.ranks().rank(var13.rating());
                     byte var10 = -1;
                     switch (var3.hashCode()) {
                        case -1335772033:
                           if (var3.equals("deaths")) {
                              var10 = 6;
                           }
                           break;
                        case -938102371:
                           if (var3.equals("rating")) {
                              var10 = 1;
                           }
                           break;
                        case -641883458:
                           if (var3.equals("rank_name")) {
                              var10 = 3;
                           }
                           break;
                        case 106041:
                           if (var3.equals("kdr")) {
                              var10 = 9;
                           }
                           break;
                        case 3492908:
                           if (var3.equals("rank")) {
                              var10 = 2;
                           }
                           break;
                        case 3649559:
                           if (var3.equals("wins")) {
                              var10 = 4;
                           }
                           break;
                        case 94839810:
                           if (var3.equals("coins")) {
                              var10 = 0;
                           }
                           break;
                        case 98120385:
                           if (var3.equals("games")) {
                              var10 = 7;
                           }
                           break;
                        case 102052053:
                           if (var3.equals("kills")) {
                              var10 = 5;
                           }
                           break;
                        case 1081671022:
                           if (var3.equals("reboots")) {
                              var10 = 8;
                           }
                     }
                     return switch (var10) {
                        case 0 -> String.valueOf(var13.coins());
                        case 1 -> String.valueOf(var13.rating());
                        case 2 -> TextCodec.translate(var8.colored());
                        case 3 -> var8.name();
                        case 4 -> String.valueOf(var13.wins());
                        case 5 -> String.valueOf(var13.kills());
                        case 6 -> String.valueOf(var13.deaths());
                        case 7 -> String.valueOf(var13.games());
                        case 8 -> String.valueOf(var13.reboots());
                        case 9 -> String.format(Locale.ROOT, "%.2f", var13.kdr());
                        default -> null;
                     };
                  }
               }
            }
      }
   }
}
