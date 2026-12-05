package lol.blazez.royale.libs.command.bukkit.command;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import lol.blazez.royale.libs.command.bukkit.command.command.BukkitCommand;
import lol.blazez.royale.libs.command.bukkit.command.executor.BukkitCommandExecutor;
import lol.blazez.royale.libs.command.bukkit.command.executor.BukkitCompleterExecutor;
import lol.blazez.royale.libs.command.minecraft.command.CommandFrame;
import lol.blazez.royale.libs.command.minecraft.command.annotation.Command;
import lol.blazez.royale.libs.command.minecraft.command.annotation.Completer;
import lol.blazez.royale.libs.command.minecraft.command.argument.AdapterMap;
import lol.blazez.royale.libs.command.minecraft.command.argument.eval.MethodEvaluator;
import lol.blazez.royale.libs.command.minecraft.command.command.CommandInfo;
import lol.blazez.royale.libs.command.minecraft.command.exception.CommandException;
import lol.blazez.royale.libs.command.minecraft.command.executor.CommandExecutor;
import lol.blazez.royale.libs.command.minecraft.command.executor.CompleterExecutor;
import lol.blazez.royale.libs.command.minecraft.command.message.MessageHolder;
import lombok.NonNull;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.Server;
import org.bukkit.command.CommandMap;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.jetbrains.annotations.NotNull;

public final class BukkitFrame implements CommandFrame<Plugin, CommandSender, BukkitCommand> {
   private final Plugin plugin;
   private final AdapterMap adapterMap;
   private final MessageHolder messageHolder;
   private final Map<String, BukkitCommand> commandMap;
   private final MethodEvaluator methodEvaluator;
   private final CommandMap bukkitCommandMap;
   private Executor executor;

   public BukkitFrame(@NonNull @NotNull Plugin var1, @NonNull @NotNull AdapterMap var2) {
      if (var1 == null) {
         throw new NullPointerException("plugin is marked non-null but is null");
      } else if (var2 == null) {
         throw new NullPointerException("adapterMap is marked non-null but is null");
      } else {
         this.plugin = var1;
         this.adapterMap = var2;
         this.messageHolder = new MessageHolder();
         this.commandMap = new HashMap<>();
         this.methodEvaluator = new MethodEvaluator(var2);

         try {
            Server var3 = Bukkit.getServer();
            Method var4 = var3.getClass().getMethod("getCommandMap");
            this.bukkitCommandMap = (CommandMap)var4.invoke(var3);
         } catch (IllegalAccessException | InvocationTargetException | NoSuchMethodException var5) {
            throw new CommandException(var5);
         }
      }
   }

   public BukkitFrame(@NonNull @NotNull Plugin var1, boolean var2) {
      this(var1, new AdapterMap(var2));
      if (var1 == null) {
         throw new NullPointerException("plugin is marked non-null but is null");
      } else {
         this.registerAdapter(Player.class, Bukkit::getPlayer);
         this.registerAdapter(OfflinePlayer.class, Bukkit::getOfflinePlayer);
      }
   }

   public BukkitFrame(Plugin var1) {
      this(var1, true);
   }

   public BukkitCommand getCommand(String var1) {
      return this.getOrRegisterCommand(var1, null);
   }

   private BukkitCommand getOrRegisterCommand(String var1, Consumer<BukkitCommand> var2) {
      String[] var3 = var1.split("\\.");
      String var4 = var3[0];
      BukkitCommand var5 = this.commandMap.get(var4);
      if (var5 == null) {
         var5 = new BukkitCommand(this, var4, 0);
         this.commandMap.put(var4, var5);
         if (var3.length > 1) {
            this.bukkitCommandMap.register(this.plugin.getName(), var5);
         }
      }

      var5 = var5.createRecursive(var1);
      if (var2 != null) {
         var2.accept(var5);
      }

      if (var5.getPosition() == 0) {
         this.bukkitCommandMap.register(this.plugin.getName(), var5);
      }

      return var5;
   }

   @Override
   public void registerCommands(Object... var1) {
      for (Object var5 : var1) {
         for (Method var9 : var5.getClass().getDeclaredMethods()) {
            Command var10 = var9.getAnnotation(Command.class);
            if (var10 != null) {
               this.registerCommand(new CommandInfo(var10), new BukkitCommandExecutor(this, var9, var5));
            } else {
               Completer var11 = var9.getAnnotation(Completer.class);
               if (var11 != null) {
                  this.registerCompleter(var11.name(), new BukkitCompleterExecutor(var9, var5));
               }
            }
         }
      }
   }

   @Override
   public void registerCommand(CommandInfo var1, CommandExecutor<CommandSender> var2) {
      this.getOrRegisterCommand(var1.getName(), var2x -> var2x.initCommand(var1, var2));
   }

   @Override
   public void registerCompleter(String var1, CompleterExecutor<CommandSender> var2) {
      this.getOrRegisterCommand(var1, var1x -> var1x.initCompleter(var2));
   }

   @Override
   public boolean unregisterCommand(String var1) {
      BukkitCommand var2 = this.commandMap.remove(var1);
      return var2 != null && var2.unregister(this.bukkitCommandMap);
   }

   public Plugin getPlugin() {
      return this.plugin;
   }

   @Override
   public AdapterMap getAdapterMap() {
      return this.adapterMap;
   }

   @Override
   public MessageHolder getMessageHolder() {
      return this.messageHolder;
   }

   @Override
   public Map<String, BukkitCommand> getCommandMap() {
      return this.commandMap;
   }

   @Override
   public MethodEvaluator getMethodEvaluator() {
      return this.methodEvaluator;
   }

   @Override
   public Executor getExecutor() {
      return this.executor;
   }

   public void setExecutor(Executor var1) {
      this.executor = var1;
   }
}
