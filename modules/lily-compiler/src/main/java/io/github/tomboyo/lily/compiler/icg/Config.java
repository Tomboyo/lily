package io.github.tomboyo.lily.compiler.icg;

public class Config {
  /**
   * @return whether the compiler is being run in dev mode (when in-development features should be
   *     enabled.)
   */
  public static boolean isDevMode() {
    return "dev".equalsIgnoreCase(getMode());
  }

  /** Throw an assertion error if the mode is not "dev." */
  public static void assertIsDevMode() {
    if (!isDevMode()) {
      throw new AssertionError("Dev feature invoked in %s mode".formatted(getMode()));
    }
  }

  private static String getMode() {
    return System.getProperty("io.github.tomboyo.lily.mode", "production");
  }
}
