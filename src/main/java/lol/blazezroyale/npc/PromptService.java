package lol.blazezroyale.npc;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import lol.blazez.royale.RoyalePlugin;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public final class PromptService {
   private final RoyalePlugin royalePlugin;
   private final Map<UUID, Consumer<String>> prompts = new ConcurrentHashMap<>();

   public PromptService(@NotNull RoyalePlugin var1) {
      this.royalePlugin = var1;
   }

   public void ask(@NotNull Player var1, @NotNull String var2, @NotNull Consumer<String> var3) {
      this.prompts.put(var1.getUniqueId(), var3);
      this.royalePlugin.messages().send(var1, var2);
   }

   public boolean pending(@NotNull UUID var1) {
      return this.prompts.containsKey(var1);
   }

   public void remove(@NotNull UUID var1) {
      this.prompts.remove(var1);
   }

   public boolean answer(@NotNull Player var1, @NotNull String var2) {
      Consumer var3 = this.prompts.remove(var1.getUniqueId());
      if (var3 == null) {
         return false;
      } else {
         Bukkit.getScheduler().runTask(this.royalePlugin, () -> {
            if (var2.trim().equalsIgnoreCase("cancel")) {
               this.royalePlugin.messages().send(var1, "prompt-cancelled");
               var3.accept(null);
            } else {
               var3.accept(var2.trim());
            }
         });
         return true;
      }
   }
}
