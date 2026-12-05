package lol.blazezroyale.mapart;

public final class UserAgentBuilder {
   private UserAgentBuilder() {
   }

   public static String buildUserAgent() {
      return String.format("License (%s %s; %s)", System.getProperty("os.name"), System.getProperty("os.version"), System.getProperty("os.arch"));
   }
}
