package uk.ac.ucl.comp0010.repository;

import java.util.List;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import uk.ac.ucl.comp0010.enums.AccountType;
import uk.ac.ucl.comp0010.model.Account;

/**
 * A repository manages Account.
 */
public interface AccountRepository extends CrudRepository<Account, Long> {

  List<Account> findByAccountType(AccountType accountType);

  Account findByUserNameAndPassword(@Param("userName") String userName,
      @Param("password") String password);
}
