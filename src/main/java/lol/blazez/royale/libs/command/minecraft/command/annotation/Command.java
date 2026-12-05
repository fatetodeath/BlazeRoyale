package lol.blazez.royale.libs.command.minecraft.command.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import lol.blazez.royale.libs.command.minecraft.command.target.CommandTarget;

@Target({ElementType.METHOD})
@Retention(RetentionPolicy.RUNTIME)
public @interface Command {
   String name();

   String[] aliases() default {};

   String description() default "";

   String usage() default "";

   String permission() default "";

   CommandTarget target() default CommandTarget.ALL;

   boolean async() default false;
}
