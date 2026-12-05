package lol.blazez.royale.libs.command.minecraft.command.exception;

public class NoSuchConverterException extends CommandException {
   public NoSuchConverterException(Class<?> var1) {
      super("No converter found for type " + var1.getTypeName());
   }
}
