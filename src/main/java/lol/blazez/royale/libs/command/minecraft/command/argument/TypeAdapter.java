package lol.blazez.royale.libs.command.minecraft.command.argument;

public interface TypeAdapter<T> {
   T convert(String var1);

   default T convertNonNull(String var1) {
      Object var2 = this.convert(var1);
      if (var2 == null) {
         throw new NullPointerException();
      } else {
         return (T)var2;
      }
   }
}
