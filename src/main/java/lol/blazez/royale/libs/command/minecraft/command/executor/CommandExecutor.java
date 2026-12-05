package lol.blazez.royale.libs.command.minecraft.command.executor;

import lol.blazez.royale.libs.command.minecraft.command.command.Context;

@FunctionalInterface
public interface CommandExecutor<S> {
   boolean execute(Context<S> var1);
}
