package lol.blazezroyale.menu;

public enum RideKind {
   DRAGON(3, 3.0, -2.5, 2.0),
   HAPPY_GHAST(2, 4.05, 0.0, 1.4),
   NONE(4, 0.0, 0.0, 1.15);

   public final int columns;
   public final double seatHeight;
   public final double forwardShift;
   public final double spacing;

   RideKind(int var3, double var4, double var6, double var8) {
      this.columns = var3;
      this.seatHeight = var4;
      this.forwardShift = var6;
      this.spacing = var8;
   }
}
