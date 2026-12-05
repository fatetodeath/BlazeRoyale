package lol.blazez.royale.libs.command.minecraft.command.message;

import lol.blazez.royale.libs.command.minecraft.command.command.CommandHolder;

public enum MessageType {
   ERROR("{error}", "§cAn error has been thrown: §f{error}§c.") {
      @Override
      public String getDefault(CommandHolder<?, ?> var1) {
         return "";
      }
   },
   NO_PERMISSION("{permission}", "§cRequired permission: §f{permission}§c.") {
      @Override
      public String getDefault(CommandHolder<?, ?> var1) {
         return var1.getPermission();
      }
   },
   INCORRECT_USAGE("{usage}", "§cCorrect usage: §e/{usage}§c.") {
      @Override
      public String getDefault(CommandHolder<?, ?> var1) {
         return var1.getUsage();
      }
   },
   INCORRECT_TARGET("{target}", "§cYou cannot execute this command. Targeted to: §f{target}§c.") {
      @Override
      public String getDefault(CommandHolder<?, ?> var1) {
         return var1.getCommandInfo().getTarget().name();
      }
   };

   private final String placeHolder;
   private final String defMessage;

   public abstract String getDefault(CommandHolder<?, ?> var1);

   public String getPlaceHolder() {
      return this.placeHolder;
   }

   public String getDefMessage() {
      return this.defMessage;
   }

   private MessageType(String var3, String var4) {
      this.placeHolder = var3;
      this.defMessage = var4;
   }
}
