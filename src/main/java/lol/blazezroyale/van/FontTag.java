package lol.blazezroyale.van;

import lol.blazezroyale.command.Branding;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.text.format.TextDecoration;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

public final class FontTag {
   private FontTag() {
   }

   public static TagResolver font(String name, Key key) {
      return TagResolver.resolver(name, (queue, context) -> Tag.styling(style -> {
         if (Branding.pack) {
            style.font(key);
         } else {
            style.decoration(TextDecoration.BOLD, true);
         }
      }));
   }
}
