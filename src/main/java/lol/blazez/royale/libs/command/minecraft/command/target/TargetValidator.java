package lol.blazez.royale.libs.command.minecraft.command.target;

public interface TargetValidator {
   boolean validate(CommandTarget var1, Object var2);

   CommandTarget fromSender(Object var1);
}
