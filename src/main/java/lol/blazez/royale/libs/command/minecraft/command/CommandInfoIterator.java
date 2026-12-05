package lol.blazez.royale.libs.command.minecraft.command;

import java.util.Iterator;
import lol.blazez.royale.libs.command.minecraft.command.command.CommandHolder;

public class CommandInfoIterator implements Iterator<CommandHolder<?, ?>> {
   private final CommandHolder<?, ?> root;
   private int index = -1;
   private CommandInfoIterator current;

   @Override
   public boolean hasNext() {
      return this.current != null && this.current.hasNext() || this.index < this.root.getChildCommandList().size();
   }

   public CommandHolder<?, ?> next() {
      if (this.index == -1) {
         this.index++;
         return this.root;
      } else {
         if (this.current == null || !this.current.hasNext()) {
            this.current = new CommandInfoIterator((CommandHolder<?, ?>)this.root.getChildCommandList().get(this.index));
            this.index++;
         }

         return this.current.next();
      }
   }

   public CommandInfoIterator(CommandHolder<?, ?> var1) {
      this.root = var1;
   }
}
