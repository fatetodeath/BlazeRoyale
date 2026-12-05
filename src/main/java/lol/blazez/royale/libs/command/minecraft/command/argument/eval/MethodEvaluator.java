package lol.blazez.royale.libs.command.minecraft.command.argument.eval;

import java.lang.reflect.Array;
import java.lang.reflect.Method;
import java.lang.reflect.Parameter;
import java.util.ArrayList;
import java.util.List;
import lol.blazez.royale.libs.command.minecraft.command.annotation.IgnoreQuote;
import lol.blazez.royale.libs.command.minecraft.command.annotation.Optional;
import lol.blazez.royale.libs.command.minecraft.command.argument.AdapterMap;
import lol.blazez.royale.libs.command.minecraft.command.argument.Argument;
import lol.blazez.royale.libs.command.minecraft.command.argument.TypeAdapter;
import lol.blazez.royale.libs.command.minecraft.command.command.Context;
import lol.blazez.royale.libs.command.minecraft.command.exception.CommandException;
import lol.blazez.royale.libs.command.minecraft.command.exception.NoSuchConverterException;
import lol.blazez.royale.libs.command.minecraft.command.util.ArrayUtil;

public class MethodEvaluator {
   private final AdapterMap adapterMap;

   public List<Argument<?>> evaluateMethod(Method var1) {
      ArrayList var2 = new ArrayList();
      Parameter[] var3 = var1.getParameters();

      for (int var4 = 0; var4 < var3.length; var4++) {
         Parameter var5 = var3[var4];
         Class var6 = var5.getType();
         boolean var7 = var6.isArray();
         Argument.ArgumentBuilder var8 = Argument.builder()
            .name(var5.getName())
            .type(var6)
            .isArray(var7)
            .ignoreQuote(var5.isAnnotationPresent(IgnoreQuote.class));
         if (Context.class.isAssignableFrom(var6)) {
            var2.add(var8.build());
         } else {
            if (var4 != var3.length - 1) {
               throw new CommandException("Arrays must be the last parameter in a command, " + var1.getName());
            }

            Class var10;
            var8.type(var10 = var6.getComponentType());
            var8.adapter(this.adapterMap.get(var10));
            Optional var9 = var5.getDeclaredAnnotation(Optional.class);
            if (var9 == null) {
               var2.add(var8.build());
            } else {
               var2.add(this.createOptional(var1, var10, var7, var9.def(), var8));
            }
         }
      }

      return var2;
   }

   private Argument createOptional(Method var1, Class var2, boolean var3, String[] var4, Argument.ArgumentBuilder var5) {
      if (var2.isPrimitive() && var4.length == 0) {
         throw new IllegalArgumentException("Use wrappers instead of primitive types for nullability, " + var1.getName());
      } else {
         TypeAdapter var6 = this.adapterMap.get(var2);
         if (var6 == null) {
            throw new NoSuchConverterException(var2);
         } else {
            var5.isNullable(true);
            if (var4.length != 0) {
               var5.defaultValue(this.createArray(var2, var6, var4));
            } else if (var4.length != 0) {
               var5.defaultValue(var6.convertNonNull(var4[0]));
            }

            return var5.build();
         }
      }
   }

   private Object[] createArray(Class var1, TypeAdapter<?> var2, String[] var3) {
      Object[] var4 = (Object[])Array.newInstance(var1, 0);

      for (String var8 : var3) {
         var4 = ArrayUtil.add(var4, var2.convertNonNull(var8));
      }

      return var4;
   }

   public MethodEvaluator(AdapterMap var1) {
      this.adapterMap = var1;
   }
}
