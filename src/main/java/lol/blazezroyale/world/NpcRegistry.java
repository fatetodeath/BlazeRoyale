package lol.blazezroyale.world;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.regex.Pattern;
import lol.blazez.royale.RoyalePlugin;
import lol.blazez.royale.libs.command.minecraft.command.annotation.Command;
import lol.blazez.royale.libs.command.minecraft.command.annotation.Completer;
import lol.blazez.royale.libs.command.minecraft.command.command.Context;
import lol.blazezroyale.animation.RoyalePlayer;
import lol.blazezroyale.command.NpcTypeNames;
import lol.blazezroyale.core.Database;
import lol.blazezroyale.core.ItemFactory;
import lol.blazezroyale.core.StatValue;
import lol.blazezroyale.cosmetic.Hologram;
import lol.blazezroyale.cosmetic.ItemAbility;
import lol.blazezroyale.game.ChestKey;
import lol.blazezroyale.game.EntityLocation;
import lol.blazezroyale.game.GameMap;
import lol.blazezroyale.game.MapCategoryMenu;
import lol.blazezroyale.game.MapScanner;
import lol.blazezroyale.game.MapWall;
import lol.blazezroyale.game.SessionRegistry;
import lol.blazezroyale.game.SpawnPoint;
import lol.blazezroyale.game.Zone;
import lol.blazezroyale.mapart.MapArtMenu;
import lol.blazezroyale.match.Match;
import lol.blazezroyale.match.MatchManager;
import lol.blazezroyale.match.MatchPhase;
import lol.blazezroyale.match.NpcService;
import lol.blazezroyale.match.TextCodec;
import lol.blazezroyale.match.WebhookClient;
import lol.blazezroyale.menu.EventMenu;
import lol.blazezroyale.menu.MenuTab;
import lol.blazezroyale.minigame.BotService;
import lol.blazezroyale.npc.PagedMenu;
import lol.blazezroyale.npc.VoidChunkGenerator;
import lol.blazezroyale.party.GameMode;
import lol.blazezroyale.party.MapDefinition;
import lol.blazezroyale.party.MatchHistory;
import lol.blazezroyale.party.MatchRecord;
import lol.blazezroyale.party.ResourcePackHost;
import lol.blazezroyale.party.TeamResult;
import lol.blazezroyale.player.NpcMode;
import lol.blazezroyale.player.PlayMenu;
import lol.blazezroyale.player.PlayerAccount;
import lol.blazezroyale.player.SimpleMenu;
import lol.blazezroyale.player.SlotMenu;
import lol.blazezroyale.player.StandingLocation;
import lol.blazezroyale.server.TextFormat;
import lol.blazezroyale.van.VanKind;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.WorldCreator;
import org.bukkit.World.Environment;
import org.bukkit.block.Block;
import org.bukkit.block.Container;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.BlockVector;
import org.bukkit.util.RayTraceResult;
import org.jetbrains.annotations.NotNull;

public final class NpcRegistry {
   private static final List<String> STATS = List.of("wins", "kills", "rating", "coins", "games", "deaths", "reboots");
   private static final List<String> DEFAULT_SKINS = List.of(
      "minecraft:entity/player/wide/steve",
      "minecraft:entity/player/wide/kai",
      "minecraft:entity/player/wide/noor",
      "minecraft:entity/player/wide/sunny",
      "minecraft:entity/player/wide/zuri",
      "minecraft:entity/player/slim/alex",
      "minecraft:entity/player/slim/ari",
      "minecraft:entity/player/slim/efe",
      "minecraft:entity/player/slim/makena"
   );
   private static final Pattern LOBBY_ID = Pattern.compile("[a-z0-9_-]{1,32}");
   private final RoyalePlugin plugin;

   public NpcRegistry(RoyalePlugin var1) {
      this.plugin = var1;
   }

   @Command(
      name = "royale",
      aliases = {"br", "blazeroyale"}
   )
   public void royale(Context<CommandSender> var1) {
      CommandSender var2 = (CommandSender)var1.getSender();
      String[] var3 = var1.getArgs();
      if (var3.length == 0) {
         this.m1(var2);
      } else {
         String var4 = var3[0].toLowerCase(Locale.ROOT);
         byte var6 = -1;
         switch (var4.hashCode()) {
            case -2132551719:
               if (var4.equals("spectate")) {
                  var6 = 3;
               }
               break;
            case -1563914082:
               if (var4.equals("startitems")) {
                  var6 = 20;
               }
               break;
            case -1367724422:
               if (var4.equals("cancel")) {
                  var6 = 16;
               }
               break;
            case -992021703:
               if (var4.equals("airdrop")) {
                  var6 = 24;
               }
               break;
            case -934825418:
               if (var4.equals("refill")) {
                  var6 = 23;
               }
               break;
            case -934641255:
               if (var4.equals("reload")) {
                  var6 = 36;
               }
               break;
            case -892481550:
               if (var4.equals("status")) {
                  var6 = 10;
               }
               break;
            case -881376857:
               if (var4.equals("tabmap")) {
                  var6 = 7;
               }
               break;
            case -697920873:
               if (var4.equals("schedule")) {
                  var6 = 33;
               }
               break;
            case -505017823:
               if (var4.equals("hologram")) {
                  var6 = 27;
               }
               break;
            case 3663:
               if (var4.equals("sb")) {
                  var6 = 32;
               }
               break;
            case 97735:
               if (var4.equals("bot")) {
                  var6 = 25;
               }
               break;
            case 106198:
               if (var4.equals("kit")) {
                  var6 = 12;
               }
               break;
            case 107868:
               if (var4.equals("map")) {
                  var6 = 19;
               }
               break;
            case 109281:
               if (var4.equals("npc")) {
                  var6 = 26;
               }
               break;
            case 115029:
               if (var4.equals("top")) {
                  var6 = 2;
               }
               break;
            case 3052376:
               if (var4.equals("chat")) {
                  var6 = 35;
               }
               break;
            case 3173137:
               if (var4.equals("give")) {
                  var6 = 21;
               }
               break;
            case 3208394:
               if (var4.equals("holo")) {
                  var6 = 28;
               }
               break;
            case 3208616:
               if (var4.equals("host")) {
                  var6 = 13;
               }
               break;
            case 3267882:
               if (var4.equals("join")) {
                  var6 = 9;
               }
               break;
            case 3273774:
               if (var4.equals("jump")) {
                  var6 = 34;
               }
               break;
            case 3432985:
               if (var4.equals("pack")) {
                  var6 = 29;
               }
               break;
            case 3529462:
               if (var4.equals("shop")) {
                  var6 = 0;
               }
               break;
            case 3532159:
               if (var4.equals("skip")) {
                  var6 = 14;
               }
               break;
            case 3540994:
               if (var4.equals("stop")) {
                  var6 = 17;
               }
               break;
            case 3625706:
               if (var4.equals("vote")) {
                  var6 = 11;
               }
               break;
            case 94839810:
               if (var4.equals("coins")) {
                  var6 = 22;
               }
               break;
            case 102846135:
               if (var4.equals("leave")) {
                  var6 = 4;
               }
               break;
            case 109757152:
               if (var4.equals("staff")) {
                  var6 = 8;
               }
               break;
            case 109757538:
               if (var4.equals("start")) {
                  var6 = 15;
               }
               break;
            case 109757599:
               if (var4.equals("stats")) {
                  var6 = 1;
               }
               break;
            case 926934164:
               if (var4.equals("history")) {
                  var6 = 5;
               }
               break;
            case 1064537509:
               if (var4.equals("minimap")) {
                  var6 = 6;
               }
               break;
            case 1427410100:
               if (var4.equals("setlobby")) {
                  var6 = 18;
               }
               break;
            case 1586494356:
               if (var4.equals("scoreboard")) {
                  var6 = 31;
               }
               break;
            case 1671380268:
               if (var4.equals("discord")) {
                  var6 = 30;
               }
         }

         switch (var6) {
            case 0:
               this.m3(var2, var1x -> new MapCategoryMenu(this.plugin).open(var1x));
               break;
            case 1:
               this.m3(var2, var2x -> this.stats(var2x, var3));
               break;
            case 2:
               this.top(var2, var3);
               break;
            case 3:
               this.m3(var2, this::spectate);
               break;
            case 4:
               this.m3(var2, this::leave);
               break;
            case 5:
               this.history(var2, var3);
               break;
            case 6:
            case 7:
               this.m3(var2, this::minimap);
               break;
            case 8:
               if (this.m4(var2, "royale.staff")) {
                  this.m3(var2, var2x -> this.staff(var2x, var3));
               }
               break;
            case 9:
               this.m3(var2, this::join);
               break;
            case 10:
               this.status(var2);
               break;
            case 11:
               this.m3(var2, var1x -> PlayMenu.tryOpen(this.plugin, var1x));
               break;
            case 12:
               if (this.m4(var2, "royale.admin")) {
                  this.kit(var2, var3);
               }
               break;
            case 13:
               if (this.m4(var2, "royale.host")) {
                  this.host(var2, var3);
               }
               break;
            case 14:
            case 15:
               if (this.m4(var2, "royale.host")) {
                  this.plugin.game().skip(var2);
               }
               break;
            case 16:
            case 17:
               if (this.m4(var2, "royale.host")) {
                  this.plugin.game().stop(var2);
               }
               break;
            case 18:
               if (this.m4(var2, "royale.admin")) {
                  this.m3(var2, var2x -> {
                     if (var3.length >= 2 && var3[1].equalsIgnoreCase("team")) {
                        this.plugin.teamLobby(var2x.getLocation());
                        this.plugin.messages().send(var2x, "team-lobby-set");
                     } else {
                        this.plugin.lobby(var2x.getLocation());
                        this.plugin.messages().send(var2x, "lobby-set");
                     }
                  });
               }
               break;
            case 19:
               if (this.m4(var2, "royale.admin")) {
                  this.map(var2, var3);
               }
               break;
            case 20:
               if (this.m4(var2, "royale.admin")) {
                  this.m199(var2, var3);
               }
               break;
            case 21:
               if (this.m4(var2, "royale.admin")) {
                  this.give(var2, var3);
               }
               break;
            case 22:
               if (this.m4(var2, "royale.admin")) {
                  this.coins(var2, var3);
               }
               break;
            case 23:
               if (this.m4(var2, "royale.admin")) {
                  this.m155(var2);
               }
               break;
            case 24:
               if (this.m4(var2, "royale.admin")) {
                  this.m184(var2);
               }
               break;
            case 25:
               if (this.m4(var2, "royale.admin")) {
                  this.m229(var2, var3);
               }
               break;
            case 26:
               if (this.m4(var2, "royale.admin")) {
                  this.m304(var2, var3);
               }
               break;
            case 27:
            case 28:
               if (this.m4(var2, "royale.admin")) {
                  this.m259(var2, var3);
               }
               break;
            case 29:
               if (this.m4(var2, "royale.admin")) {
                  this.m308(var2, var3);
               }
               break;
            case 30:
               if (this.m4(var2, "royale.admin")) {
                  this.discord(var2, var3);
               }
               break;
            case 31:
            case 32:
               this.m3(var2, this::scoreboard);
               break;
            case 33:
               this.schedule(var2);
               break;
            case 34:
               this.m3(var2, this::jump);
               break;
            case 35:
               if (this.m4(var2, "royale.chat.manage")) {
                  this.chat(var2, var3);
               }
               break;
            case 36:
               if (this.m4(var2, "royale.admin")) {
                  long var7 = System.currentTimeMillis();
                  this.plugin.reload();
                  this.plugin.messages().send(var2, "reloaded", "{time}", String.valueOf(System.currentTimeMillis() - var7));
               }
               break;
            default:
               this.m1(var2);
         }
      }
   }

   private void m1(CommandSender var1) {
      boolean var2 = var1.hasPermission("royale.host");
      boolean var3 = var1.hasPermission("royale.admin");
      ArrayList var4 = new ArrayList();
      var4.add("&r");
      var4.add("&#FF55FF&lROYALE COMMANDS");
      var4.add("&r");
      var4.add("&#ff0000&l<> &7- Required, &a&l[] &7- Optional.");
      var4.add("&r");
      var4.add("&#FF55FF• /royale top [stat] - &fShow a leaderboard");
      var4.add("&#FF55FF• /royale spectate - &fWatch the running royale");
      var4.add("&#FF55FF• /royale leave - &fLeave the royale or sit the next one out");
      var4.add("&#FF55FF• /royale join - &fJoin the next royale again");
      var4.add("&#FF55FF• /royale status - &fShow the royale state");
      var4.add("&#FF55FF• /royale vote - &fVote for the event or the kit");
      var4.add("&#FF55FF• /royale history [id] - &fShow past match results");
      var4.add("&#FF55FF• /royale minimap - &fShow the match map in chat");
      var4.add("&#FF55FF• /royale scoreboard - &fToggle your scoreboard");
      var4.add("&#FF55FF• /royale schedule - &fShow the next scheduled event");
      var4.add("&#FF55FF• /royale jump - &fJump off the dragon");
      if (var1.hasPermission("royale.chat.manage")) {
         var4.add("&#FF55FF• /royale chat <pause|unpause|clear|announce> [message] - &fManage the chat");
      }

      var4.add("&#FF55FF• /royale host [event|vote] [mode] [minutes] [map] - &fHost an event");
      var4.add("&#FF55FF• /royale skip - &fSkip the countdown");
      var4.add("&#FF55FF• /royale cancel - &fCancel the event");
      var4.add("&#FF55FF• /royale setlobby [main|team] - &fSet the queue lobby or the team lobby");
      var4.add("&#FF55FF• /royale map import [source] [radius] [name] - &fImport a world or schematic as a map");
      var4.add("&#FF55FF• /royale startitems <kit|empty> - &fPick what players start with");
      var4.add("&#FF55FF• /royale map create <name> [radius] - &fCreate a map from your world");
      var4.add("&#FF55FF• /royale map prelobby <map> [clear] - &fSet where players wait before this map");
      var4.add("&#FF55FF• /royale map picker <map> [size|remove] - &fPlace the clickable spawn map wall");
      var4.add("&#FF55FF• /royale map art <map> - &fBuild the textured tab map");
      var4.add("&#FF55FF• /royale map delete <name> - &fDelete a map");
      var4.add("&#FF55FF• /royale map center <name> - &fSet the map center");
      var4.add("&#FF55FF• /royale map radius <name> <blocks> - &fSet the map radius");
      var4.add("&#FF55FF• /royale map height <name> <y> - &fSet the dragon flight height");
      var4.add("&#FF55FF• /royale map poi <name> <add|remove> <poi> - &fManage a point of interest");
      var4.add("&#FF55FF• /royale map chest <name> <1|2|3|random|remove> - &fSet the chest you look at");
      var4.add("&#FF55FF• /royale map scanchests <name> - &fFind every chest in the map");
      var4.add("&#FF55FF• /royale map van <name> <add|remove> - &fManage reboot vans");
      var4.add("&#FF55FF• /royale map spawn <name> <add|remove|clear> - &fManage arena spawn points");
      var4.add("&#FF55FF• /royale map events <name> [event...|all] - &fPick which events a map runs");
      var4.add("&#FF55FF• /royale kit <save|give|delete|list> [kit] [event|player] - &fManage arena kits");
      var4.add("&#FF55FF• /royale map info <name> - &fShow map details");
      var4.add("&#FF55FF• /royale map list - &fList all maps");
      var4.add("&#FF55FF• /royale map tp <name> - &fTeleport to a map");
      var4.add("&#FF55FF• /royale give <player> <item> [amount] - &fGive a custom item");
      var4.add("&#FF55FF• /royale coins <give|take|set> <player> <amount> - &fManage coins");
      var4.add("&#FF55FF• /royale refill - &fRefill every chest in the running royale");
      var4.add("&#FF55FF• /royale airdrop - &fDrop airdrops in the running royale now");
      var4.add("&#FF55FF• /royale bot add [amount] - &fAdd test bots that play like real players");
      var4.add("&#FF55FF• /royale bot remove <bot|all> - &fRemove test bots");
      var4.add("&#FF55FF• /royale bot mode <bot|all> <fight|follow|idle> - &fChange what test bots do");
      var4.add("&#FF55FF• /royale bot list - &fList the test bots");
      var4.add("&#FF55FF• /royale npc create <type> [id] - &fPlace a lobby NPC where you stand");
      var4.add("&#FF55FF• /royale npc <remove|move> <id> - &fRemove an NPC or move it to you");
      var4.add("&#FF55FF• /royale npc skin <id> <player|texture> - &fChange the skin of an NPC");
      var4.add("&#FF55FF• /royale npc list - &fList the lobby NPCs");
      var4.add("&#FF55FF• /royale hologram create <text|top> [id] - &fPlace a lobby hologram");
      var4.add("&#FF55FF• /royale hologram <remove|move> <id> - &fRemove a hologram or move it to you");
      var4.add("&#FF55FF• /royale hologram list - &fList the lobby holograms");
      var4.add("&#FF55FF• /royale pack [itemsadder|plugin|status] - &fChoose who sends the resource pack");
      var4.add("&#FF55FF• /royale discord <test|status|on|off> [event] - &fPreview the Discord announcements");
      var4.add("&#FF55FF• /royale reload - &fReload the config");
      var4.add("&r");

      for (String var6 : (java.util.Collection<String>) (var4)) {
         var1.sendMessage(TextCodec.translate(var6));
      }
   }

   private void discord(@NotNull CommandSender var1, @NotNull String[] var2) {
      String var3 = var2.length < 2 ? "status" : var2[1].toLowerCase(Locale.ROOT);
      String var4 = String.join(", ", WebhookClient.EVENTS);
      byte var6 = -1;
      switch (var3.hashCode()) {
         case -892481550:
            if (var3.equals("status")) {
               var6 = 1;
            }
            break;
         case 3551:
            if (var3.equals("on")) {
               var6 = 2;
            }
            break;
         case 109935:
            if (var3.equals("off")) {
               var6 = 3;
            }
            break;
         case 3556498:
            if (var3.equals("test")) {
               var6 = 0;
            }
      }

      switch (var6) {
         case 0:
            String var10 = var2.length < 3 ? "hosted" : var2[2].toLowerCase(Locale.ROOT);
            if (!WebhookClient.EVENTS.contains(var10)) {
               this.plugin.messages().send(var1, "discord-test-unknown", "{events}", var4);
               return;
            }

            this.plugin.discord().test(var10).thenAccept(var3x -> Bukkit.getScheduler().runTask(this.plugin, () -> {
                  if (var3x.isEmpty()) {
                     this.plugin.messages().send(var1, "discord-test-sent", "{event}", var10);
                  } else {
                     this.plugin.messages().send(var1, "discord-test-failed", "{error}", var3x);
                  }
               }));
            break;
         case 1:
            boolean var9 = this.plugin.config().getBoolean("discord.enabled", false);
            String var8 = this.plugin.config().getString("discord.webhook-url", "");
            this.plugin
               .messages()
               .send(
                  var1,
                  "discord-status",
                  "{state}",
                  var9 ? "enabled" : "disabled",
                  "{webhook}",
                  var8 != null && !var8.isBlank() ? "is set" : "is not set",
                  "{events}",
                  var4
               );
            break;
         case 2:
         case 3:
            boolean var7 = var3.equals("on");
            this.plugin.config().set("discord.enabled", var7);
            this.plugin.saveConfigFile();
            this.plugin.messages().send(var1, "discord-toggled", "{state}", var7 ? "enabled" : "disabled");
            break;
         default:
            this.m1(var1);
      }
   }

   private void m308(@NotNull CommandSender var1, @NotNull String[] var2) {
      ResourcePackHost var3 = this.plugin.pack();
      if (!var3.enabled()) {
         this.plugin.messages().send(var1, "pack-disabled");
      } else {
         String var4 = var2.length < 2 ? "status" : var2[1].toLowerCase(Locale.ROOT);
         switch (var4) {
            case "itemsadder":
               this.m303(var1, var3);
               break;
            case "plugin":
               this.m171(var1, var3);
               break;
            case "status":
               this.m90(var1, var3);
               break;
            default:
               this.m1(var1);
         }
      }
   }

   private void m303(@NotNull CommandSender var1, @NotNull ResourcePackHost var2) {
      if (!var2.isItemsAdderAvailable()) {
         this.plugin.messages().send(var1, "pack-itemsadder-missing");
      } else {
         try {
            boolean var3 = var2.useItemsAdder();
         } catch (IOException var5) {
            this.plugin.getLogger().warning("Could not copy the resource pack into ItemsAdder: " + var5.getMessage());
            this.plugin.messages().send(var1, "pack-itemsadder-failed", "{error}", String.valueOf(var5.getMessage()));
            return;
         }

         this.plugin.messages().send(var1, "pack-itemsadder-done");
         this.plugin.messages().send(var1, "pack-itemsadder-text-effects");
      }
   }

   private void m171(@NotNull CommandSender var1, @NotNull ResourcePackHost var2) {
      try {
         var2.usePlugin();
      } catch (IOException var4) {
         this.plugin.getLogger().warning("Could not remove the resource pack from ItemsAdder: " + var4.getMessage());
         this.plugin.messages().send(var1, "pack-plugin-failed", "{error}", String.valueOf(var4.getMessage()));
         return;
      }

      this.plugin.messages().send(var1, "pack-plugin-done");
      this.m90(var1, var2);
   }

   private void m90(@NotNull CommandSender var1, @NotNull ResourcePackHost var2) {
      if (var2.isServedByItemsAdder()) {
         this.plugin.messages().send(var1, "pack-status-itemsadder");
      } else {
         String var3 = var2.getPackUrl();
         if (var3 != null) {
            this.plugin.messages().send(var1, "pack-status-url", "{url}", var3);
         } else {
            int var4 = var2.getSelfHostPort();
            if (var4 > 0) {
               this.plugin.messages().send(var1, "pack-status-self-host", "{port}", String.valueOf(var4));
            } else {
               this.plugin.messages().send(var1, "pack-status-none");
            }
         }
      }
   }

   private void m229(@NotNull CommandSender var1, @NotNull String[] var2) {
      BotService var3 = this.plugin.getBotService();
      if (!var3.isSupported()) {
         this.plugin.messages().send(var1, "bot-unsupported");
      } else {
         String var4 = var2.length < 2 ? "list" : var2[1].toLowerCase(Locale.ROOT);
         switch (var4) {
            case "add":
               this.m270(var1, var2);
               break;
            case "remove":
               this.m326(var1, var2);
               break;
            case "mode":
               this.m231(var1, var2);
               break;
            case "list":
               this.m162(var1);
               break;
            default:
               this.m1(var1);
         }
      }
   }

   private void m270(@NotNull CommandSender var1, @NotNull String[] var2) {
      int var3 = Math.max(1, this.plugin.config().getInt("bots.max-per-command", 20));
      int var4 = var2.length < 3 ? 1 : Math.max(1, Math.min(var3, ItemFactory.parseInt(var2[2], 1)));
      Location var5 = var1 instanceof Player var6 ? var6.getLocation() : this.plugin.game().lobby();
      if (var5 == null) {
         var5 = ((World)Bukkit.getWorlds().get(0)).getSpawnLocation();
      }

      UUID var10 = var1 instanceof Player var7 ? var7.getUniqueId() : null;
      ArrayList var11 = new ArrayList();

      for (int var8 = 0; var8 < var4; var8++) {
         RoyalePlayer var9 = this.plugin.getBotService().spawn(var5, var10);
         if (var9 != null) {
            var11.add(var9.getName());
         }
      }

      if (var11.isEmpty()) {
         this.plugin.messages().send(var1, "bots-not-added");
      } else {
         this.plugin.messages().send(var1, "bots-added", "{amount}", String.valueOf(var11.size()), "{names}", String.join(", ", var11));
      }
   }

   private void m326(@NotNull CommandSender var1, @NotNull String[] var2) {
      if (var2.length < 3) {
         this.m1(var1);
      } else {
         BotService var3 = this.plugin.getBotService();
         if (var2[2].equalsIgnoreCase("all")) {
            this.plugin.messages().send(var1, "bots-removed", "{amount}", String.valueOf(var3.removeAll()));
         } else {
            RoyalePlayer var4 = var3.getBot(var2[2]);
            if (var4 == null) {
               this.plugin.messages().send(var1, "bot-unknown", "{name}", var2[2]);
            } else {
               var3.remove(var4.getUniqueId());
               this.plugin.messages().send(var1, "bot-removed", "{name}", var4.getName());
            }
         }
      }
   }

   private void m231(@NotNull CommandSender var1, @NotNull String[] var2) {
      if (var2.length < 4) {
         this.m1(var1);
      } else {
         NpcMode var3 = NpcMode.getByName(var2[3]);
         if (var3 == null) {
            this.plugin.messages().send(var1, "bot-mode-unknown");
         } else {
            BotService var4 = this.plugin.getBotService();
            if (!var2[2].equalsIgnoreCase("all")) {
               RoyalePlayer var7 = var4.getBot(var2[2]);
               if (var7 == null) {
                  this.plugin.messages().send(var1, "bot-unknown", "{name}", var2[2]);
               } else {
                  var7.setMode(var3);
                  this.plugin.messages().send(var1, "bot-mode-set", "{target}", var7.getName(), "{mode}", var3.getName());
               }
            } else {
               for (RoyalePlayer var6 : var4.getBots()) {
                  var6.setMode(var3);
               }

               this.plugin.messages().send(var1, "bot-mode-set", "{target}", "every bot", "{mode}", var3.getName());
            }
         }
      }
   }

   private void m162(@NotNull CommandSender var1) {
      ArrayList var2 = new ArrayList<>(this.plugin.getBotService().getBots());
      if (var2.isEmpty()) {
         this.plugin.messages().send(var1, "bots-empty");
      } else {
         this.plugin.messages().plain(var1, "bots-header", "{amount}", String.valueOf(var2.size()));
         int var3 = 1;

         for (RoyalePlayer var5 : (java.util.Collection<RoyalePlayer>) (var2)) {
            Player var6 = var5.getBukkitPlayer();
            String var7 = var6 == null ? "0" : String.valueOf((int)Math.ceil(var6.getHealth()));
            this.plugin
               .messages()
               .plain(var1, "bots-row", "{index}", String.valueOf(var3++), "{name}", var5.getName(), "{mode}", var5.getMode().getName(), "{health}", var7);
         }
      }
   }

   @NotNull
   private void m304(@NotNull CommandSender var1, @NotNull String[] var2) {
      String var3 = var2.length < 2 ? "list" : var2[1].toLowerCase(Locale.ROOT);
      byte var5 = -1;
      switch (var3.hashCode()) {
         case -1352294148:
            if (var3.equals("create")) {
               var5 = 0;
            }
            break;
         case -934610812:
            if (var3.equals("remove")) {
               var5 = 1;
            }
            break;
         case 3322014:
            if (var3.equals("list")) {
               var5 = 4;
            }
            break;
         case 3357649:
            if (var3.equals("move")) {
               var5 = 2;
            }
            break;
         case 3532157:
            if (var3.equals("skin")) {
               var5 = 3;
            }
      }

      switch (var5) {
         case 0:
            this.m3(var1, var2x -> this.m246(var2x, var2));
            break;
         case 1:
            this.m295(var1, var2);
            break;
         case 2:
            this.m3(var1, var2x -> this.m300(var2x, var2));
            break;
         case 3:
            this.m309(var1, var2);
            break;
         case 4:
            this.m203(var1);
            break;
         default:
            this.m1(var1);
      }
   }

   private void m246(@NotNull Player var1, @NotNull String[] var2) {
      if (var2.length < 3) {
         this.m1(var1);
      } else {
         NpcService var3 = this.plugin.getLobbyService();
         if (!var3.isSupported()) {
            this.plugin.messages().send(var1, "npc-unsupported");
         } else {
            MenuTab var4 = MenuTab.getByName(var2[2]);
            if (var4 == null) {
               this.plugin.messages().send(var1, "npc-unknown-type", "{type}", var2[2], "{types}", String.join(", ", NpcTypeNames.npcTypeNames()));
            } else {
               String var5 = var2.length > 3 ? var2[3].toLowerCase(Locale.ROOT) : this.m134(var4.getName(), true);
               if (!LOBBY_ID.matcher(var5).matches()) {
                  this.plugin.messages().send(var1, "lobby-invalid-id");
               } else if (var3.getNpc(var5) != null) {
                  this.plugin.messages().send(var1, "npc-exists", "{id}", var5);
               } else {
                  var3.putNpc(new NpcDefinition(var5, var4, StandingLocation.standing(var1)));
                  this.plugin.messages().send(var1, "npc-created", "{type}", var4.getName(), "{id}", var5);
               }
            }
         }
      }
   }

   private void m295(@NotNull CommandSender var1, @NotNull String[] var2) {
      if (var2.length < 3) {
         this.m1(var1);
      } else {
         NpcDefinition var3 = this.plugin.getLobbyService().getNpc(var2[2]);
         if (var3 == null) {
            this.plugin.messages().send(var1, "npc-unknown", "{id}", var2[2]);
         } else {
            this.plugin.getLobbyService().removeNpc(var3);
            this.plugin.messages().send(var1, "npc-removed", "{id}", var3.getId());
         }
      }
   }

   private void m300(@NotNull Player var1, @NotNull String[] var2) {
      if (var2.length < 3) {
         this.m1(var1);
      } else {
         NpcDefinition var3 = this.plugin.getLobbyService().getNpc(var2[2]);
         if (var3 == null) {
            this.plugin.messages().send(var1, "npc-unknown", "{id}", var2[2]);
         } else {
            var3.setLocation(StandingLocation.standing(var1));
            this.plugin.getLobbyService().putNpc(var3);
            this.plugin.messages().send(var1, "npc-moved", "{id}", var3.getId());
         }
      }
   }

   private void m309(@NotNull CommandSender var1, @NotNull String[] var2) {
      if (var2.length < 4) {
         this.m1(var1);
      } else {
         NpcDefinition var3 = this.plugin.getLobbyService().getNpc(var2[2]);
         if (var3 == null) {
            this.plugin.messages().send(var1, "npc-unknown", "{id}", var2[2]);
         } else {
            var3.setSkin(var2[3]);
            this.plugin.getLobbyService().putNpc(var3);
            this.plugin.messages().send(var1, "npc-skin", "{id}", var3.getId(), "{skin}", var2[3]);
         }
      }
   }

   private void m203(@NotNull CommandSender var1) {
      ArrayList var2 = new ArrayList<>(this.plugin.getLobbyService().getNpcs());
      if (var2.isEmpty()) {
         this.plugin.messages().send(var1, "npc-list-empty");
      } else {
         this.plugin.messages().plain(var1, "npc-list-header", "{count}", String.valueOf(var2.size()));
         int var3 = 1;

         for (NpcDefinition var5 : (java.util.Collection<NpcDefinition>) (var2)) {
            Location var6 = var5.getLocation();
            this.plugin
               .messages()
               .plain(
                  var1,
                  "npc-list-row",
                  "{n}",
                  String.valueOf(var3++),
                  "{id}",
                  var5.getId(),
                  "{type}",
                  var5.getNpcType().getName(),
                  "{x}",
                  String.valueOf(var6.getBlockX()),
                  "{y}",
                  String.valueOf(var6.getBlockY()),
                  "{z}",
                  String.valueOf(var6.getBlockZ())
               );
         }
      }
   }

   private void m259(@NotNull CommandSender var1, @NotNull String[] var2) {
      String var3 = var2.length < 2 ? "list" : var2[1].toLowerCase(Locale.ROOT);
      switch (var3) {
         case "create":
            this.m3(var1, var2x -> this.m194(var2x, var2));
            break;
         case "remove":
            this.m156(var1, var2);
            break;
         case "move":
            this.m3(var1, var2x -> this.m265(var2x, var2));
            break;
         case "list":
            this.m206(var1);
            break;
         default:
            this.m1(var1);
      }
   }

   private void m194(@NotNull Player var1, @NotNull String[] var2) {
      if (var2.length < 3) {
         this.m1(var1);
      } else {
         VanKind var3 = VanKind.getByName(var2[2]);
         if (var3 == null) {
            this.plugin.messages().send(var1, "hologram-unknown-type", "{type}", var2[2]);
         } else {
            String var4 = var2.length > 3 ? var2[3].toLowerCase(Locale.ROOT) : this.m134(var3 == VanKind.TOP ? "leaderboard" : "hologram", false);
            if (!LOBBY_ID.matcher(var4).matches()) {
               this.plugin.messages().send(var1, "lobby-invalid-id");
            } else {
               NpcService var5 = this.plugin.getLobbyService();
               if (var5.getHologram(var4) != null) {
                  this.plugin.messages().send(var1, "hologram-exists", "{id}", var4);
               } else {
                  Location var6 = var1.getEyeLocation();
                  var6.setPitch(0.0F);
                  Hologram var7 = new Hologram(var4, var3, var6);
                  if (var3 == VanKind.TOP) {
                     var7.setStats(List.of("wins", "kills", "rating"));
                  } else {
                     var7.setLines(this.plugin.titles().getStringList("lobby.holograms.text-default"));
                  }

                  var5.putHologram(var7);
                  this.plugin.messages().send(var1, "hologram-created", "{type}", var3.getName(), "{id}", var4);
               }
            }
         }
      }
   }

   private void m156(@NotNull CommandSender var1, @NotNull String[] var2) {
      if (var2.length < 3) {
         this.m1(var1);
      } else {
         Hologram var3 = this.plugin.getLobbyService().getHologram(var2[2]);
         if (var3 == null) {
            this.plugin.messages().send(var1, "hologram-unknown", "{id}", var2[2]);
         } else {
            this.plugin.getLobbyService().removeHologram(var3);
            this.plugin.messages().send(var1, "hologram-removed", "{id}", var3.getId());
         }
      }
   }

   private void m265(@NotNull Player var1, @NotNull String[] var2) {
      if (var2.length < 3) {
         this.m1(var1);
      } else {
         Hologram var3 = this.plugin.getLobbyService().getHologram(var2[2]);
         if (var3 == null) {
            this.plugin.messages().send(var1, "hologram-unknown", "{id}", var2[2]);
         } else {
            Location var4 = var1.getEyeLocation();
            var4.setPitch(0.0F);
            var3.setLocation(var4);
            this.plugin.getLobbyService().putHologram(var3);
            this.plugin.messages().send(var1, "hologram-moved", "{id}", var3.getId());
         }
      }
   }

   private void m206(@NotNull CommandSender var1) {
      ArrayList var2 = new ArrayList<>(this.plugin.getLobbyService().getHolograms());
      if (var2.isEmpty()) {
         this.plugin.messages().send(var1, "hologram-list-empty");
      } else {
         this.plugin.messages().plain(var1, "hologram-list-header", "{count}", String.valueOf(var2.size()));
         int var3 = 1;

         for (Hologram var5 : (java.util.Collection<Hologram>) (var2)) {
            Location var6 = var5.getLocation();
            this.plugin
               .messages()
               .plain(
                  var1,
                  "hologram-list-row",
                  "{n}",
                  String.valueOf(var3++),
                  "{id}",
                  var5.getId(),
                  "{type}",
                  var5.getHologramType().getName(),
                  "{x}",
                  String.valueOf(var6.getBlockX()),
                  "{y}",
                  String.valueOf(var6.getBlockY()),
                  "{z}",
                  String.valueOf(var6.getBlockZ())
               );
         }
      }
   }

   @NotNull
   private String m134(@NotNull String var1, boolean var2) {
      NpcService var3 = this.plugin.getLobbyService();
      String var4 = var1;
      int var5 = 2;

      while (var3.getNpc(var4) != null) {
         var4 = var1 + "-" + var5++;
      }

      return var4;
   }

   @NotNull
   private List<String> m250(@NotNull Context<CommandSender> var1) {
      String[] var2 = var1.getArgs();
      if (var2.length == 2) {
         String var7 = var1.getArg(1).toLowerCase(Locale.ROOT);
         return List.of("create", "remove", "move", "skin", "list").stream().filter(var1x -> var1x.startsWith(var7)).toList();
      } else {
         String var3 = var2[1].toLowerCase(Locale.ROOT);
         if (var2.length == 3 && var3.equals("create")) {
            return NpcTypeNames.npcTypeNames();
         } else if (var2.length == 3 && (var3.equals("remove") || var3.equals("move") || var3.equals("skin"))) {
            ArrayList var8 = new ArrayList();

            for (NpcDefinition var6 : this.plugin.getLobbyService().getNpcs()) {
               var8.add(var6.getId());
            }

            return var8;
         } else if (var2.length == 4 && var3.equals("skin")) {
            ArrayList var4 = new ArrayList<>(this.m17());
            var4.addAll(DEFAULT_SKINS);
            return var4;
         } else {
            return List.of();
         }
      }
   }

   @NotNull
   private List<String> m176(@NotNull Context<CommandSender> var1) {
      String[] var2 = var1.getArgs();
      if (var2.length == 2) {
         String var9 = var1.getArg(1).toLowerCase(Locale.ROOT);
         return List.of("create", "remove", "move", "list").stream().filter(var1x -> var1x.startsWith(var9)).toList();
      } else {
         String var3 = var2[1].toLowerCase(Locale.ROOT);
         if (var2.length == 3 && var3.equals("create")) {
            ArrayList var10 = new ArrayList();

            for (VanKind var8 : VanKind.values()) {
               var10.add(var8.getName());
            }

            return var10;
         } else if (var2.length == 3 && (var3.equals("remove") || var3.equals("move"))) {
            ArrayList var4 = new ArrayList();

            for (Hologram var6 : this.plugin.getLobbyService().getHolograms()) {
               var4.add(var6.getId());
            }

            return var4;
         } else {
            return List.of();
         }
      }
   }

   private List<String> m157(@NotNull Context<CommandSender> var1) {
      String[] var2 = var1.getArgs();
      if (var2.length == 2) {
         String var7 = var1.getArg(1).toLowerCase(Locale.ROOT);
         return List.of("add", "remove", "mode", "list").stream().filter(var1x -> var1x.startsWith(var7)).toList();
      } else {
         String var3 = var2[1].toLowerCase(Locale.ROOT);
         if (var2.length == 3 && var3.equals("add")) {
            return List.of("1", "2", "5", "10", "20");
         } else if (var2.length == 3 && (var3.equals("remove") || var3.equals("mode"))) {
            ArrayList var4 = new ArrayList();

            for (RoyalePlayer var6 : this.plugin.getBotService().getBots()) {
               var4.add(var6.getName());
            }

            var4.add("all");
            return var4;
         } else {
            if (var2.length == 4) {
               if (var3.equals("mode")) {
                  return List.of("fight", "follow", "idle");
               }
            }

            return List.of();
         }
      }
   }

   private void m155(@NotNull CommandSender var1) {
      Match var2 = this.plugin.game().match();
      if (var2 != null && !var2.ended() && var2.royale()) {
         var2.refillChests();
         this.plugin.messages().send(var1, "refill-forced");
      } else {
         this.plugin.messages().send(var1, "no-royale-running");
      }
   }

   private void m184(@NotNull CommandSender var1) {
      Match var2 = this.plugin.game().match();
      if (var2 != null && !var2.ended() && var2.royale() && var2.launched()) {
         var2.getAirdropService().launch();
         this.plugin.messages().send(var1, "airdrop-forced");
      } else {
         this.plugin.messages().send(var1, "no-royale-running");
      }
   }

   private boolean m4(CommandSender var1, String var2) {
      if (var1.hasPermission(var2)) {
         return true;
      } else {
         this.plugin.messages().send(var1, "no-permission");
         return false;
      }
   }

   private void m3(CommandSender var1, Consumer<Player> var2) {
      if (var1 instanceof Player var3) {
         var2.accept(var3);
      } else {
         this.plugin.messages().send(var1, "players-only");
      }
   }

   private void stats(Player var1, String[] var2) {
      SlotMenu.openFor(this.plugin, var1, var2.length < 2 ? null : var2[1]);
   }

   private void top(CommandSender var1, String[] var2) {
      String var3 = var2.length > 1 ? var2[1].toLowerCase(Locale.ROOT) : "wins";
      if (!Database.COLUMNS.contains(var3)) {
         var3 = "wins";
      }

      String var4 = var3;
      this.plugin
         .data()
         .top(var4, 10)
         .thenAccept(
            var3x -> {
               if (var3x.isEmpty()) {
                  this.plugin.messages().send(var1, "top-empty");
               } else {
                  var1.sendMessage(this.plugin.messages().raw("top-header", "{stat}", var4.toUpperCase(Locale.ROOT), "{count}", String.valueOf(var3x.size())));
                  int var4x = 1;

                  for (StatValue var6 : var3x) {
                     var1.sendMessage(
                        this.plugin
                           .messages()
                           .raw(
                              "top-row",
                              "{n}",
                              String.valueOf(var4x++),
                              "{player}",
                              var6.name() == null ? "?" : var6.name(),
                              "{value}",
                              TextFormat.number((long)var6.value())
                           )
                     );
                  }
               }
            }
         );
   }

   private void spectate(Player var1) {
      Match var2 = this.plugin.game().match();
      if (var2 == null || var2.ended()) {
         this.plugin.messages().send(var1, "not-running");
      } else if (!var2.isAlive(var1)) {
         if (this.plugin.getMinigameService().enabled()) {
            if (!this.plugin.getMinigameService().participant(var1.getUniqueId())) {
               if (!this.plugin.getMinigameService().enter(var1)) {
                  return;
               }
            }
         }

         var2.spectate(var1);
         this.plugin.messages().send(var1, "spectating");
      }
   }

   private void scoreboard(@NotNull Player var1) {
      if (this.plugin.config().getBoolean("hud.scoreboard.player-toggle", true) && this.plugin.config().getBoolean("hud.scoreboard.enabled", true)) {
         this.plugin.messages().send(var1, this.plugin.hud().toggleScoreboard(var1) ? "scoreboard-on" : "scoreboard-off");
      } else {
         this.plugin.messages().send(var1, "scoreboard-locked");
      }
   }

   private void schedule(@NotNull CommandSender var1) {
      String var2 = this.plugin.autoHost().next();
      if (var2 == null) {
         this.plugin.messages().send(var1, "schedule-none");
      } else {
         this.plugin.messages().send(var1, "schedule-next", "{time}", var2);
      }
   }

   private void jump(@NotNull Player var1) {
      Match var2 = this.plugin.game().match();
      if (var2 == null || !var2.riding(var1)) {
         this.plugin.messages().send(var1, "jump-not-riding");
      } else if (var2.bus() != null && var2.bus().canJump() && var2.launched()) {
         var2.drop(var1);
      } else {
         this.plugin.messages().send(var1, "jump-too-early");
      }
   }

   private void chat(@NotNull CommandSender var1, @NotNull String[] var2) {
      String var3 = var2.length < 2 ? "" : var2[1].toLowerCase(Locale.ROOT);
      byte var5 = -1;
      switch (var3.hashCode()) {
         case -934426579:
            if (var3.equals("resume")) {
               var5 = 2;
            }
            break;
         case -649620375:
            if (var3.equals("announce")) {
               var5 = 4;
            }
            break;
         case -280604931:
            if (var3.equals("unpause")) {
               var5 = 1;
            }
            break;
         case 94746189:
            if (var3.equals("clear")) {
               var5 = 3;
            }
            break;
         case 106440182:
            if (var3.equals("pause")) {
               var5 = 0;
            }
      }

      switch (var5) {
         case 0:
            this.plugin.getChatService().paused(true);
            this.plugin.messages().broadcast("chat-paused-on");
            break;
         case 1:
         case 2:
            this.plugin.getChatService().paused(false);
            this.plugin.messages().broadcast("chat-paused-off");
            break;
         case 3:
            for (Player var10 : Bukkit.getOnlinePlayers()) {
               if (!var10.hasPermission("royale.chat.bypass")) {
                  for (int var11 = 0; var11 < 100; var11++) {
                     var10.sendMessage(Component.empty());
                  }
               }
            }

            this.plugin.messages().send(Bukkit.getOnlinePlayers(), "chat-cleared", "{player}", var1.getName());
            break;
         case 4:
            if (var2.length < 3) {
               this.m1(var1);
               return;
            }

            String var6 = String.join(" ", Arrays.copyOfRange(var2, 2, var2.length));

            for (Player var8 : Bukkit.getOnlinePlayers()) {
               this.plugin.messages().plain(var8, "chat-announce", "{message}", var6);
            }
            break;
         default:
            this.m1(var1);
      }
   }

   private void minimap(@NotNull Player var1) {
      Match var2 = this.plugin.game().match();
      if (var2 != null && !var2.ended() && var1.getWorld().equals(var2.world()) && var2.mapRenderer().ready()) {
         int var3 = Math.max(5, Math.min(40, this.plugin.config().getInt("hud.tab-map.chat-size", 20)));
         var1.sendMessage(Component.empty());

         for (Component var5 : var2.mapRenderer().tab(var1, var2, var3)) {
            var1.sendMessage(var5);
         }
      } else {
         this.plugin.messages().send(var1, "minimap-none");
      }
   }

   private void history(@NotNull CommandSender var1, @NotNull String[] var2) {
      MatchHistory var3 = this.plugin.getHistoryService();
      if (var2.length >= 3 && var2[1].equalsIgnoreCase("export")) {
         if (this.m4(var1, "royale.host")) {
            MatchRecord var9 = var3.get(ItemFactory.parseInt(var2[2], -1));
            File var11 = var9 == null ? null : var3.export(var9);
            if (var11 == null) {
               this.plugin.messages().send(var1, "history-unknown");
            } else {
               this.plugin.messages().send(var1, "history-exported", "{file}", "history/" + var11.getName());
            }
         }
      } else if (var2.length < 2) {
         List var8 = var3.latest(Math.max(1, this.plugin.config().getInt("history.list-size", 8)));
         if (var8.isEmpty()) {
            this.plugin.messages().send(var1, "history-empty");
         } else {
            var1.sendMessage(this.plugin.messages().raw("history-header"));

            for (MatchRecord var12 : (java.util.Collection<MatchRecord>) (var8)) {
               TeamResult var7 = var12.entries().isEmpty() ? null : var12.entries().get(0);
               var1.sendMessage(
                  this.plugin
                     .messages()
                     .raw(
                        "history-line",
                        "{id}",
                        String.valueOf(var12.id()),
                        "{event}",
                        var12.event(),
                        "{mode}",
                        var12.mode(),
                        "{date}",
                        MatchHistory.date(var12.time()),
                        "{winner}",
                        var7 == null ? "-" : MatchHistory.roster(var7)
                     )
               );
            }
         }
      } else {
         MatchRecord var4 = var3.get(ItemFactory.parseInt(var2[1], -1));
         if (var4 == null) {
            this.plugin.messages().send(var1, "history-unknown");
         } else {
            var1.sendMessage(
               this.plugin
                  .messages()
                  .raw(
                     "history-detail-header",
                     "{id}",
                     String.valueOf(var4.id()),
                     "{event}",
                     var4.event(),
                     "{mode}",
                     var4.mode(),
                     "{map}",
                     var4.map(),
                     "{date}",
                     MatchHistory.date(var4.time())
                  )
            );

            for (TeamResult var6 : var4.entries()) {
               var1.sendMessage(
                  this.plugin
                     .messages()
                     .raw(
                        "history-detail-line",
                        "{place}",
                        MatchHistory.ordinal(var6.place()),
                        "{team}",
                        String.valueOf(var6.team()),
                        "{players}",
                        MatchHistory.roster(var6),
                        "{kills}",
                        String.valueOf(var6.kills())
                     )
               );
            }
         }
      }
   }

   private void staff(@NotNull Player var1, @NotNull String[] var2) {
      SessionRegistry var3 = this.plugin.getStaffService();
      String var4 = var2.length >= 2 ? var2[1].toLowerCase(Locale.ROOT) : "menu";
      if (var4.equals("leave")) {
         var3.leave(var1);
      } else {
         if (!var3.active(var1.getUniqueId())) {
            if (!var3.join(var1)) {
               return;
            }
         }

         byte var6 = -1;
         switch (var4.hashCode()) {
            case -1901805651:
               if (var4.equals("invisible")) {
                  var6 = 4;
               }
               break;
            case -1273775369:
               if (var4.equals("previous")) {
                  var6 = 2;
               }
               break;
            case 3377907:
               if (var4.equals("next")) {
                  var6 = 0;
               }
               break;
            case 3449395:
               if (var4.equals("prev")) {
                  var6 = 1;
               }
               break;
            case 92668751:
               if (var4.equals("admin")) {
                  var6 = 5;
               }
               break;
            case 466743410:
               if (var4.equals("visible")) {
                  var6 = 3;
               }
         }

         switch (var6) {
            case 0:
               var3.cycle(var1, 1);
               break;
            case 1:
            case 2:
               var3.cycle(var1, -1);
               break;
            case 3:
               if (!var3.visible(var1.getUniqueId())) {
                  var3.toggleVisible(var1);
               }
               break;
            case 4:
               if (var3.visible(var1.getUniqueId())) {
                  var3.toggleVisible(var1);
               }
               break;
            case 5:
               if (this.m4(var1, "royale.staff.admin")) {
                  new SimpleMenu(this.plugin).open(var1);
               }
               break;
            default:
               new MapArtMenu(this.plugin, 0).open(var1);
         }
      }
   }

   private void leave(Player var1) {
      Match var2 = this.plugin.game().match();
      if (this.plugin.getMinigameService().enabled()) {
         if (!this.plugin.getMinigameService().participant(var1.getUniqueId())) {
            this.plugin.messages().send(var1, "minigame-not-in");
         } else {
            if (var2 != null && var2.isAlive(var1)) {
               var2.eliminate(var1, null, true);
            }

            this.plugin.getMinigameService().exit(var1);
         }
      } else {
         if (var2 != null) {
            if (var1.getWorld().equals(var2.world())) {
               if (var2.isAlive(var1)) {
                  var2.eliminate(var1, null, true);
               }

               this.plugin.game().sendToLobby(var1);
               this.plugin.messages().send(var1, "left-game");
               return;
            }
         }

         if (!this.plugin.game().optedOut(var1.getUniqueId())) {
            this.plugin.game().toggleOptOut(var1.getUniqueId());
            this.plugin.messages().send(var1, "opted-out");
            this.plugin.game().giveLobbyItems(var1);
         } else {
            this.plugin.messages().send(var1, "opted-out");
         }
      }
   }

   private void join(Player var1) {
      if (this.plugin.getMinigameService().enabled()) {
         this.plugin.getMinigameService().enter(var1);
      } else {
         if (this.plugin.game().optedOut(var1.getUniqueId())) {
            this.plugin.game().toggleOptOut(var1.getUniqueId());
         }

         this.plugin.messages().send(var1, "opted-in");
      }
   }

   private void status(CommandSender var1) {
      MatchManager var2 = this.plugin.game();
      this.plugin
         .messages()
         .send(
            var1,
            "status",
            "{state}",
            var2.statusText(),
            "{event}",
            var2.state() == MatchPhase.IDLE ? "-" : var2.eventName(),
            "{mode}",
            var2.mode() == null ? "-" : var2.mode().name(),
            "{map}",
            var2.map() == null ? "-" : TextFormat.capitalize(var2.map().id())
         );
   }

   private void host(CommandSender var1, String[] var2) {
      if (var2.length == 1 && var1 instanceof Player var10) {
         if (this.plugin.game().state() != MatchPhase.IDLE) {
            this.plugin.messages().send(var1, "already-running");
         } else {
            new EventMenu(this.plugin).open(var10);
         }
      } else {
         int var3 = 1;
         EventDefinition var4 = this.plugin.events().first();
         if (var2.length > 1) {
            String var5 = var2[1].toLowerCase(Locale.ROOT);
            if (var5.equals("vote")) {
               var4 = null;
               var3++;
            } else if (this.plugin.events().get(var5) != null) {
               var4 = this.plugin.events().get(var5);
               var3++;
            } else if (this.plugin.modes().get(var5) == null) {
               this.plugin.messages().send(var1, "unknown-event", "{event}", var2[var3]);
               return;
            }
         }

         GameMode var11 = this.plugin.modes().get(var2.length > var3 ? var2[var3] : this.plugin.config().getString("settings.default-mode", "duos"));
         if (var11 == null) {
            this.plugin.messages().send(var1, "unknown-mode", "{mode}", var2.length > var3 ? var2[var3] : "");
         } else {
            var3++;
            int var6 = this.plugin.config().getInt("settings.default-countdown", 15);
            if (var2.length > var3) {
               var6 = Math.max(0, ItemFactory.parseInt(var2[var3], var6));
            }

            var3++;
            GameMap var7 = null;
            if (var2.length > var3) {
               var7 = this.plugin.maps().get(var2[var3]);
               if (var7 == null) {
                  this.plugin.messages().send(var1, "unknown-map", "{map}", var2[var3]);
                  return;
               }
            }

            this.plugin.game().host(var1, var4, var11, Math.max(5, var6 * 60), var7);
         }
      }
   }

   private void kit(CommandSender var1, String[] var2) {
      if (var2.length < 2) {
         this.m1(var1);
      } else {
         String var3 = var2[1].toLowerCase(Locale.ROOT);
         byte var5 = -1;
         switch (var3.hashCode()) {
            case -1335458389:
               if (var3.equals("delete")) {
                  var5 = 3;
               }
               break;
            case 3173137:
               if (var3.equals("give")) {
                  var5 = 2;
               }
               break;
            case 3322014:
               if (var3.equals("list")) {
                  var5 = 0;
               }
               break;
            case 3522941:
               if (var3.equals("save")) {
                  var5 = 1;
               }
         }

         switch (var5) {
            case 0:
               ArrayList var10 = new ArrayList<>(this.plugin.kits().all());
               var1.sendMessage(this.plugin.messages().raw("kit-list-header", "{count}", String.valueOf(var10.size())));
               int var11 = 1;

               for (KitDefinition var9 : (java.util.Collection<KitDefinition>) (var10)) {
                  var1.sendMessage(
                     this.plugin
                        .messages()
                        .raw("kit-list-row", "{n}", String.valueOf(var11++), "{kit}", var9.id(), "{events}", String.join(", ", var9.events()))
                  );
               }
               break;
            case 1:
               this.m3(var1, var3x -> {
                  if (var2.length < 4) {
                     this.m1(var1);
                  } else {
                     EventDefinition var4 = this.plugin.events().get(var2[3]);
                     if (var4 != null && !var4.royale()) {
                        String var5x = var2[2].toLowerCase(Locale.ROOT);
                        KitDefinition var6x = this.plugin.kits().get(var5x);
                        ArrayList var7x = new ArrayList();
                        if (var6x != null) {
                           var7x.addAll(var6x.events());
                        }

                        if (!var7x.contains(var4.id())) {
                           var7x.add(var4.id());
                        }

                        ItemStack[] var8x = new ItemStack[41];
                        ItemStack[] var9x = var3x.getInventory().getContents();

                        for (int var10x = 0; var10x < var8x.length && var10x < var9x.length; var10x++) {
                           var8x[var10x] = var9x[var10x] == null ? null : var9x[var10x].clone();
                        }

                        ItemStack var12 = var3x.getInventory().getItemInMainHand();
                        Material var11x = var12.getType().isAir() ? (var6x == null ? var4.icon() : var6x.icon()) : var12.getType();
                        this.plugin.kits().put(new KitDefinition(var5x, var6x == null ? TextFormat.capitalize(var5x) : var6x.name(), var11x, var7x, var8x));
                        this.plugin.messages().send(var3x, "kit-saved", "{kit}", var5x, "{event}", var4.name());
                     } else {
                        this.plugin.messages().send(var3x, "unknown-event", "{event}", var2[3]);
                     }
                  }
               });
               break;
            case 2:
               if (var2.length < 3) {
                  this.m1(var1);
                  return;
               }

               KitDefinition var6 = this.plugin.kits().get(var2[2]);
               if (var6 == null) {
                  this.plugin.messages().send(var1, "unknown-kit", "{kit}", var2[2]);
                  return;
               }

               Player var7 = var2.length > 3 ? Bukkit.getPlayerExact(var2[3]) : (var1 instanceof Player var8 ? var8 : null);
               if (var7 == null) {
                  this.plugin.messages().send(var1, "unknown-player");
                  return;
               }

               var6.apply(var7);
               this.plugin.messages().send(var1, "kit-given", "{kit}", var6.id(), "{player}", var7.getName());
               break;
            case 3:
               if (var2.length < 3) {
                  this.m1(var1);
                  return;
               }

               if (this.plugin.kits().remove(var2[2])) {
                  this.plugin.messages().send(var1, "kit-deleted", "{kit}", var2[2].toLowerCase(Locale.ROOT));
               } else {
                  this.plugin.messages().send(var1, "unknown-kit", "{kit}", var2[2]);
               }
               break;
            default:
               this.m1(var1);
         }
      }
   }

   private void give(CommandSender var1, String[] var2) {
      if (var2.length < 3) {
         this.m1(var1);
      } else {
         Player var3 = Bukkit.getPlayerExact(var2[1]);
         if (var3 == null) {
            this.plugin.messages().send(var1, "unknown-player");
         } else {
            ItemAbility var4 = ItemAbility.parse(var2[2]);
            int var5 = var2.length > 3 ? Math.max(1, ItemFactory.parseInt(var2[3], 1)) : 1;
            if (var4 != null && var4 != ItemAbility.REBOOT_CARD && var4 != ItemAbility.HEAD) {
               int var6 = var5;

               while (var6 > 0) {
                  ItemStack var7 = this.plugin.customItems().create(var4, var6);
                  int var11 = var7.getAmount();
                  var6 = var6 + ~var11 + 1;

                  for (ItemStack var9 : var3.getInventory().addItem(new ItemStack[]{var7}).values()) {
                     var3.getWorld().dropItemNaturally(var3.getLocation(), var9);
                  }
               }

               this.plugin.messages().send(var1, "given", "{amount}", String.valueOf(var5), "{item}", var4.id(), "{player}", var3.getName());
            } else {
               this.plugin.messages().send(var1, "unknown-item", "{item}", var2[2]);
            }
         }
      }
   }

   private void coins(CommandSender var1, String[] var2) {
      if (var2.length < 4) {
         this.m1(var1);
      } else {
         String var3 = var2[1].toLowerCase(Locale.ROOT);
         int var4 = ItemFactory.parseInt(var2[3], -1);
         if (var4 >= 0 && List.of("give", "take", "set").contains(var3)) {
            Player var5 = Bukkit.getPlayerExact(var2[2]);
            Consumer<PlayerAccount> var6 = var2x -> {
               switch (var3) {
                  case "give":
                     var2x.addCoins(var4);
                     break;
                  case "take":
                     int var5x = var2x.coins();
                     var2x.coins(var5x - var4);
                     break;
                  default:
                     var2x.coins(var4);
               }
            };
            if (var5 != null) {
               PlayerAccount var7 = this.plugin.data().get(var5);
               if (!var7.loaded()) {
                  this.plugin.messages().send(var1, "data-loading");
               } else {
                  var6.accept(var7);
                  this.plugin.data().save(var7);
                  this.plugin.messages().send(var1, "coins-updated", "{player}", var5.getName(), "{coins}", TextFormat.number((long)var7.coins()));
               }
            } else {
               this.plugin
                  .data()
                  .findByName(var2[2])
                  .thenAccept(
                     var4x -> {
                        if (var4x == null) {
                           this.plugin.messages().send(var1, "unknown-player");
                        } else {
                           this.plugin.data().edit(var4x, var2[2], var6);
                           this.plugin
                              .data()
                              .lookup(var4x, var2[2])
                              .thenAccept(
                                 var3xx -> this.plugin
                                       .messages()
                                       .send(
                                          var1,
                                          "coins-updated",
                                          "{player}",
                                          var3xx.name() == null ? var2[2] : var3xx.name(),
                                          "{coins}",
                                          TextFormat.number((long)var3xx.coins())
                                       )
                              );
                        }
                     }
                  );
            }
         } else {
            this.plugin.messages().send(var1, "coins-invalid");
         }
      }
   }

   private void map(CommandSender var1, String[] var2) {
      if (var2.length < 2) {
         this.m1(var1);
      } else {
         String var3 = var2[1].toLowerCase(Locale.ROOT);
         if (var3.equals("list")) {
            List var11 = this.plugin.maps().all();
            var1.sendMessage(this.plugin.messages().raw("map-list-header", "{count}", String.valueOf(var11.size())));
            int var12 = 1;

            for (GameMap var13 : (java.util.Collection<GameMap>) (var11)) {
               var1.sendMessage(
                  this.plugin
                     .messages()
                     .raw(
                        "map-list-row",
                        "{n}",
                        String.valueOf(var12++),
                        "{map}",
                        var13.id(),
                        "{radius}",
                        String.valueOf(var13.radius()),
                        "{chests}",
                        String.valueOf(var13.chests().size())
                     )
               );
            }
         } else if (var3.equals("import")) {
            this.m279(var1, var2);
         } else if (var2.length < 3) {
            this.m1(var1);
         } else {
            String var4 = var2[2].toLowerCase(Locale.ROOT);
            if (var3.equals("create")) {
               this.m3(var1, var3x -> this.m209(var3x, var4, var2));
            } else {
               GameMap var5 = this.plugin.maps().get(var4);
               if (var5 == null) {
                  this.plugin.messages().send(var1, "unknown-map", "{map}", var4);
               } else if (this.plugin.game().map() == var5 && this.plugin.game().state() != MatchPhase.IDLE && !var3.equals("info") && !var3.equals("tp")) {
                  this.plugin.messages().send(var1, "map-busy");
               } else {
                  byte var7 = -1;
                  switch (var3.hashCode()) {
                     case -1364013995:
                        if (var3.equals("center")) {
                           var7 = 1;
                        }
                        break;
                     case -1335458389:
                        if (var3.equals("delete")) {
                           var7 = 0;
                        }
                        break;
                     case -1291329255:
                        if (var3.equals("events")) {
                           var7 = 12;
                        }
                        break;
                     case -1282844909:
                        if (var3.equals("prelobby")) {
                           var7 = 10;
                        }
                        break;
                     case -1221029593:
                        if (var3.equals("height")) {
                           var7 = 3;
                        }
                        break;
                     case -988477298:
                        if (var3.equals("picker")) {
                           var7 = 11;
                        }
                        break;
                     case -938578798:
                        if (var3.equals("radius")) {
                           var7 = 2;
                        }
                        break;
                     case -645058993:
                        if (var3.equals("scanchests")) {
                           var7 = 6;
                        }
                        break;
                     case 3708:
                        if (var3.equals("tp")) {
                           var7 = 14;
                        }
                        break;
                     case 96867:
                        if (var3.equals("art")) {
                           var7 = 7;
                        }
                        break;
                     case 111178:
                        if (var3.equals("poi")) {
                           var7 = 4;
                        }
                        break;
                     case 116515:
                        if (var3.equals("van")) {
                           var7 = 8;
                        }
                        break;
                     case 3237038:
                        if (var3.equals("info")) {
                           var7 = 13;
                        }
                        break;
                     case 94627585:
                        if (var3.equals("chest")) {
                           var7 = 5;
                        }
                        break;
                     case 109638523:
                        if (var3.equals("spawn")) {
                           var7 = 9;
                        }
                  }

                  switch (var7) {
                     case 0:
                        this.plugin.maps().remove(var5.id());
                        this.plugin.messages().send(var1, "map-deleted", "{map}", var5.id());
                        break;
                     case 1:
                        this.m14(var1, var5, var2x -> {
                           var5.center(var2x.getLocation().getX(), var2x.getLocation().getZ());
                           this.plugin.maps().save();
                           this.plugin.messages().send(var2x, "map-center", "{map}", var5.id());
                        });
                        break;
                     case 2:
                        if (var2.length < 4) {
                           this.m1(var1);
                           return;
                        }

                        var5.radius(ItemFactory.parseInt(var2[3], var5.radius()));
                        this.plugin.maps().save();
                        this.plugin.messages().send(var1, "map-radius", "{map}", var5.id(), "{radius}", String.valueOf(var5.radius()));
                        break;
                     case 3:
                        if (var2.length < 4) {
                           this.m1(var1);
                           return;
                        }

                        var5.busHeight(ItemFactory.parseInt(var2[3], var5.busHeight()));
                        this.plugin.maps().save();
                        this.plugin.messages().send(var1, "map-height", "{map}", var5.id(), "{height}", String.valueOf(var5.busHeight()));
                        break;
                     case 4:
                        this.poi(var1, var5, var2);
                        break;
                     case 5:
                        this.m14(var1, var5, var3x -> this.chest(var3x, var5, var2));
                        break;
                     case 6:
                        this.m244(var1, var5);
                        break;
                     case 7:
                        this.plugin.mapArt().build(var5, var1);
                        break;
                     case 8:
                        this.m14(var1, var5, var3x -> this.van(var3x, var5, var2));
                        break;
                     case 9:
                        String var14 = var2.length > 3 ? var2[3].toLowerCase(Locale.ROOT) : "add";
                        if (var14.equals("clear")) {
                           var5.spawns().clear();
                           this.plugin.maps().save();
                           this.plugin.messages().send(var1, "spawn-cleared", "{map}", var5.id());
                           return;
                        }

                        this.m14(var1, var5, var3x -> {
                           Location var4x = var3x.getLocation();
                           if (var14.equals("remove")) {
                              EntityLocation var5x = null;
                              double var6 = 25.0;

                              for (EntityLocation var9x : var5.spawns()) {
                                 double var10x = var9x.x() - var4x.getX();
                                 double var12x = var9x.z() - var4x.getZ();
                                 double var14x = var10x * var10x + (var9x.y() - var4x.getY()) * (var9x.y() - var4x.getY()) + var12x * var12x;
                                 if (var14x < var6) {
                                    var6 = var14x;
                                    var5x = var9x;
                                 }
                              }

                              if (var5x == null) {
                                 this.plugin.messages().send(var3x, "spawn-none");
                              } else {
                                 var5.spawns().remove(var5x);
                                 this.plugin.maps().save();
                                 this.plugin.messages().send(var3x, "spawn-removed", "{map}", var5.id(), "{count}", String.valueOf(var5.spawns().size()));
                              }
                           } else {
                              var5.spawns().add(new EntityLocation(var4x.getX(), var4x.getY(), var4x.getZ(), var4x.getYaw(), var4x.getPitch()));
                              this.plugin.maps().save();
                              this.plugin.messages().send(var3x, "spawn-added", "{map}", var5.id(), "{count}", String.valueOf(var5.spawns().size()));
                           }
                        });
                        break;
                     case 10:
                        this.m3(
                           var1,
                           var3x -> {
                              if (var2.length > 3 && var2[3].equalsIgnoreCase("clear")) {
                                 var5.prelobby(null);
                                 this.plugin.maps().save();
                                 this.plugin.messages().send(var3x, "prelobby-cleared", "{map}", var5.id());
                              } else {
                                 Location var4x = var3x.getLocation();
                                 var5.prelobby(
                                    new SpawnPoint(var4x.getWorld().getName(), var4x.getX(), var4x.getY(), var4x.getZ(), var4x.getYaw(), var4x.getPitch())
                                 );
                                 this.plugin.maps().save();
                                 this.plugin.messages().send(var3x, "prelobby-set", "{map}", var5.id());
                              }
                           }
                        );
                        break;
                     case 11:
                        this.m3(
                           var1,
                           var3x -> {
                              String var4x = var2.length > 3 ? var2[3].toLowerCase(Locale.ROOT) : "";
                              if (var4x.equals("remove")) {
                                 if (var5.picker() == null) {
                                    this.plugin.messages().send(var3x, "picker-none");
                                 } else {
                                    var5.picker(null);
                                    this.plugin.maps().save();
                                    this.plugin.picker().hide();
                                    this.plugin.messages().send(var3x, "picker-removed", "{map}", var5.id());
                                 }
                              } else {
                                 RayTraceResult var5x = var3x.rayTraceBlocks(8.0);
                                 if (var5x != null && var5x.getHitBlock() != null && var5x.getHitBlockFace() != null && var5x.getHitBlockFace().getModY() == 0) {
                                    Block var6 = var5x.getHitBlock().getRelative(var5x.getHitBlockFace());
                                    int var7x = Math.max(1, Math.min(8, ItemFactory.parseInt(var4x, var5.picker() == null ? 4 : var5.picker().size())));
                                    var5.picker(
                                       new MapWall(var6.getWorld().getName(), var6.getX(), var6.getY(), var6.getZ(), var5x.getHitBlockFace().name(), var7x)
                                    );
                                    this.plugin.maps().save();
                                    this.plugin.picker().show(var5);
                                    this.plugin.messages().send(var3x, "picker-placed", "{map}", var5.id(), "{size}", String.valueOf(var7x));
                                 } else {
                                    this.plugin.messages().send(var3x, "picker-look");
                                 }
                              }
                           }
                        );
                        break;
                     case 12:
                        if (var2.length < 4) {
                           this.plugin
                              .messages()
                              .send(
                                 var1,
                                 "map-events",
                                 "{map}",
                                 var5.id(),
                                 "{events}",
                                 var5.events().isEmpty() ? this.plugin.messages().raw("all-events") : String.join(", ", var5.events())
                              );
                           return;
                        }

                        ArrayList var8 = new ArrayList();

                        for (int var9 = 3; var9 < var2.length; var9++) {
                           String var10 = var2[var9].toLowerCase(Locale.ROOT);
                           if (var10.equals("all")) {
                              var8.clear();
                              break;
                           }

                           if (this.plugin.events().get(var10) == null) {
                              this.plugin.messages().send(var1, "unknown-event", "{event}", var2[var9]);
                              return;
                           }

                           if (!var8.contains(var10)) {
                              var8.add(var10);
                           }
                        }

                        var5.events().clear();
                        var5.events().addAll(var8);
                        this.plugin.maps().save();
                        this.plugin
                           .messages()
                           .send(
                              var1,
                              "map-events",
                              "{map}",
                              var5.id(),
                              "{events}",
                              var8.isEmpty() ? this.plugin.messages().raw("all-events") : String.join(", ", var8)
                           );
                        break;
                     case 13:
                        this.info(var1, var5);
                        break;
                     case 14:
                        this.m3(var1, var2x -> {
                           World var3x = Bukkit.getWorld(var5.world());
                           if (var3x == null) {
                              if (this.plugin.maps().byWorld(var5.world()) == var5) {
                                 if (new File(this.plugin.worlds().parentFolder(), var5.world()).isDirectory()) {
                                    var3x = new WorldCreator(var5.world()).environment(Environment.NORMAL).generator(new VoidChunkGenerator()).createWorld();
                                 }
                              }
                           }

                           if (var3x == null) {
                              this.plugin.messages().send(var2x, "unknown-map", "{map}", var5.id());
                           } else {
                              int var5x = var3x.getHighestBlockYAt((int)var5.centerX(), (int)var5.centerZ());
                              Location var4x = new Location(var3x, var5.centerX(), (double)((var5x ^ 1) + ((var5x & 1) << 1)), var5.centerZ());
                              var2x.teleportAsync(var4x);
                              this.plugin.messages().send(var2x, "map-tp", "{map}", var5.id());
                           }
                        });
                        break;
                     default:
                        this.m1(var1);
                  }
               }
            }
         }
      }
   }

   private void m279(CommandSender var1, String[] var2) {
      if (var2.length < 3) {
         this.m3(var1, var1x -> PagedMenu.openFor(this.plugin, var1x));
      } else {
         Bukkit.getScheduler().runTaskAsynchronously(this.plugin, () -> {
            List var3 = this.plugin.mapImporter().sources();
            Bukkit.getScheduler().runTask(this.plugin, () -> {
               MapDefinition var4 = this.plugin.mapImporter().find(var3, var2[2]);
               if (var4 == null) {
                  this.plugin.messages().send(var1, "map-import-unknown", "{source}", var2[2]);
               } else {
                  int var5 = var4.detectedRadius();
                  if (var2.length > 3 && !var2[3].equalsIgnoreCase("detected")) {
                     var5 = ItemFactory.parseInt(var2[3], 0);
                     if (var5 < 16) {
                        this.plugin.messages().send(var1, "map-import-bad-radius");
                        return;
                     }
                  }

                  String var6 = var2.length > 4 ? PagedMenu.sanitize(var2[4]) : PagedMenu.sanitize(var4.name());
                  this.plugin.mapImporter().importMap(var4, var6.isEmpty() ? "map" : var6, var5, var1);
               }
            });
         });
      }
   }

   private void m199(CommandSender var1, String[] var2) {
      label24:
      if (var2.length >= 2) {
         if (!var2[1].equalsIgnoreCase("kit")) {
            if (!var2[1].equalsIgnoreCase("empty")) {
               break label24;
            }
         }

         String var3 = var2[1].toLowerCase(Locale.ROOT);
         this.plugin.config().set("loadout.start", var3);
         this.plugin.saveConfigFile();
         this.plugin.messages().send(var1, "start-items-set", "{mode}", var3.equals("empty") ? "no items" : "the kit");
         return;
      }

      this.m1(var1);
   }

   private void m209(Player var1, String var2, String[] var3) {
      if (this.plugin.maps().get(var2) != null) {
         this.plugin.messages().send(var1, "map-exists", "{map}", var2);
      } else {
         World var4 = var1.getWorld();
         Location var5 = this.plugin.lobby();
         if ((var5 == null || !var4.equals(var5.getWorld())) && !var4.equals(Bukkit.getWorlds().get(0)) && !this.plugin.worlds().isMatchWorld(var4)) {
            int var6 = var3.length > 3 ? Math.max(16, ItemFactory.parseInt(var3[3], 500)) : 500;
            GameMap var7 = new GameMap(var2, var4.getName(), var1.getLocation().getX(), var1.getLocation().getZ(), var6);
            this.plugin.maps().add(var7);
            this.plugin.messages().send(var1, "map-created", "{map}", var2, "{radius}", String.valueOf(var6));
         } else {
            this.plugin.messages().send(var1, "map-lobby-world");
         }
      }
   }

   private void m14(CommandSender var1, GameMap var2, Consumer<Player> var3) {
      this.m3(var1, var3x -> {
         if (!var3x.getWorld().getName().equalsIgnoreCase(var2.world())) {
            this.plugin.messages().send(var3x, "map-wrong-world", "{map}", var2.id());
         } else {
            var3.accept(var3x);
         }
      });
   }

   private void poi(CommandSender var1, GameMap var2, String[] var3) {
      if (var3.length < 5) {
         this.m1(var1);
      } else {
         String var4 = var3[3].toLowerCase(Locale.ROOT);
         String var5 = String.join(" ", Arrays.copyOfRange(var3, 4, var3.length)).trim();
         if (var4.equals("remove")) {
            Zone var6 = var2.poi(var5);
            if (var6 == null) {
               this.plugin.messages().send(var1, "poi-unknown", "{poi}", var5, "{map}", var2.id());
            } else {
               var2.pois().remove(var6);
               this.plugin.maps().save();
               this.plugin.messages().send(var1, "poi-removed", "{poi}", var6.name(), "{map}", var2.id());
            }
         } else {
            this.m14(var1, var2, var3x -> {
               Zone var4x = var2.poi(var5);
               if (var4x != null) {
                  var2.pois().remove(var4x);
               }

               Location var5x = var3x.getLocation();
               var2.pois().add(new Zone(var5, var5x.getX(), var5x.getY(), var5x.getZ(), 40));
               this.plugin.maps().save();
               this.plugin.messages().send(var3x, "poi-added", "{poi}", var5, "{map}", var2.id());
            });
         }
      }
   }

   private void chest(Player var1, GameMap var2, String[] var3) {
      if (var3.length < 4) {
         this.m1(var1);
      } else {
         Block var4 = var1.getTargetBlockExact(6);
         if (var4 != null && var4.getState() instanceof Container) {
            String var5 = var3[3].toLowerCase(Locale.ROOT);
            String var6 = String.valueOf(var4.getX());
            String var7 = String.valueOf(var4.getY());
            String var8 = String.valueOf(var4.getZ());
            if (var5.equals("remove")) {
               if (var2.removeChest(var4.getX(), var4.getY(), var4.getZ()) == null) {
                  this.plugin.messages().send(var1, "chest-unknown");
               } else {
                  this.plugin.maps().save();
                  this.plugin.messages().send(var1, "chest-removed", "{x}", var6, "{y}", var7, "{z}", var8);
               }
            } else {
               int var9 = var5.equals("random") ? 0 : Math.max(1, Math.min(3, ItemFactory.parseInt(var5, 1)));
               var2.putChest(new ChestKey(var4.getX(), var4.getY(), var4.getZ(), var9));
               this.plugin.maps().save();
               this.plugin.messages().send(var1, "chest-set", "{x}", var6, "{y}", var7, "{z}", var8, "{tier}", var9 == 0 ? "random" : "tier " + var9);
            }
         } else {
            this.plugin.messages().send(var1, "chest-not-container");
         }
      }
   }

   private void m244(CommandSender var1, GameMap var2) {
      World var3 = Bukkit.getWorld(var2.world());
      if (var3 == null) {
         this.plugin.messages().send(var1, "unknown-map", "{map}", var2.id());
      } else {
         new MapScanner(this.plugin).scan(var3, var2, var1, var3x -> {
            this.plugin.maps().save();
            this.plugin.messages().send(var1, "scan-done", "{found}", String.valueOf(var3x.chests()), "{map}", var2.id());
         });
      }
   }

   private void van(Player var1, GameMap var2, String[] var3) {
      if (var3.length < 4) {
         this.m1(var1);
      } else {
         String var4 = var3[3].toLowerCase(Locale.ROOT);
         Location var5 = var1.getLocation();
         if (var4.equals("remove")) {
            BlockVector var6 = null;
            double var7 = 25.0;

            for (BlockVector var10 : var2.vans()) {
               double var11 = var10.distanceSquared(var5.toVector());
               if (var11 <= var7) {
                  var7 = var11;
                  var6 = var10;
               }
            }

            if (var6 == null) {
               this.plugin.messages().send(var1, "van-none");
            } else {
               var2.vans().remove(var6);
               this.plugin.maps().save();
               this.plugin.messages().send(var1, "van-removed", "{map}", var2.id());
            }
         } else {
            var2.vans().add(new BlockVector(var5.getBlockX(), var5.getBlockY(), var5.getBlockZ()));
            this.plugin.maps().save();
            this.plugin.messages().send(var1, "van-added", "{map}", var2.id());
         }
      }
   }

   private void info(CommandSender var1, GameMap var2) {
      String var3 = var2.busHeight() > 0 ? String.valueOf(var2.busHeight()) : String.valueOf(this.plugin.config().getInt("bus.height", 190));

      for (String var5 : this.plugin
         .messages()
         .list(
            "map-info",
            "{map}",
            var2.id(),
            "{world}",
            var2.world(),
            "{center}",
            (int)var2.centerX() + ", " + (int)var2.centerZ(),
            "{radius}",
            String.valueOf(var2.radius()),
            "{height}",
            var3,
            "{chests}",
            String.valueOf(var2.chests().size()),
            "{pois}",
            String.valueOf(var2.pois().size()),
            "{vans}",
            String.valueOf(var2.vans().size()),
            "{prelobby}",
            var2.prelobby() == null
               ? "none"
               : var2.prelobby().world() + " " + (int)var2.prelobby().x() + ", " + (int)var2.prelobby().y() + ", " + (int)var2.prelobby().z(),
            "{picker}",
            var2.picker() == null ? "none" : var2.picker().size() + "x" + var2.picker().size()
         )) {
         var1.sendMessage(var5);
      }
   }

   @Completer(
      name = "royale"
   )
   public List<String> tabComplete(Context<CommandSender> var1) {
      String[] var2 = var1.getArgs();
      CommandSender var3 = (CommandSender)var1.getSender();
      boolean var4 = var3.hasPermission("royale.host");
      boolean var5 = var3.hasPermission("royale.admin");
      if (var2.length <= 1) {
         String var15 = var2.length == 0 ? "" : var1.getArg(0).toLowerCase(Locale.ROOT);
         ArrayList<String> var16 = new ArrayList<>(
            List.of("top", "spectate", "leave", "join", "status", "vote", "history", "minimap", "scoreboard", "schedule", "jump")
         );
         if (var3.hasPermission("royale.chat.manage")) {
            var16.add("chat");
         }

         if (var3.hasPermission("royale.staff")) {
            var16.add("staff");
         }

         var16.addAll(List.of("host", "skip", "cancel"));
         var16.addAll(
            List.of("setlobby", "map", "startitems", "kit", "give", "coins", "refill", "airdrop", "bot", "npc", "hologram", "pack", "discord", "reload")
         );
         return var16.stream().filter(var1x -> var1x.startsWith(var15)).toList();
      } else {
         String var6 = var2[0].toLowerCase(Locale.ROOT);
         byte var8 = -1;
         switch (var6.hashCode()) {
            case -505017823:
               if (var6.equals("hologram")) {
                  var8 = 5;
               }
               break;
            case 97735:
               if (var6.equals("bot")) {
                  var8 = 3;
               }
               break;
            case 109281:
               if (var6.equals("npc")) {
                  var8 = 4;
               }
               break;
            case 115029:
               if (var6.equals("top")) {
                  var8 = 0;
               }
               break;
            case 3052376:
               if (var6.equals("chat")) {
                  var8 = 2;
               }
               break;
            case 3208394:
               if (var6.equals("holo")) {
                  var8 = 6;
               }
               break;
            case 3432985:
               if (var6.equals("pack")) {
                  var8 = 8;
               }
               break;
            case 109757152:
               if (var6.equals("staff")) {
                  var8 = 1;
               }
               break;
            case 1671380268:
               if (var6.equals("discord")) {
                  var8 = 7;
               }
         }

         switch (var8) {
            case 0:
               return var2.length == 2 ? STATS : List.of();
            case 1:
               if (var3.hasPermission("royale.staff") && var2.length == 2) {
                  String var28 = var1.getArg(1).toLowerCase(Locale.ROOT);
                  ArrayList<String> var29 = new ArrayList<>(List.of("menu", "next", "prev", "visible", "invisible", "leave"));
                  if (var3.hasPermission("royale.staff.admin")) {
                     var29.add("admin");
                  }

                  return var29.stream().filter(var1x -> var1x.startsWith(var28)).toList();
               }

               return List.of();
            case 2:
               if (var3.hasPermission("royale.chat.manage") && var2.length == 2) {
                  String var27 = var1.getArg(1).toLowerCase(Locale.ROOT);
                  return List.of("pause", "unpause", "clear", "announce").stream().filter(var1x -> var1x.startsWith(var27)).toList();
               }

               return List.of();
            case 3:
               return this.m157(var1);
            case 4:
               return this.m250(var1);
            case 5:
            case 6:
               return this.m176(var1);
            case 7:
               int var32 = var2.length;
               String var26 = var1.getArg(var32 + -2 + 1).toLowerCase(Locale.ROOT);
               if (var2.length == 2) {
                  return List.of("test", "status", "on", "off").stream().filter(var1x -> var1x.startsWith(var26)).toList();
               } else {
                  if (var2.length == 3 && var2[1].equalsIgnoreCase("test")) {
                     return WebhookClient.EVENTS.stream().filter(var1x -> var1x.startsWith(var26)).toList();
                  }

                  return List.of();
               }
            case 8:
               if (var2.length != 2) {
                  return List.of();
               }

               String var25 = var1.getArg(1).toLowerCase(Locale.ROOT);
               return List.of("itemsadder", "plugin", "status").stream().filter(var1x -> var1x.startsWith(var25)).toList();
            default:
               if (var6.equals("host")) {
                  byte var7 = 0;
                  if (var2.length >= 2 && (var2[1].equalsIgnoreCase("vote") || this.plugin.events().get(var2[1]) != null)) {
                     var7 = 1;
                  }

                  if (var2.length == 2) {
                     String var19 = var1.getArg(1).toLowerCase(Locale.ROOT);
                     ArrayList<String> var24 = new ArrayList<>(this.plugin.events().ids());
                     var24.add("vote");
                     var24.addAll(this.plugin.modes().ids());
                     return var24.stream().filter(var1x -> var1x.startsWith(var19)).toList();
                  } else {
                     int var10000 = var2.length;
                     byte var13 = 2;
                     if (var10000 == (var13 | var7) + (var13 & var7)) {
                        ArrayList<String> var18 = new ArrayList<>(this.plugin.modes().ids());
                        var18.add("vote");
                        return var18;
                     } else {
                        var10000 = var2.length;
                        var13 = 3;
                        if (var10000 == (var13 | var7) + (var13 & var7)) {
                           return List.of("1", "5", "10", "15");
                        } else {
                           var10000 = var2.length;
                           var13 = 4;
                           if (var10000 == (var13 ^ var7) + ((var13 & var7) << 1)) {
                              boolean var10001 = true;
                              return this.plugin.maps().ids();
                           } else {
                              return List.of();
                           }
                        }
                     }
                  }
               } else {
                  switch (var6) {
                     case "give":
                        if (var2.length == 2) {
                           return this.m17();
                        } else if (var2.length == 3) {
                           return this.plugin.customItems().ids();
                        } else {
                           if (var2.length == 4) {
                              return List.of("1", "5", "10", "25", "64");
                           }

                           return List.of();
                        }
                     case "coins":
                        if (var2.length == 2) {
                           String var23 = var1.getArg(1).toLowerCase(Locale.ROOT);
                           return List.of("give", "take", "set").stream().filter(var1x -> var1x.startsWith(var23)).toList();
                        } else if (var2.length == 3) {
                           return this.m17();
                        } else {
                           if (var2.length == 4) {
                              return List.of("100", "500", "1000", "5000");
                           }

                           return List.of();
                        }
                     case "map":
                        return this.m237(var2, var1);
                     case "kit":
                        if (var2.length == 2) {
                           String var22 = var1.getArg(1).toLowerCase(Locale.ROOT);
                           return List.of("save", "give", "delete", "list").stream().filter(var1x -> var1x.startsWith(var22)).toList();
                        } else {
                           String var21 = var2[1].toLowerCase(Locale.ROOT);
                           if (var2.length == 3 && !var21.equals("list")) {
                              return var21.equals("save") ? List.of() : this.plugin.kits().ids();
                           } else {
                              if (var2.length == 4) {
                                 if (var21.equals("save")) {
                                    ArrayList var10 = new ArrayList();

                                    for (EventDefinition var12 : this.plugin.events().all()) {
                                       if (!var12.royale()) {
                                          var10.add(var12.id());
                                       }
                                    }

                                    return var10;
                                 }

                                 if (var21.equals("give")) {
                                    return this.m17();
                                 }
                              }

                              return List.of();
                           }
                        }
                     case "startitems":
                        if (var2.length == 2) {
                           String var20 = var1.getArg(1).toLowerCase(Locale.ROOT);
                           return List.of("kit", "empty").stream().filter(var1x -> var1x.startsWith(var20)).toList();
                        }

                        return List.of();
                     case "setlobby":
                        if (var2.length == 2) {
                           String var9 = var1.getArg(1).toLowerCase(Locale.ROOT);
                           return List.of("main", "team").stream().filter(var1x -> var1x.startsWith(var9)).toList();
                        }

                        return List.of();
                     default:
                        return List.of();
                  }
               }
         }
      }
   }

   private List<String> m237(String[] var1, Context<CommandSender> var2) {
      if (var1.length == 2) {
         String var8 = var2.getArg(1).toLowerCase(Locale.ROOT);
         return List.of(
               "import",
               "create",
               "delete",
               "center",
               "radius",
               "height",
               "poi",
               "chest",
               "scanchests",
               "van",
               "spawn",
               "prelobby",
               "picker",
               "art",
               "events",
               "info",
               "list",
               "tp"
            )
            .stream()
            .filter(var1x -> var1x.startsWith(var8))
            .toList();
      } else {
         String var3 = var1[1].toLowerCase(Locale.ROOT);
         if (var3.equals("import")) {
            if (var1.length == 3) {
               String var9 = var2.getArg(2).toLowerCase(Locale.ROOT);
               ArrayList var11 = new ArrayList();

               for (MapDefinition var14 : this.plugin.mapImporter().cachedSources()) {
                  if (var14.id().startsWith(var9)) {
                     var11.add(var14.id());
                  }
               }

               return var11;
            } else {
               return var1.length == 4 ? List.of("detected", "250", "500", "750", "1000") : List.of();
            }
         } else if (var1.length == 3) {
            return !var3.equals("create") && !var3.equals("list") ? this.plugin.maps().ids() : List.of();
         } else if (var1.length == 4) {
            switch (var3) {
               case "create":
               case "radius":
                  return List.of("250", "400", "500", "750", "1000");
               case "height":
                  return List.of("150", "190", "220", "250");
               case "poi":
               case "van":
                  return List.of("add", "remove");
               case "spawn":
                  return List.of("add", "remove", "clear");
               case "prelobby":
                  return List.of("clear");
               case "picker":
                  return List.of("2", "3", "4", "5", "6", "remove");
               case "events":
                  ArrayList var12 = new ArrayList<>(this.plugin.events().ids());
                  var12.add("all");
                  return var12;
               case "chest":
                  return List.of("1", "2", "3", "random", "remove");
               default:
                  return List.of();
            }
         } else if (var1.length >= 5 && var3.equals("events")) {
            return this.plugin.events().ids();
         } else {
            if (var1.length == 5) {
               if (var3.equals("poi") && var1[3].equalsIgnoreCase("remove")) {
                  GameMap var4 = this.plugin.maps().get(var1[2]);
                  if (var4 != null) {
                     ArrayList var5 = new ArrayList();

                     for (Zone var7 : var4.pois()) {
                        var5.add(var7.name());
                     }

                     return var5;
                  }
               }
            }

            return List.of();
         }
      }
   }

   private List<String> m17() {
      ArrayList var1 = new ArrayList();

      for (Player var3 : Bukkit.getOnlinePlayers()) {
         var1.add(var3.getName());
      }

      return var1;
   }
}
