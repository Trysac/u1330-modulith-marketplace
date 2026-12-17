package io.github.trysac.modulith_marketplace.catalog.adapters;

import io.github.trysac.modulith_marketplace.catalog.Catalog;
import io.github.trysac.modulith_marketplace.catalog.application.CatalogService;
import io.github.trysac.modulith_marketplace.catalog.application.port.ProductRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Wires the catalog context: the framework lives in the adapters, never in the application. */
@Configuration(proxyBeanMethods = false)
public class CatalogConfiguration {

  /** Creates the wiring of the catalog context. */
  public CatalogConfiguration() {}

  /**
   * The in-memory product repository.
   *
   * @return the adapter
   */
  @Bean
  ProductRepository productRepository() {
    return new InMemoryProductRepository();
  }

  /**
   * The catalog use cases exposed to the other modules.
   *
   * @param products the product repository
   * @return the module API implementation
   */
  @Bean
  Catalog catalog(ProductRepository products) {
    return new CatalogService(products);
  }
}
