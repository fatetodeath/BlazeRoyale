package lol.blazez.royale.libs.command.minecraft.command.message;

import java.util.EnumMap;
import java.util.Locale;
import java.util.PropertyResourceBundle;
import java.util.ResourceBundle;

public final class MessageHolder {
   private final EnumMap<MessageType, String> messageMap = new EnumMap<>(MessageType.class);

   public MessageHolder() {
      for (MessageType var4 : MessageType.values()) {
         this.messageMap.put(var4, var4.getDefMessage());
      }
   }

   public String getMessage(MessageType var1) {
      return this.messageMap.get(var1);
   }

   public String getReplacing(MessageType var1, String var2) {
      return this.getMessage(var1).replace(var1.getPlaceHolder(), var2);
   }

   public void setMessage(MessageType var1, String var2) {
      this.messageMap.put(var1, var2);
   }

   public void loadFromResources(String var1, Locale var2) {
      ResourceBundle var3 = PropertyResourceBundle.getBundle(var1, var2);
      this.loadFromResources(var3);
   }

   public void loadFromResources(String var1) {
      ResourceBundle var2 = PropertyResourceBundle.getBundle(var1);
      this.loadFromResources(var2);
   }

   public void loadFromResources(ResourceBundle var1) {
      for (String var3 : var1.keySet()) {
         try {
            MessageType var4 = MessageType.valueOf(var3);
            this.setMessage(var4, var1.getString(var3).replace("&", "§"));
         } catch (IllegalArgumentException var5) {
         }
      }
   }

   public EnumMap<MessageType, String> getMessageMap() {
      return this.messageMap;
   }
}
