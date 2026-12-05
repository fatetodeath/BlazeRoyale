package lol.blazez.royale.libs.command.bukkit.command.target;

import lol.blazez.royale.libs.command.minecraft.command.target.CommandTarget;
import lol.blazez.royale.libs.command.minecraft.command.target.TargetValidator;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;

public final class BukkitTargetValidator implements TargetValidator {
   public static final BukkitTargetValidator INSTANCE = new BukkitTargetValidator();

   @Override
   public boolean validate(CommandTarget var1, Object var2) {
      if (var1 == CommandTarget.ALL) {
         return true;
      } else {
         return var1 == CommandTarget.PLAYER && var2 instanceof Player ? true : var1 == CommandTarget.CONSOLE && var2 instanceof ConsoleCommandSender;
      }
   }

   @Override
   public CommandTarget fromSender(Object var1) {
      if (var1 instanceof Player) {
         return CommandTarget.PLAYER;
      } else {
         return var1 instanceof ConsoleCommandSender ? CommandTarget.CONSOLE : CommandTarget.ALL;
      }
   }
}
