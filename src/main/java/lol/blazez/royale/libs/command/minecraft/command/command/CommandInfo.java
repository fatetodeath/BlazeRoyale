package lol.blazez.royale.libs.command.minecraft.command.command;

import java.util.Arrays;
import lol.blazez.royale.libs.command.minecraft.command.annotation.Command;
import lol.blazez.royale.libs.command.minecraft.command.target.CommandTarget;
import lombok.NonNull;

public class CommandInfo {
   @NonNull
   private final String name;
   @NonNull
   private final String[] aliases;
   private String description;
   private String usage;
   private String permission;
   @NonNull
   private CommandTarget target;
   private final boolean async;

   public CommandInfo(Command var1) {
      this(var1.name(), var1.aliases(), var1.description(), var1.usage(), var1.permission(), var1.target(), var1.async());
   }

   private static String[] $default$aliases() {
      return new String[0];
   }

   private static String $default$description() {
      return "";
   }

   private static String $default$usage() {
      return "";
   }

   private static String $default$permission() {
      return "";
   }

   private static CommandTarget $default$target() {
      return CommandTarget.ALL;
   }

   private static boolean $default$async() {
      return false;
   }

   public static CommandInfo.CommandInfoBuilder builder() {
      return new CommandInfo.CommandInfoBuilder();
   }

   @NonNull
   public String getName() {
      return this.name;
   }

   @NonNull
   public String[] getAliases() {
      return this.aliases;
   }

   public String getDescription() {
      return this.description;
   }

   public String getUsage() {
      return this.usage;
   }

   public String getPermission() {
      return this.permission;
   }

   @NonNull
   public CommandTarget getTarget() {
      return this.target;
   }

   public boolean isAsync() {
      return this.async;
   }

   public CommandInfo(@NonNull String var1, @NonNull String[] var2, String var3, String var4, String var5, @NonNull CommandTarget var6, boolean var7) {
      if (var1 == null) {
         throw new NullPointerException("name is marked non-null but is null");
      } else if (var2 == null) {
         throw new NullPointerException("aliases is marked non-null but is null");
      } else if (var6 == null) {
         throw new NullPointerException("target is marked non-null but is null");
      } else {
         this.name = var1;
         this.aliases = var2;
         this.description = var3;
         this.usage = var4;
         this.permission = var5;
         this.target = var6;
         this.async = var7;
      }
   }

   public void setDescription(String var1) {
      this.description = var1;
   }

   public void setUsage(String var1) {
      this.usage = var1;
   }

   public void setPermission(String var1) {
      this.permission = var1;
   }

   public void setTarget(@NonNull CommandTarget var1) {
      if (var1 == null) {
         throw new NullPointerException("target is marked non-null but is null");
      } else {
         this.target = var1;
      }
   }

   public static class CommandInfoBuilder {
      private String name;
      private boolean aliases$set;
      private String[] aliases$value;
      private boolean description$set;
      private String description$value;
      private boolean usage$set;
      private String usage$value;
      private boolean permission$set;
      private String permission$value;
      private boolean target$set;
      private CommandTarget target$value;
      private boolean async$set;
      private boolean async$value;

      CommandInfoBuilder() {
      }

      public CommandInfo.CommandInfoBuilder name(@NonNull String var1) {
         if (var1 == null) {
            throw new NullPointerException("name is marked non-null but is null");
         } else {
            this.name = var1;
            return this;
         }
      }

      public CommandInfo.CommandInfoBuilder aliases(@NonNull String[] var1) {
         if (var1 == null) {
            throw new NullPointerException("aliases is marked non-null but is null");
         } else {
            this.aliases$value = var1;
            this.aliases$set = true;
            return this;
         }
      }

      public CommandInfo.CommandInfoBuilder description(String var1) {
         this.description$value = var1;
         this.description$set = true;
         return this;
      }

      public CommandInfo.CommandInfoBuilder usage(String var1) {
         this.usage$value = var1;
         this.usage$set = true;
         return this;
      }

      public CommandInfo.CommandInfoBuilder permission(String var1) {
         this.permission$value = var1;
         this.permission$set = true;
         return this;
      }

      public CommandInfo.CommandInfoBuilder target(@NonNull CommandTarget var1) {
         if (var1 == null) {
            throw new NullPointerException("target is marked non-null but is null");
         } else {
            this.target$value = var1;
            this.target$set = true;
            return this;
         }
      }

      public CommandInfo.CommandInfoBuilder async(boolean var1) {
         this.async$value = var1;
         this.async$set = true;
         return this;
      }

      public CommandInfo build() {
         String[] var1 = this.aliases$value;
         if (!this.aliases$set) {
            var1 = CommandInfo.$default$aliases();
         }

         String var2 = this.description$value;
         if (!this.description$set) {
            var2 = CommandInfo.$default$description();
         }

         String var3 = this.usage$value;
         if (!this.usage$set) {
            var3 = CommandInfo.$default$usage();
         }

         String var4 = this.permission$value;
         if (!this.permission$set) {
            var4 = CommandInfo.$default$permission();
         }

         CommandTarget var5 = this.target$value;
         if (!this.target$set) {
            var5 = CommandInfo.$default$target();
         }

         boolean var6 = this.async$value;
         if (!this.async$set) {
            var6 = CommandInfo.$default$async();
         }

         return new CommandInfo(this.name, var1, var2, var3, var4, var5, var6);
      }

      @Override
      public String toString() {
         return "CommandInfo.CommandInfoBuilder(name="
            + this.name
            + ", aliases$value="
            + Arrays.deepToString(this.aliases$value)
            + ", description$value="
            + this.description$value
            + ", usage$value="
            + this.usage$value
            + ", permission$value="
            + this.permission$value
            + ", target$value="
            + this.target$value
            + ", async$value="
            + this.async$value
            + ")";
      }
   }
}
