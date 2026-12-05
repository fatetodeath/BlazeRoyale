package lol.blazezroyale.match;

import java.util.Map.Entry;
import java.util.Optional;
import lol.blazezroyale.van.LicenseVerifier;

public final class ErrorFinder {
   private ErrorFinder() {
   }

   public static Optional<Entry<String, String>> findErrorInResponse(String response) {
      return LicenseVerifier.ERROR_MESSAGES
         .entrySet()
         .stream()
         .filter(entry -> response.contains(entry.getKey()))
         .findFirst();
   }
}
