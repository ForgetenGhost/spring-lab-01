package kz.iitu.springlab.tx;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class TransferService {

    private final AccountRepository repository;
    private final AuditService auditService;

    public TransferService(AccountRepository repository, AuditService auditService) {
        this.repository = repository;
        this.auditService = auditService;
    }

    @Transactional
    public void transfer(Long fromId, Long toId, BigDecimal amount) {
        Account from = repository.findById(fromId)
                .orElseThrow(() -> new IllegalArgumentException("From account not found"));
        Account to = repository.findById(toId)
                .orElseThrow(() -> new IllegalArgumentException("To account not found"));

        from.debit(amount);
        to.credit(amount);

        repository.save(from);
        repository.save(to);
    }

    /** Для демонстрации rollback после debit */
    @Transactional
    public void transferWithError(Long fromId, Long toId, BigDecimal amount) {
        Account from = repository.findById(fromId).orElseThrow();
        Account to = repository.findById(toId).orElseThrow();

        from.debit(amount);
        repository.save(from);

        // Искусственная ошибка → rollback всей транзакции
        throw new RuntimeException("Something went wrong after debit");
    }

    @Transactional
    public void updateBalanceUnsafe(Long id, BigDecimal newBalance) {
        Account account = repository.findById(id).orElseThrow();
        // напрямую меняем через reflection или добавь setter временно
        // Для простоты — используем credit/debit
    }

    // ===== Propagation experiment =====
    @Transactional
    public void outerTransferWithAudit(Long fromId, Long toId, BigDecimal amount) {
        auditService.writeAudit("Starting transfer " + fromId + " -> " + toId);

        transfer(fromId, toId, amount);

        // Заставим внешнюю транзакцию упасть
        throw new RuntimeException("Outer transaction failed");
    }
}