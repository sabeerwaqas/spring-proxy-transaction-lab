package com.txlab.exp09_required;

import java.math.BigDecimal;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * Experiment 09: the full path controller -> proxy -> service. Put a breakpoint in TransferService.transfer
 * and call:  curl -X POST "http://localhost:8090/api/transfers?from=1&to=2&amount=10"
 * The controller is not transactional: the transaction starts at the service proxy.
 */
@RestController
public class TransferController {

    private final TransferService transfers;

    public TransferController(TransferService transfers) {
        this.transfers = transfers;
    }

    @PostMapping("/api/transfers")
    public TransferResult transfer(@RequestParam Long from, @RequestParam Long to, @RequestParam BigDecimal amount) {
        return transfers.transfer(from, to, amount);
    }
}
