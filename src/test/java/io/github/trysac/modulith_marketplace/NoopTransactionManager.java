package io.github.trysac.modulith_marketplace;

import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.TransactionException;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.transaction.support.SimpleTransactionStatus;

/**
 * A no-op {@link PlatformTransactionManager} for the {@code Scenario} tests.
 *
 * <p>The marketplace keeps its state in memory, so the transaction template Spring Modulith's
 * {@code Scenario} needs has nothing to synchronize with a database.
 */
public final class NoopTransactionManager extends AbstractPlatformTransactionManager {

  private static final long serialVersionUID = 1L;

  /** Creates the manager. */
  public NoopTransactionManager() {
    super();
  }

  @Override
  protected Object doGetTransaction() {
    return new SimpleTransactionStatus();
  }

  @Override
  protected void doBegin(Object transaction, TransactionDefinition definition) {
    // nothing to begin: the stores of the modules are in memory
  }

  @Override
  protected void doCommit(DefaultTransactionStatus status) {
    // nothing to commit: the stores of the modules are in memory
  }

  @Override
  protected void doRollback(DefaultTransactionStatus status) throws TransactionException {
    // nothing to roll back: the stores of the modules are in memory
  }

  @Override
  protected boolean isExistingTransaction(Object transaction) {
    return false;
  }
}
