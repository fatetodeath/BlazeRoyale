package lol.blazezroyale.cosmetic;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import lol.blazezroyale.van.VanKind;
import org.bukkit.Color;
import org.bukkit.Location;
import org.bukkit.entity.TextDisplay;
import org.bukkit.entity.Display.Billboard;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class Hologram {
   private final String id;
   private final VanKind hologramType;
   private Location location;
   private Billboard billboard;
   private Color background;
   private float scale;
   private int size;
   private int cycleSeconds;
   private final List<String> lines = new ArrayList<>();
   private final List<String> stats = new ArrayList<>();
   private TextDisplay textDisplay;
   private String renderedText;
   private int page;
   private int pageTicks;

   public Hologram(@NotNull String var1, @NotNull VanKind var2, @NotNull Location var3) {
      this.id = var1;
      this.hologramType = var2;
      this.location = var3;
      this.billboard = Billboard.CENTER;
      this.background = Color.fromARGB(0, 0, 0, 0);
      this.scale = 1.0F;
      this.size = 10;
      this.cycleSeconds = 8;
   }

   @NotNull
   public String getId() {
      return this.id;
   }

   @NotNull
   public VanKind getHologramType() {
      return this.hologramType;
   }

   @NotNull
   public Location getLocation() {
      return this.location.clone();
   }

   public void setLocation(@NotNull Location var1) {
      this.location = var1.clone();
   }

   @NotNull
   public Billboard getBillboard() {
      return this.billboard;
   }

   public void setBillboard(@NotNull Billboard var1) {
      this.billboard = var1;
   }

   @NotNull
   public Color getBackground() {
      return this.background;
   }

   public void setBackground(@NotNull Color var1) {
      this.background = var1;
   }

   public float getScale() {
      return this.scale;
   }

   public void setScale(float var1) {
      this.scale = Math.max(0.1F, Math.min(10.0F, var1));
   }

   public int getSize() {
      return this.size;
   }

   public void setSize(int var1) {
      this.size = Math.max(1, Math.min(10, var1));
   }

   public int getCycleSeconds() {
      return this.cycleSeconds;
   }

   public void setCycleSeconds(int var1) {
      this.cycleSeconds = Math.max(2, var1);
   }

   @NotNull
   public List<String> getLines() {
      return Collections.unmodifiableList(this.lines);
   }

   public void setLines(@NotNull List<String> var1) {
      this.lines.clear();
      this.lines.addAll(var1);
   }

   @NotNull
   public List<String> getStats() {
      return Collections.unmodifiableList(this.stats);
   }

   public void setStats(@NotNull List<String> var1) {
      this.stats.clear();
      this.stats.addAll(var1);
   }

   @Nullable
   public TextDisplay getTextDisplay() {
      return this.textDisplay;
   }

   public void setTextDisplay(@Nullable TextDisplay var1) {
      this.textDisplay = var1;
   }

   @Nullable
   public String getRenderedText() {
      return this.renderedText;
   }

   public void setRenderedText(@Nullable String var1) {
      this.renderedText = var1;
   }

   public int getPage() {
      return this.page;
   }

   public void setPage(int var1) {
      this.page = var1;
   }

   public int getPageTicks() {
      return this.pageTicks;
   }

   public void setPageTicks(int var1) {
      this.pageTicks = var1;
   }
}
