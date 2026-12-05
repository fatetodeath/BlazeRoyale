package lol.blazez.royale.libs.command.bukkit.command.command;

import java.util.Optional;
import lol.blazez.royale.libs.command.bukkit.command.BukkitFrame;
import lol.blazez.royale.libs.command.minecraft.command.command.CommandHolder;

public class BukkitChildCommand extends BukkitCommand {
   private final BukkitCommand parentCommand;

   public BukkitChildCommand(BukkitFrame var1, String var2, BukkitCommand var3) {
      super(var1, var2, var3.getPosition() + 1);
      this.parentCommand = var3;
   }

   @Override
   public String getFancyName() {
      return this.parentCommand.getFancyName() + " " + this.getName();
   }

   @Override
   public Optional<CommandHolder<?, ?>> getParentCommand() {
      return Optional.of(this.parentCommand);
   }
}
