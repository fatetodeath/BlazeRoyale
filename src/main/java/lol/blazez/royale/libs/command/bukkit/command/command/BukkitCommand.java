package lol.blazez.royale.libs.command.bukkit.command.command;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import lol.blazez.royale.libs.command.bukkit.command.BukkitFrame;
import lol.blazez.royale.libs.command.bukkit.command.executor.BukkitCommandExecutor;
import lol.blazez.royale.libs.command.bukkit.command.target.BukkitTargetValidator;
import lol.blazez.royale.libs.command.minecraft.command.command.CommandHolder;
import lol.blazez.royale.libs.command.minecraft.command.command.CommandInfo;
import lol.blazez.royale.libs.command.minecraft.command.executor.CommandExecutor;
import lol.blazez.royale.libs.command.minecraft.command.executor.CompleterExecutor;
import lol.blazez.royale.libs.command.minecraft.command.message.MessageHolder;
import lol.blazez.royale.libs.command.minecraft.command.message.MessageType;
import lombok.NonNull;
import org.apache.commons.lang.StringUtils;
import org.bukkit.command.Command;
import org.bukkit.command.CommandException;
import org.bukkit.command.CommandSender;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BukkitCommand extends Command implements CommandHolder<CommandSender, BukkitChildCommand> {
   private final BukkitFrame frame;
   private final MessageHolder messageHolder;
   private CommandInfo commandInfo;
   private final int position;
   private CommandExecutor<CommandSender> commandExecutor;
   private CompleterExecutor<CommandSender> completerExecutor;
   private final List<BukkitChildCommand> childCommandList;

   public BukkitCommand(@NonNull @NotNull BukkitFrame var1, @NonNull @NotNull String var2, int var3) {
      super(var2);
      if (var1 == null) {
         throw new NullPointerException("frame is marked non-null but is null");
      } else if (var2 == null) {
         throw new NullPointerException("name is marked non-null but is null");
      } else {
         this.frame = var1;
         this.position = var3;
         this.messageHolder = var1.getMessageHolder();
         this.childCommandList = new ArrayList<>();
      }
   }

   public final void initCommand(CommandInfo var1, CommandExecutor<CommandSender> var2) {
      if (this.commandInfo != null) {
         throw new CommandException("Command already initialized");
      } else {
         this.commandInfo = var1;
         this.commandExecutor = var2;
         this.setAliases(Arrays.asList(var1.getAliases()));
         if (StringUtils.isNotEmpty(var1.getPermission())) {
            this.setPermission(var1.getPermission());
         }

         String var3 = var1.getUsage();
         if (StringUtils.isNotEmpty(var3)) {
            this.setUsage(var3);
         } else if (var2 instanceof BukkitCommandExecutor) {
            this.setUsage(((BukkitCommandExecutor)var2).getEvaluator().buildUsage(this.getFancyName()));
         }

         if (StringUtils.isNotEmpty(var1.getDescription())) {
            this.setDescription(var1.getDescription());
         }

         if (var2 instanceof BukkitCommandExecutor) {
            ((BukkitCommandExecutor)var2).setCommand(this);
         }
      }
   }

   public final void initCompleter(CompleterExecutor<CommandSender> var1) {
      if (this.completerExecutor != null) {
         throw new IllegalStateException("Completer already initialized");
      } else {
         this.completerExecutor = var1;
      }
   }

   @Nullable
   public BukkitChildCommand getChildCommand(String var1) {
      for (BukkitChildCommand var3 : this.childCommandList) {
         if (var3.equals(var1)) {
            return var3;
         }
      }

      return null;
   }

   @Override
   public String getFancyName() {
      return this.getName();
   }

   public boolean execute(@NotNull CommandSender var1, @NotNull String var2, @NotNull String[] var3) {
      if (!this.frame.getPlugin().isEnabled()) {
         return false;
      } else if (!this.testPermissionSilent(var1)) {
         var1.sendMessage(this.messageHolder.getReplacing(MessageType.NO_PERMISSION, this.getPermission()));
         return false;
      } else if (this.commandInfo != null && !BukkitTargetValidator.INSTANCE.validate(this.commandInfo.getTarget(), var1)) {
         var1.sendMessage(this.frame.getMessageHolder().getReplacing(MessageType.INCORRECT_TARGET, this.commandInfo.getTarget().name()));
         return false;
      } else {
         if (var3.length > 0) {
            BukkitChildCommand var4 = this.getChildCommand(var3[0]);
            if (var4 != null) {
               String var5 = var2 + " " + var3[0];
               return var4.execute(var1, var5, Arrays.copyOfRange(var3, 1, var3.length));
            }
         }

         if (this.commandExecutor == null) {
            return false;
         } else {
            BukkitContext var6 = new BukkitContext(var2, var1, BukkitTargetValidator.INSTANCE.fromSender(var1), var3, this.frame, this);
            if (this.commandInfo.isAsync() && this.frame.getExecutor() != null) {
               this.frame.getExecutor().execute(() -> this.commandExecutor.execute(var6));
               return false;
            } else {
               return this.commandExecutor.execute(var6);
            }
         }
      }
   }

   @NotNull
   public List<String> tabComplete(@NotNull CommandSender var1, @NotNull String var2, @NotNull String[] var3) throws IllegalArgumentException {
      if (!this.testPermissionSilent(var1)) {
         return Collections.emptyList();
      } else if (this.completerExecutor != null) {
         return this.completerExecutor.execute(new BukkitContext(var2, var1, BukkitTargetValidator.INSTANCE.fromSender(var1), var3, this.frame, this));
      } else {
         if (this.childCommandList.size() != 0 && var3.length != 0) {
            ArrayList var4 = new ArrayList();

            for (BukkitChildCommand var6 : this.childCommandList) {
               if (StringUtils.startsWithIgnoreCase(var6.getName(), var3[var3.length - 1]) && var6.testPermissionSilent(var1)) {
                  var4.add(var6.getName());
               }
            }

            if (var4.size() != 0) {
               var4.sort(String.CASE_INSENSITIVE_ORDER);
               return var4;
            }
         }

         return super.tabComplete(var1, var2, var3);
      }
   }

   public BukkitCommand createRecursive(String var1) {
      int var2 = this.getPosition() + StringUtils.countMatches(var1, ".");
      if (var2 == this.getPosition()) {
         return this;
      } else {
         String var3 = var1.substring(Math.max(var1.indexOf(46) + 1, 0));
         int var4 = var3.indexOf(46);
         byte var10001 = -1;
         String var5 = var3.substring(0, var4);
         BukkitChildCommand var6 = this.getChildCommand(var5);
         if (var6 == null) {
            var6 = new BukkitChildCommand(this.frame, var5, this);
            this.getChildCommandList().add(var6);
         }

         return var6.createRecursive(var3);
      }
   }

   @Override
   public List<String> getAliasesList() {
      return this.getAliases();
   }

   public BukkitFrame getFrame() {
      return this.frame;
   }

   public MessageHolder getMessageHolder() {
      return this.messageHolder;
   }

   @Override
   public CommandInfo getCommandInfo() {
      return this.commandInfo;
   }

   @Override
   public int getPosition() {
      return this.position;
   }

   @Override
   public CommandExecutor<CommandSender> getCommandExecutor() {
      return this.commandExecutor;
   }

   @Override
   public CompleterExecutor<CommandSender> getCompleterExecutor() {
      return this.completerExecutor;
   }

   @Override
   public List<BukkitChildCommand> getChildCommandList() {
      return this.childCommandList;
   }
}
