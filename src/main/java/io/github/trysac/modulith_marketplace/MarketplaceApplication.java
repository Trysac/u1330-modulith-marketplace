package io.github.trysac.modulith_marketplace;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Entry point and bootstrap of the marketplace.
 *
 * <p>The class lives in the base package and the base package contains no other bounded context, so
 * Spring Modulith detects exactly the three application modules {@code catalog}, {@code orders} and
 * {@code payments}. Each module wires its own adapters, so no module depends on the base package.
 */
@SpringBootApplication
public class MarketplaceApplication {

  /** Creates the bootstrap of the marketplace. */
  public MarketplaceApplication() {}

  /**
   * Starts the application.
   *
   * @param args the command line arguments
   */
  public static void main(String[] args) {
    SpringApplication.run(MarketplaceApplication.class, args);
  }
}
