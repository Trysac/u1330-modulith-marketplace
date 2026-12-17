package io.github.trysac.modulith_marketplace;

import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import org.springframework.beans.BeansException;
import org.springframework.context.ApplicationContext;
import org.springframework.context.ApplicationContextAware;
import org.springframework.stereotype.Component;

/**
 * Test bridge that exposes the beans of the application context a Spring Modulith {@code Scenario}
 * starts.
 *
 * <p>The class lives in the base package, so it is not part of any application module and does not
 * influence the module verification.
 */
@Component
public class TestContext implements ApplicationContextAware {

  private static final AtomicReference<ApplicationContext> CONTEXT = new AtomicReference<>();

  @Override
  public void setApplicationContext(ApplicationContext applicationContext) throws BeansException {
    CONTEXT.set(Objects.requireNonNull(applicationContext, "applicationContext"));
  }

  /**
   * Looks a bean up in the running application context.
   *
   * @param type the bean type, never {@code null}
   * @param <T> the bean type
   * @return the bean, never {@code null}
   */
  public static <T> T bean(Class<T> type) {
    ApplicationContext context = CONTEXT.get();
    if (context == null) {
      throw new IllegalStateException("no application context has been started yet");
    }
    return Objects.requireNonNull(context.getBean(type), "bean");
  }
}
