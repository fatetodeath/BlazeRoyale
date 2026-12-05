package lol.blazez.royale.libs.command.minecraft.command.command;

import java.lang.reflect.Array;
import java.util.Arrays;
import lol.blazez.royale.libs.command.minecraft.command.CommandFrame;
import lol.blazez.royale.libs.command.minecraft.command.argument.TypeAdapter;
import lol.blazez.royale.libs.command.minecraft.command.exception.CommandException;
import lol.blazez.royale.libs.command.minecraft.command.target.CommandTarget;

public interface Context<S> {
   String getLabel();

   S getSender();

   CommandTarget getTarget();

   String[] getArgs();

   default int argsCount() {
      return this.getArgs().length;
   }

   default String getArg(int var1) {
      try {
         return this.getArgs()[var1];
      } catch (ArrayIndexOutOfBoundsException var3) {
         return null;
      }
   }

   default <T> T getArg(int var1, Class<T> var2) {
      return (T)this.getCommandFrame().getAdapterMap().get(var2).convertNonNull(this.getArg(var1));
   }

   default String[] getArgs(int var1, int var2) {
      try {
         return Arrays.copyOfRange(this.getArgs(), var1, var2);
      } catch (ArrayIndexOutOfBoundsException var4) {
         return null;
      }
   }

   default <T> T[] getArgs(int var1, int var2, Class<T> var3) {
      try {
         TypeAdapter var4 = this.getCommandFrame().getAdapterMap().get(var3);
         Object[] var5 = (Object[])Array.newInstance(var3, var2 - var1);

         for (int var6 = var1; var6 <= var2; var6++) {
            var5[var6 - var1] = var4.convertNonNull(this.getArg(var6));
         }

         return (T[])var5;
      } catch (ArrayIndexOutOfBoundsException var7) {
         return null;
      }
   }

   void sendMessage(String var1);

   void sendMessage(String[] var1);

   default void sendMessage(String var1, Object... var2) {
      this.sendMessage(String.format(var1, var2));
   }

   boolean testPermission(String var1, boolean var2) throws CommandException;

   boolean testTarget(CommandTarget var1, boolean var2) throws CommandException;

   CommandFrame<?, ?, ?> getCommandFrame();

   CommandHolder<?, ?> getCommandHolder();
}
