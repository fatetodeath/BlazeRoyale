package lol.blazez.royale.libs.command.minecraft.command.argument;

public class Argument<T> {
   private final String name;
   private final Class<T> type;
   private final TypeAdapter<T> adapter;
   private final T defaultValue;
   private final boolean isNullable;
   private final boolean isArray;
   private final boolean ignoreQuote;

   public static <T> Argument.ArgumentBuilder<T> builder() {
      return new Argument.ArgumentBuilder<>();
   }

   public String getName() {
      return this.name;
   }

   public Class<T> getType() {
      return this.type;
   }

   public TypeAdapter<T> getAdapter() {
      return this.adapter;
   }

   public T getDefaultValue() {
      return this.defaultValue;
   }

   public boolean isNullable() {
      return this.isNullable;
   }

   public boolean isArray() {
      return this.isArray;
   }

   public boolean isIgnoreQuote() {
      return this.ignoreQuote;
   }

   public Argument(String var1, Class<T> var2, TypeAdapter<T> var3, T var4, boolean var5, boolean var6, boolean var7) {
      this.name = var1;
      this.type = var2;
      this.adapter = var3;
      this.defaultValue = (T)var4;
      this.isNullable = var5;
      this.isArray = var6;
      this.ignoreQuote = var7;
   }

   public static class ArgumentBuilder<T> {
      private String name;
      private Class<T> type;
      private TypeAdapter<T> adapter;
      private T defaultValue;
      private boolean isNullable;
      private boolean isArray;
      private boolean ignoreQuote;

      ArgumentBuilder() {
      }

      public Argument.ArgumentBuilder<T> name(String var1) {
         this.name = var1;
         return this;
      }

      public Argument.ArgumentBuilder<T> type(Class<T> var1) {
         this.type = var1;
         return this;
      }

      public Argument.ArgumentBuilder<T> adapter(TypeAdapter<T> var1) {
         this.adapter = var1;
         return this;
      }

      public Argument.ArgumentBuilder<T> defaultValue(T var1) {
         this.defaultValue = (T)var1;
         return this;
      }

      public Argument.ArgumentBuilder<T> isNullable(boolean var1) {
         this.isNullable = var1;
         return this;
      }

      public Argument.ArgumentBuilder<T> isArray(boolean var1) {
         this.isArray = var1;
         return this;
      }

      public Argument.ArgumentBuilder<T> ignoreQuote(boolean var1) {
         this.ignoreQuote = var1;
         return this;
      }

      public Argument<T> build() {
         return new Argument<>(this.name, this.type, this.adapter, this.defaultValue, this.isNullable, this.isArray, this.ignoreQuote);
      }

      @Override
      public String toString() {
         return "Argument.ArgumentBuilder(name="
            + this.name
            + ", type="
            + this.type
            + ", adapter="
            + this.adapter
            + ", defaultValue="
            + this.defaultValue
            + ", isNullable="
            + this.isNullable
            + ", isArray="
            + this.isArray
            + ", ignoreQuote="
            + this.ignoreQuote
            + ")";
      }
   }
}
