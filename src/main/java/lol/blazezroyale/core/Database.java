package lol.blazezroyale.core;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.logging.Level;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.player.PlayerAccount;
import lol.blazezroyale.player.PlayerStatsSummary;
import org.bukkit.Bukkit;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

public final class Database {
   public static final Set<String> COLUMNS = Set.of("coins", "rating", "wins", "kills", "deaths", "games", "reboots", "xp");
   private final RoyalePlugin plugin;
   private final ExecutorService executor = Executors.newSingleThreadExecutor(var0 -> {
      Thread var1x = new Thread(var0, "BlazeRoyale-Data");
      var1x.setDaemon(true);
      return var1x;
   });
   private final Map<UUID, PlayerAccount> cache = new ConcurrentHashMap<>();
   private Connection connection;
   private String table;
   private boolean mysql;
   private String url;
   private String user;
   private String password;

   public Database(RoyalePlugin var1) {
      this.plugin = var1;
   }

   public void start() {
      ConfigurationSection var1 = this.plugin.config().getConfigurationSection("database");
      String var2 = var1 == null ? "SQLITE" : var1.getString("type", "SQLITE").toUpperCase(Locale.ROOT);
      this.table = var1 == null ? "royale_players" : var1.getString("table", "royale_players").replaceAll("[^A-Za-z0-9_]", "");
      this.mysql = var2.equals("MYSQL") || var2.equals("MARIADB");
      if (this.mysql) {
         this.url = "jdbc:mysql://"
            + var1.getString("host", "localhost")
            + ":"
            + var1.getInt("port", 3306)
            + "/"
            + var1.getString("name", "royale")
            + "?useSSL=false&allowPublicKeyRetrieval=true&characterEncoding=utf8";
         this.user = var1.getString("username", "root");
         this.password = var1.getString("password", "");
      } else {
         File var3 = new File(this.plugin.getDataFolder(), "data.db");
         this.url = "jdbc:sqlite:" + var3.getAbsolutePath();
      }

      this.executor
         .submit(
            () -> {
               try {
                  Connection var1x = this.connection();

                  try (Statement var2x = var1x.createStatement()) {
                     var2x.executeUpdate(
                        "CREATE TABLE IF NOT EXISTS "
                           + this.table
                           + " (uuid VARCHAR(36) NOT NULL PRIMARY KEY, name VARCHAR(16), coins INTEGER NOT NULL DEFAULT 0, rating INTEGER NOT NULL DEFAULT 0, wins INTEGER NOT NULL DEFAULT 0, kills INTEGER NOT NULL DEFAULT 0, deaths INTEGER NOT NULL DEFAULT 0, games INTEGER NOT NULL DEFAULT 0, reboots INTEGER NOT NULL DEFAULT 0, xp INTEGER NOT NULL DEFAULT 0, owned TEXT, selected TEXT)"
                     );
                  }

                  try (Statement var11 = var1x.createStatement()) {
                     var11.executeUpdate("ALTER TABLE " + this.table + " ADD COLUMN xp INTEGER NOT NULL DEFAULT 0");
                  } catch (SQLException var9) {
                  }
               } catch (SQLException var10) {
                  this.plugin.getLogger().log(Level.SEVERE, "Could not open the database, stats will not be saved.", (Throwable)var10);
               }
            }
         );
   }

   private Connection connection() throws SQLException {
      if (this.connection != null) {
         try {
            if (!this.connection.isClosed() && this.connection.isValid(2)) {
               return this.connection;
            }
         } catch (SQLException var5) {
         }

         try {
            this.connection.close();
         } catch (SQLException var4) {
         }
      }

      if (this.mysql) {
         try {
            Class.forName("com.mysql.cj.jdbc.Driver");
         } catch (ClassNotFoundException var3) {
         }

         this.connection = DriverManager.getConnection(this.url, this.user, this.password);
      } else {
         try {
            Class.forName("org.sqlite.JDBC");
         } catch (ClassNotFoundException var2) {
         }

         this.connection = DriverManager.getConnection(this.url);
      }

      return this.connection;
   }

   public PlayerAccount get(Player var1) {
      return this.cache.computeIfAbsent(var1.getUniqueId(), var1x -> new PlayerAccount(var1x, var1.getName()));
   }

   public PlayerAccount cached(UUID var1) {
      return this.cache.get(var1);
   }

   public Collection<PlayerAccount> online() {
      return this.cache.values();
   }

   public void load(Player var1) {
      PlayerAccount var2 = this.get(var1);
      var2.name(var1.getName());
      UUID var3 = var1.getUniqueId();
      this.executor
         .submit(
            () -> {
               PlayerStatsSummary var3x = this.m43(var3);
               Bukkit.getScheduler()
                  .runTask(
                     this.plugin,
                     () -> {
                        PlayerAccount var4 = this.cache.get(var3);
                        if (var4 != null && !var4.loaded()) {
                           if (var3x != null) {
                              var4.set(
                                 var3x.coins(),
                                 var3x.rating(),
                                 var3x.wins(),
                                 var3x.kills(),
                                 var3x.deaths(),
                                 var3x.games(),
                                 var3x.reboots(),
                                 var3x.xp(),
                                 var3x.owned(),
                                 var3x.selected()
                              );
                           }

                           var4.loaded(true);
                           this.plugin.hud().refresh(var1);
                           if (var1.isOnline()) {
                              this.plugin.game().showLevel(var1);
                           }
                        }
                     }
                  );
            }
         );
   }

   public void unload(Player var1) {
      PlayerAccount var2 = this.cache.remove(var1.getUniqueId());
      if (var2 != null && var2.loaded()) {
         this.save(var2);
      }
   }

   public void save(PlayerAccount var1) {
      if (var1.loaded() && !this.m117(var1.uuid())) {
         PlayerStatsSummary var2 = var1.snapshot();
         this.executor.submit(() -> this.m40(var2));
      }
   }

   private boolean m117(UUID var1) {
      return this.plugin.getBotService() != null && this.plugin.getBotService().contains(var1);
   }

   public void saveAll() {
      for (PlayerAccount var2 : this.cache.values()) {
         this.save(var2);
      }
   }

   public void edit(UUID var1, String var2, Consumer<PlayerAccount> var3) {
      PlayerAccount var4 = this.cache.get(var1);
      if (var4 != null) {
         if (var4.loaded()) {
            var3.accept(var4);
            this.save(var4);
            return;
         }
      }

      if (!this.m117(var1)) {
         this.executor
            .submit(
               () -> {
                  PlayerStatsSummary var4x = this.m43(var1);
                  PlayerAccount var5 = new PlayerAccount(var1, var2);
                  if (var4x != null) {
                     var5.set(
                        var4x.coins(),
                        var4x.rating(),
                        var4x.wins(),
                        var4x.kills(),
                        var4x.deaths(),
                        var4x.games(),
                        var4x.reboots(),
                        var4x.xp(),
                        var4x.owned(),
                        var4x.selected()
                     );
                     if (var2 == null) {
                        var5.name(var4x.name());
                     }
                  }

                  var5.loaded(true);
                  var3.accept(var5);
                  this.m40(var5.snapshot());
               }
            );
      }
   }

   public CompletableFuture<PlayerAccount> lookup(UUID var1, String var2) {
      PlayerAccount var3 = this.cache.get(var1);
      if (var3 != null && var3.loaded()) {
         return CompletableFuture.completedFuture(var3);
      } else {
         CompletableFuture var4 = new CompletableFuture();
         this.executor
            .submit(
               () -> {
                  PlayerStatsSummary var4x = this.m43(var1);
                  PlayerAccount var5 = new PlayerAccount(var1, var2);
                  if (var4x != null) {
                     var5.set(
                        var4x.coins(),
                        var4x.rating(),
                        var4x.wins(),
                        var4x.kills(),
                        var4x.deaths(),
                        var4x.games(),
                        var4x.reboots(),
                        var4x.xp(),
                        var4x.owned(),
                        var4x.selected()
                     );
                     var5.name(var4x.name());
                  }

                  var5.loaded(true);
                  Bukkit.getScheduler().runTask(this.plugin, () -> var4.complete(var5));
               }
            );
         return var4;
      }
   }

   public CompletableFuture<UUID> findByName(String var1) {
      CompletableFuture var2 = new CompletableFuture();
      this.executor.submit(() -> {
         UUID var3 = null;

         try (PreparedStatement var4 = this.connection().prepareStatement("SELECT uuid FROM " + this.table + " WHERE LOWER(name) = ? LIMIT 1")) {
            var4.setString(1, var1.toLowerCase(Locale.ROOT));

            try (ResultSet var5 = var4.executeQuery()) {
               if (var5.next()) {
                  var3 = UUID.fromString(var5.getString(1));
               }
            }
         } catch (IllegalArgumentException | SQLException var12) {
            this.plugin.getLogger().warning("Could not look up " + var1 + ": " + var12.getMessage());
         }

         UUID var13 = var3;
         Bukkit.getScheduler().runTask(this.plugin, () -> var2.complete(var13));
      });
      return var2;
   }

   public CompletableFuture<List<StatValue>> top(String var1, int var2) {
      CompletableFuture var3 = new CompletableFuture();
      if (!COLUMNS.contains(var1)) {
         var3.complete(List.of());
         return var3;
      } else {
         this.executor
            .submit(
               () -> {
                  ArrayList var4 = new ArrayList();

                  try (PreparedStatement var5 = this.connection()
                        .prepareStatement("SELECT uuid, name, " + var1 + " FROM " + this.table + " ORDER BY " + var1 + " DESC LIMIT ?")) {
                     var5.setInt(1, var2);

                     try (ResultSet var6 = var5.executeQuery()) {
                        while (var6.next()) {
                           var4.add(new StatValue(UUID.fromString(var6.getString(1)), var6.getString(2), var6.getInt(3)));
                        }
                     }
                  } catch (IllegalArgumentException | SQLException var13) {
                     this.plugin.getLogger().warning("Could not read the " + var1 + " leaderboard: " + var13.getMessage());
                  }

                  if (this.plugin.isEnabled()) {
                     Bukkit.getScheduler().runTask(this.plugin, () -> var3.complete(var4));
                  } else {
                     var3.complete(var4);
                  }
               }
            );
         return var3;
      }
   }

   public CompletableFuture<List<PlayerStats>> panelRows(int var1) {
      CompletableFuture var2 = new CompletableFuture();
      this.executor
         .submit(
            () -> {
               ArrayList var3 = new ArrayList();

               try (PreparedStatement var4 = this.connection()
                     .prepareStatement("SELECT uuid, name, wins, kills, deaths, games, rating FROM " + this.table + " ORDER BY wins DESC, kills DESC LIMIT ?")) {
                  var4.setInt(1, var1);

                  try (ResultSet var5 = var4.executeQuery()) {
                     while (var5.next()) {
                        var3.add(
                           new PlayerStats(var5.getString(1), var5.getString(2), var5.getInt(3), var5.getInt(4), var5.getInt(5), var5.getInt(6), var5.getInt(7))
                        );
                     }
                  }
               } catch (SQLException var12) {
                  this.plugin.getLogger().warning("Could not read the panel player rows: " + var12.getMessage());
               }

               if (this.plugin.isEnabled()) {
                  Bukkit.getScheduler().runTask(this.plugin, () -> var2.complete(var3));
               } else {
                  var2.complete(var3);
               }
            }
         );
      return var2;
   }

   private PlayerStatsSummary m43(UUID var1) {
      try {
         PlayerStatsSummary var11;
         try (PreparedStatement var2 = this.connection()
               .prepareStatement("SELECT name, coins, rating, wins, kills, deaths, games, reboots, owned, selected, xp FROM " + this.table + " WHERE uuid = ?")) {
            var2.setString(1, var1.toString());

            try (ResultSet var3 = var2.executeQuery()) {
               if (!var3.next()) {
                  return null;
               }

               var11 = new PlayerStatsSummary(
                  var1,
                  var3.getString(1),
                  var3.getInt(2),
                  var3.getInt(3),
                  var3.getInt(4),
                  var3.getInt(5),
                  var3.getInt(6),
                  var3.getInt(7),
                  var3.getInt(8),
                  var3.getInt(11),
                  var3.getString(9),
                  var3.getString(10)
               );
            }
         }

         return var11;
      } catch (SQLException var10) {
         this.plugin.getLogger().warning("Could not load data for " + var1 + ": " + var10.getMessage());
         return null;
      }
   }

   private void m40(PlayerStatsSummary var1) {
      String var2;
      if (this.mysql) {
         var2 = "INSERT INTO "
            + this.table
            + " (uuid, name, coins, rating, wins, kills, deaths, games, reboots, owned, selected, xp) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) ON DUPLICATE KEY UPDATE name = VALUES(name), coins = VALUES(coins), rating = VALUES(rating), wins = VALUES(wins), kills = VALUES(kills), deaths = VALUES(deaths), games = VALUES(games), reboots = VALUES(reboots), owned = VALUES(owned), selected = VALUES(selected), xp = VALUES(xp)";
      } else {
         var2 = "INSERT INTO "
            + this.table
            + " (uuid, name, coins, rating, wins, kills, deaths, games, reboots, owned, selected, xp) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?) ON CONFLICT(uuid) DO UPDATE SET name = excluded.name, coins = excluded.coins, rating = excluded.rating, wins = excluded.wins, kills = excluded.kills, deaths = excluded.deaths, games = excluded.games, reboots = excluded.reboots, owned = excluded.owned, selected = excluded.selected, xp = excluded.xp";
      }

      try (PreparedStatement var3 = this.connection().prepareStatement(var2)) {
         var3.setString(1, var1.uuid().toString());
         var3.setString(2, var1.name());
         var3.setInt(3, var1.coins());
         var3.setInt(4, var1.rating());
         var3.setInt(5, var1.wins());
         var3.setInt(6, var1.kills());
         var3.setInt(7, var1.deaths());
         var3.setInt(8, var1.games());
         var3.setInt(9, var1.reboots());
         var3.setString(10, var1.owned());
         var3.setString(11, var1.selected());
         var3.setInt(12, var1.xp());
         var3.executeUpdate();
      } catch (SQLException var8) {
         this.plugin.getLogger().warning("Could not save data for " + var1.name() + ": " + var8.getMessage());
      }
   }

   public void shutdown() {
      for (PlayerAccount var2 : this.cache.values()) {
         if (var2.loaded()) {
            PlayerStatsSummary var3 = var2.snapshot();
            this.executor.submit(() -> this.m40(var3));
         }
      }

      this.executor.shutdown();

      try {
         if (!this.executor.awaitTermination(10L, TimeUnit.SECONDS)) {
            this.plugin.getLogger().warning("Timed out while saving player data.");
         }
      } catch (InterruptedException var5) {
         Thread.currentThread().interrupt();
      }

      try {
         if (this.connection != null) {
            this.connection.close();
         }
      } catch (SQLException var4) {
      }
   }
}
