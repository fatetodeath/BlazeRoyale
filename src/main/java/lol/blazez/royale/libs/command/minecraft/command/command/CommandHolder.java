package lol.blazez.royale.libs.command.minecraft.command.command;

import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import lol.blazez.royale.libs.command.minecraft.command.CommandInfoIterator;
import lol.blazez.royale.libs.command.minecraft.command.executor.CommandExecutor;
import lol.blazez.royale.libs.command.minecraft.command.executor.CompleterExecutor;
import org.jetbrains.annotations.NotNull;

public interface CommandHolder<S, C extends CommandHolder<S, C>> extends Iterable<CommandHolder<?, ?>> {
   int getPosition();

   CommandExecutor<S> getCommandExecutor();

   CompleterExecutor<S> getCompleterExecutor();

   default Optional<CommandHolder<?, ?>> getParentCommand() {
      return Optional.empty();
   }

   List<C> getChildCommandList();

   C getChildCommand(String var1);

   CommandInfo getCommandInfo();

   String getName();

   String getFancyName();

   List<String> getAliasesList();

   String getPermission();

   String getUsage();

   String getDescription();

   default boolean equals(String var1) {
      if (this.getName().equalsIgnoreCase(var1)) {
         return true;
      } else {
         for (String var3 : this.getAliasesList()) {
            if (var3.equalsIgnoreCase(var1)) {
               return true;
            }
         }

         return false;
      }
   }

   @NotNull
   @Override
   default Iterator<CommandHolder<?, ?>> iterator() {
      return new CommandInfoIterator(this);
   }
}
