package lol.blazez.royale.libs.command.minecraft.command.argument.eval;

import java.lang.reflect.Array;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import lol.blazez.royale.libs.command.minecraft.command.argument.Argument;
import lol.blazez.royale.libs.command.minecraft.command.command.Context;
import lol.blazez.royale.libs.command.minecraft.command.exception.CommandException;
import lol.blazez.royale.libs.command.minecraft.command.message.MessageType;
import lol.blazez.royale.libs.command.minecraft.command.util.ArrayUtil;
import lol.blazez.royale.libs.command.minecraft.command.util.StringUtil;

public class ArgumentEvaluator<S> {
   private final List<Argument<?>> argumentList;

   public Object[] parseArguments(Context<S> var1) {
      Object[] var2 = new Object[0];
      AtomicInteger var3 = new AtomicInteger(0);

      for (Argument var5 : this.argumentList) {
         if (Context.class.isAssignableFrom(var5.getType())) {
            var2 = ArrayUtil.add(var2, var1);
         } else {
            String var6 = this.readFullString(var5, var3, var1);
            if (var6 == null) {
               if (!var5.isNullable()) {
                  throw new CommandException(MessageType.INCORRECT_USAGE, null);
               }

               var2 = ArrayUtil.add(var2, var5.getDefaultValue());
               var3.incrementAndGet();
            } else {
               Object var7;
               if (var5.isArray()) {
                  var7 = Array.newInstance(var5.getType(), 0);

                  do {
                     var7 = ArrayUtil.add((Object[])var7, var5.getAdapter().convertNonNull(var6));
                  } while ((var6 = this.readFullString(var5, var3, var1)) != null);
               } else {
                  var7 = var5.getAdapter().convertNonNull(var6);
               }

               var2 = ArrayUtil.add(var2, var7);
            }
         }
      }

      return var2;
   }

   private String readFullString(Argument<?> var1, AtomicInteger var2, Context<S> var3) {
      String var4 = var3.getArg(var2.get());
      if (var4 == null) {
         return null;
      } else {
         var2.incrementAndGet();
         if (!var1.isIgnoreQuote() && var4.charAt(0) == '"') {
            StringBuilder var5 = new StringBuilder(var4.substring(1));

            while ((var4 = var3.getArg(var2.get())) != null) {
               var5.append(" ");
               var2.incrementAndGet();
               int var6 = var4.length();
               if (var4.charAt(var6 - 1) == '"') {
                  boolean var10001 = true;
                  if (var4.charAt(var6 - 2) != '\\') {
                     var5.append(var4, 0, var6 - 1);
                     break;
                  }
               }

               var5.append(var4);
            }

            return var5.toString().replace("\\\"", "\"");
         } else {
            return var4;
         }
      }
   }

   public String buildUsage(String var1) {
      StringBuilder var2 = new StringBuilder(var1);

      for (Argument var4 : this.argumentList) {
         if (!Context.class.isAssignableFrom(var4.getType())) {
            var2.append(var4.isNullable() ? " [" : " <");
            var2.append(StringUtil.uncapitalize(var4.getType().getSimpleName()));
            if (var4.isArray()) {
               var2.append("...");
            }

            var2.append(var4.isNullable() ? "]" : ">");
         }
      }

      return var2.toString();
   }

   public List<Argument<?>> getArgumentList() {
      return this.argumentList;
   }

   public ArgumentEvaluator(List<Argument<?>> var1) {
      this.argumentList = var1;
   }
}
