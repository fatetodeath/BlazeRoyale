package lol.blazezroyale.world;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import lol.blazezroyale.menu.MenuTab;
import org.bukkit.Location;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.TextDisplay;
import org.bukkit.inventory.EquipmentSlot;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public final class NpcDefinition {
   private final String id;
   private final MenuTab npcType;
   private Location location;
   private String skin;
   private String command;
   private String stat;
   private int position;
   private double scale;
   private boolean lookAtPlayers;
   private final List<String> lines = new ArrayList<>();
   private final Map<EquipmentSlot, String> equipment = new EnumMap<>(EquipmentSlot.class);
   private LivingEntity mannequin;
   private TextDisplay nameplate;
   private String renderedText;
   private String appliedProfile;
   private boolean looking;

   public NpcDefinition(@NotNull String var1, @NotNull MenuTab var2, @NotNull Location var3) {
      this.id = var1;
      this.npcType = var2;
      this.location = var3;
      this.skin = "";
      this.command = "";
      this.stat = "wins";
      this.position = 1;
      this.scale = 1.0;
      this.lookAtPlayers = true;
   }

   @NotNull
   public String getId() {
      return this.id;
   }

   @NotNull
   public MenuTab getNpcType() {
      return this.npcType;
   }

   @NotNull
   public Location getLocation() {
      return this.location.clone();
   }

   public void setLocation(@NotNull Location var1) {
      this.location = var1.clone();
   }

   @NotNull
   public String getSkin() {
      return this.skin;
   }

   public void setSkin(@Nullable String var1) {
      this.skin = var1 == null ? "" : var1;
   }

   @NotNull
   public String getCommand() {
      return this.command;
   }

   public void setCommand(@Nullable String var1) {
      this.command = var1 == null ? "" : var1;
   }

   @NotNull
   public String getStat() {
      return this.stat;
   }

   public void setStat(@Nullable String var1) {
      this.stat = var1 != null && !var1.isBlank() ? var1 : "wins";
   }

   public int getPosition() {
      return this.position;
   }

   public void setPosition(int var1) {
      this.position = Math.max(1, var1);
   }

   public double getScale() {
      return this.scale;
   }

   public void setScale(double var1) {
      this.scale = Math.max(0.25, Math.min(4.0, var1));
   }

   public boolean isLookAtPlayers() {
      return this.lookAtPlayers;
   }

   public void setLookAtPlayers(boolean var1) {
      this.lookAtPlayers = var1;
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
   public Map<EquipmentSlot, String> getEquipment() {
      return Collections.unmodifiableMap(this.equipment);
   }

   public void setEquipment(@NotNull EquipmentSlot var1, @Nullable String var2) {
      if (var2 != null && !var2.isBlank()) {
         this.equipment.put(var1, var2);
      } else {
         this.equipment.remove(var1);
      }
   }

   @Nullable
   public LivingEntity getMannequin() {
      return this.mannequin;
   }

   public void setMannequin(@Nullable LivingEntity var1) {
      this.mannequin = var1;
   }

   @Nullable
   public TextDisplay getNameplate() {
      return this.nameplate;
   }

   public void setNameplate(@Nullable TextDisplay var1) {
      this.nameplate = var1;
   }

   @Nullable
   public String getRenderedText() {
      return this.renderedText;
   }

   public void setRenderedText(@Nullable String var1) {
      this.renderedText = var1;
   }

   @Nullable
   public String getAppliedProfile() {
      return this.appliedProfile;
   }

   public void setAppliedProfile(@Nullable String var1) {
      this.appliedProfile = var1;
   }

   public boolean isLooking() {
      return this.looking;
   }

   public void setLooking(boolean var1) {
      this.looking = var1;
   }
}
