package lol.blazezroyale.npc;

public record Rank(String name, String color, int rating, int entryCost, String tier) {
   public String colored() {
      return "&" + this.color + this.name;
   }
}
