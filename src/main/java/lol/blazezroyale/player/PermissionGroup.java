package lol.blazezroyale.player;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import lol.blazezroyale.match.TextCodec;
import lol.blazezroyale.server.TextFormat;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

public final class PermissionGroup {
   private final ConfigurationSection section;
   private final String prefix;
   private Predicate<Player> audience = var0 -> true;

   public PermissionGroup(ConfigurationSection var1) {
      this.section = var1;
      this.prefix = TextCodec.translate(var1 == null ? "" : var1.getString("prefix", ""));
   }

   public void audience(Predicate<Player> var1) {
      this.audience = var1;
   }

   public String prefix() {
      return this.prefix;
   }

   public boolean has(String var1) {
      if (this.section != null) {
         if (this.section.isSet(var1) && !this.section.getString(var1, "").isEmpty()) {
            return true;
         }
      }

      return false;
   }

   public String raw(String var1, String... var2) {
      String var3 = this.section == null ? null : this.section.getString(var1);
      if (var3 == null) {
         var3 = var1;
      }

      return TextCodec.translate(TextFormat.replace(var3, var2));
   }

   public List<String> list(String var1, String... var2) {
      ArrayList var3 = new ArrayList();
      if (this.section == null) {
         return var3;
      } else {
         for (String var5 : this.section.getStringList(var1)) {
            var3.add(TextCodec.translate(TextFormat.replace(var5, var2)));
         }

         return var3;
      }
   }

   public void send(CommandSender var1, String var2, String... var3) {
      if (this.section == null || !this.section.isSet(var2) || !this.section.getString(var2, "").isEmpty()) {
         var1.sendMessage(this.prefix + this.raw(var2, var3));
      }
   }

   public void plain(CommandSender var1, String var2, String... var3) {
      if (this.section == null || !this.section.isSet(var2) || !this.section.getString(var2, "").isEmpty()) {
         var1.sendMessage(this.raw(var2, var3));
      }
   }

   public void send(Iterable<? extends Player> var1, String var2, String... var3) {
      if (this.section == null || !this.section.isSet(var2) || !this.section.getString(var2, "").isEmpty()) {
         String var4 = this.prefix + this.raw(var2, var3);

         for (Player var6 : var1) {
            var6.sendMessage(var4);
         }
      }
   }

   public void broadcast(String var1, String... var2) {
      if (this.section != null) {
         if (this.section.isSet(var1) && this.section.getString(var1, "").isEmpty()) {
            return;
         }
      }

      String var3 = this.prefix + this.raw(var1, var2);

      for (Player var5 : Bukkit.getOnlinePlayers()) {
         if (this.audience.test(var5)) {
            var5.sendMessage(var3);
         }
      }

      Bukkit.getConsoleSender().sendMessage(var3);
   }
}
