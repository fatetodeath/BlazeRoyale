package lol.blazez.royale.libs.command.minecraft.command.executor;

import java.util.List;
import lol.blazez.royale.libs.command.minecraft.command.command.Context;

@FunctionalInterface
public interface CompleterExecutor<S> {
   List<String> execute(Context<S> var1);
}
