package lol.blazez.royale.libs.command.minecraft.command.exception;

import lol.blazez.royale.libs.command.minecraft.command.message.MessageType;

public class CommandException extends RuntimeException {
   private MessageType messageType;

   public CommandException(MessageType var1, String var2) {
      super(var2);
      this.messageType = var1;
   }

   public CommandException(Throwable var1) {
      super(var1);
   }

   public CommandException(String var1) {
      super(var1);
   }

   public CommandException() {
   }

   public MessageType getMessageType() {
      return this.messageType;
   }
}
