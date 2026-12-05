package lol.blazez.royale.libs.command.minecraft.command;

import java.util.Map;
import java.util.concurrent.Executor;
import lol.blazez.royale.libs.command.minecraft.command.argument.AdapterMap;
import lol.blazez.royale.libs.command.minecraft.command.argument.TypeAdapter;
import lol.blazez.royale.libs.command.minecraft.command.argument.eval.MethodEvaluator;
import lol.blazez.royale.libs.command.minecraft.command.command.CommandHolder;
import lol.blazez.royale.libs.command.minecraft.command.command.CommandInfo;
import lol.blazez.royale.libs.command.minecraft.command.executor.CommandExecutor;
import lol.blazez.royale.libs.command.minecraft.command.executor.CompleterExecutor;
import lol.blazez.royale.libs.command.minecraft.command.message.MessageHolder;
import org.jetbrains.annotations.Nullable;

public interface CommandFrame<P, S, C extends CommandHolder<S, ? extends C>> {
   P getPlugin();

   AdapterMap getAdapterMap();

   MessageHolder getMessageHolder();

   Map<String, C> getCommandMap();

   MethodEvaluator getMethodEvaluator();

   @Nullable
   Executor getExecutor();

   C getCommand(String var1);

   default <T> void registerAdapter(Class<T> var1, TypeAdapter<T> var2) {
      this.getAdapterMap().put(var1, var2);
   }

   void registerCommands(Object... var1);

   void registerCommand(CommandInfo var1, CommandExecutor<S> var2);

   void registerCompleter(String var1, CompleterExecutor<S> var2);

   boolean unregisterCommand(String var1);
}
