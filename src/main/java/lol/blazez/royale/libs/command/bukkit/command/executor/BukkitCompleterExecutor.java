package lol.blazez.royale.libs.command.bukkit.command.executor;

import java.lang.reflect.Method;
import java.util.List;
import lol.blazez.royale.libs.command.minecraft.command.command.Context;
import lol.blazez.royale.libs.command.minecraft.command.exception.CommandException;
import lol.blazez.royale.libs.command.minecraft.command.executor.CompleterExecutor;
import org.bukkit.command.CommandSender;

public class BukkitCompleterExecutor implements CompleterExecutor<CommandSender> {
   private final Method method;
   private final Object holder;

   public BukkitCompleterExecutor(Method var1, Object var2) {
      Class var3 = var1.getReturnType();
      Class[] var4 = var1.getParameterTypes();
      if (!List.class.isAssignableFrom(var3)) {
         throw new CommandException("Illegal return type, '" + var1.getName());
      } else if (var4.length <= 1 && (var4.length != 1 || Context.class.isAssignableFrom(var4[0]))) {
         this.method = var1;
         this.holder = var2;
      } else {
         throw new CommandException("Illegal parameter type, '" + var1.getName());
      }
   }

   @Override
   public List<String> execute(Context<CommandSender> var1) {
      Class[] var2 = this.method.getParameterTypes();

      try {
         if (var2.length == 0) {
            return (List<String>)this.method.invoke(this.holder);
         } else {
            return var2.length == 1 && var2[0] == Context.class ? (List)this.method.invoke(this.holder, var1) : null;
         }
      } catch (Exception var4) {
         return null;
      }
   }
}
