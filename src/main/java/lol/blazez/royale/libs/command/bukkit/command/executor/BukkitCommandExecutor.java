package lol.blazez.royale.libs.command.bukkit.command.executor;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import lol.blazez.royale.libs.command.bukkit.command.BukkitFrame;
import lol.blazez.royale.libs.command.bukkit.command.command.BukkitCommand;
import lol.blazez.royale.libs.command.minecraft.command.argument.eval.ArgumentEvaluator;
import lol.blazez.royale.libs.command.minecraft.command.command.Context;
import lol.blazez.royale.libs.command.minecraft.command.exception.CommandException;
import lol.blazez.royale.libs.command.minecraft.command.executor.CommandExecutor;
import lol.blazez.royale.libs.command.minecraft.command.message.MessageHolder;
import lol.blazez.royale.libs.command.minecraft.command.message.MessageType;
import org.bukkit.command.CommandSender;

public class BukkitCommandExecutor implements CommandExecutor<CommandSender> {
   private final Method method;
   private final Object holder;
   private final ArgumentEvaluator<CommandSender> evaluator;
   private final MessageHolder messageHolder;
   private BukkitCommand command;

   public BukkitCommandExecutor(BukkitFrame var1, Method var2, Object var3) {
      Class var4 = var2.getReturnType();
      if (!var4.equals(void.class) && !var4.equals(boolean.class)) {
         throw new CommandException("Illegal return type, '" + var2.getName());
      } else {
         this.method = var2;
         this.holder = var3;
         this.evaluator = new ArgumentEvaluator<>(var1.getMethodEvaluator().evaluateMethod(var2));
         this.messageHolder = var1.getMessageHolder();
      }
   }

   @Override
   public boolean execute(Context<CommandSender> var1) {
      Object var2 = this.invokeCommand(var1);
      return var2 != null && var2.getClass().equals(boolean.class) ? (Boolean)var2 : false;
   }

   public Object invokeCommand(Context<CommandSender> var1) {
      try {
         if (this.evaluator.getArgumentList().size() == 0) {
            return this.method.invoke(this.holder);
         }

         Object[] var2;
         try {
            var2 = this.evaluator.parseArguments(var1);
         } catch (Exception var7) {
            throw new InvocationTargetException(new CommandException(MessageType.INCORRECT_USAGE, null));
         }

         return this.method.invoke(this.holder, var2);
      } catch (InvocationTargetException var8) {
         Throwable var3 = var8.getTargetException();
         if (!(var3 instanceof CommandException)) {
            var8.printStackTrace();
            var1.sendMessage("§cAn internal error occurred, please contact the staff team.");
            return false;
         }

         CommandException var4 = (CommandException)var3;
         MessageType var5 = var4.getMessageType();
         String var6 = var3.getMessage();
         if (var5 != null) {
            if (var6 == null) {
               var6 = var5.getDefault(this.command);
            }

            var1.sendMessage(this.messageHolder.getReplacing(var5, var6));
            return true;
         }

         var8.printStackTrace();
         if (var8.getMessage() != null) {
            var1.sendMessage(this.messageHolder.getReplacing(MessageType.ERROR, var8.getMessage()));
         }
      } catch (Exception var9) {
         var9.printStackTrace();
         var1.sendMessage("§cAn internal error occurred, please contact the staff team.");
      }

      return false;
   }

   public ArgumentEvaluator<CommandSender> getEvaluator() {
      return this.evaluator;
   }

   public void setCommand(BukkitCommand var1) {
      this.command = var1;
   }
}
