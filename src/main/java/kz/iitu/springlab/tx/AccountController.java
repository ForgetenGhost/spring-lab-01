package kz.iitu.springlab.tx;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/accounts")
public class AccountController {

    private final AccountRepository repository;
    private final TransferService transferService;

    public AccountController(AccountRepository repository, TransferService transferService) {
        this.repository = repository;
        this.transferService = transferService;
    }

    @GetMapping
    public List<Account> all() {
        return repository.findAll();
    }

    @PostMapping("/transfer")
    public ResponseEntity<?> transfer(@RequestBody Map<String, Object> body) {
        Long from = Long.valueOf(body.get("fromId").toString());
        Long to = Long.valueOf(body.get("toId").toString());
        BigDecimal amount = new BigDecimal(body.get("amount").toString());
        try {
            transferService.transfer(from, to, amount);
            return ResponseEntity.ok(Map.of("status", "OK"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/transfer-error")
    public ResponseEntity<?> transferError(@RequestBody Map<String, Object> body) {
        Long from = Long.valueOf(body.get("fromId").toString());
        Long to = Long.valueOf(body.get("toId").toString());
        BigDecimal amount = new BigDecimal(body.get("amount").toString());
        try {
            transferService.transferWithError(from, to, amount);
            return ResponseEntity.ok(Map.of("status", "OK"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}