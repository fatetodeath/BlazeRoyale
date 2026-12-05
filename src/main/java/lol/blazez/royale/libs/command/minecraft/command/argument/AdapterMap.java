package lol.blazez.royale.libs.command.minecraft.command.argument;

import java.util.HashMap;

public class AdapterMap extends HashMap<Class<?>, TypeAdapter<?>> {
   public AdapterMap(boolean var1) {
      this.put(String.class, String::valueOf);
      this.put(Character.class, var0 -> var0.charAt(0));
      this.put(Integer.class, Integer::valueOf);
      this.put(Double.class, Double::valueOf);
      this.put(Float.class, Float::valueOf);
      this.put(Long.class, Long::valueOf);
      this.put(Boolean.class, Boolean::valueOf);
      this.put(Byte.class, Byte::valueOf);
      this.put(char.class, var0 -> var0.charAt(0));
      this.put(int.class, Integer::parseInt);
      this.put(double.class, Double::parseDouble);
      this.put(float.class, Float::parseFloat);
      this.put(long.class, Long::parseLong);
      this.put(boolean.class, Boolean::parseBoolean);
      this.put(byte.class, Byte::parseByte);
   }

   public <T> TypeAdapter<T> put(Class<T> var1, TypeAdapter<T> var2) {
      return (lol.blazez.royale.libs.command.minecraft.command.argument.TypeAdapter<T>) (super.put(var1, var2));
   }
}
