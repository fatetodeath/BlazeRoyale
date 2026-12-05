package lol.blazez.royale.libs.command.bukkit.command.command;

import lol.blazez.royale.libs.command.bukkit.command.target.BukkitTargetValidator;
import lol.blazez.royale.libs.command.minecraft.command.CommandFrame;
import lol.blazez.royale.libs.command.minecraft.command.command.CommandHolder;
import lol.blazez.royale.libs.command.minecraft.command.command.Context;
import lol.blazez.royale.libs.command.minecraft.command.exception.CommandException;
import lol.blazez.royale.libs.command.minecraft.command.target.CommandTarget;
import org.bukkit.command.CommandSender;

public class BukkitContext implements Context<CommandSender> {
   private final String label;
   private final CommandSender sender;
   private final CommandTarget target;
   private final String[] args;
   private final CommandFrame<?, ?, ?> commandFrame;
   private final CommandHolder<?, ?> commandHolder;

   @Override
   public void sendMessage(String var1) {
      this.sender.sendMessage(var1);
   }

   @Override
   public void sendMessage(String[] var1) {
      this.sender.sendMessage(var1);
   }

   @Override
   public boolean testPermission(String var1, boolean var2) throws CommandException {
      return this.sender.hasPermission(var1);
   }

   @Override
   public boolean testTarget(CommandTarget var1, boolean var2) throws CommandException {
      return BukkitTargetValidator.INSTANCE.validate(var1, this.sender);
   }

   @Override
   public String getLabel() {
      return this.label;
   }

   public CommandSender getSender() {
      return this.sender;
   }

   @Override
   public CommandTarget getTarget() {
      return this.target;
   }

   @Override
   public String[] getArgs() {
      return this.args;
   }

   @Override
   public CommandFrame<?, ?, ?> getCommandFrame() {
      return this.commandFrame;
   }

   @Override
   public CommandHolder<?, ?> getCommandHolder() {
      return this.commandHolder;
   }

   public BukkitContext(String var1, CommandSender var2, CommandTarget var3, String[] var4, CommandFrame<?, ?, ?> var5, CommandHolder<?, ?> var6) {
      this.label = var1;
      this.sender = var2;
      this.target = var3;
      this.args = var4;
      this.commandFrame = var5;
      this.commandHolder = var6;
   }
}
