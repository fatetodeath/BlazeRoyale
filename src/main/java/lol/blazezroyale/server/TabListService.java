package lol.blazezroyale.server;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import lol.blazez.royale.RoyalePlugin;
import lol.blazezroyale.core.Database;
import lol.blazezroyale.core.StatValue;
import org.bukkit.Bukkit;
import org.bukkit.scheduler.BukkitTask;

public final class TabListService {
   private final RoyalePlugin plugin;
   private final Map<String, List<StatValue>> boards = new ConcurrentHashMap<>();
   private BukkitTask task;

   public TabListService(RoyalePlugin var1) {
      this.plugin = var1;
   }

   public void start() {
      this.task = Bukkit.getScheduler().runTaskTimer(this.plugin, this::refresh, 100L, 1200L);
   }

   public void stop() {
      if (this.task != null) {
         this.task.cancel();
      }
   }

   public void refresh() {
      for (String var2 : Database.COLUMNS) {
         this.plugin.data().top(var2, 10).thenAccept(var2x -> this.boards.put(var2, (List<StatValue>)var2x));
      }
   }

   public StatValue entry(String var1, int var2) {
      List var3 = this.boards.get(var1);
      return var3 != null && var2 >= 1 && var2 <= var3.size() ? (StatValue)var3.get(var2 + -2 + 1) : null;
   }
}
