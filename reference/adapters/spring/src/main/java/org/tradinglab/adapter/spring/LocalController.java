package org.tradinglab.adapter.spring;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.ai.ollama.OllamaChatModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.tradinglab.application.OrderEndpoint;
import org.tradinglab.common.Market.Order;
import org.tradinglab.common.Market.Side;
import org.tradinglab.concurrency.SingleWriter;
import org.tradinglab.exchange.PriceLevels;
import org.tradinglab.exchange.Matching;
import org.tradinglab.operations.Triage;
import org.tradinglab.bank.Pricing;
import org.tradinglab.bank.RfqBook;
import org.tradinglab.bank.VenueFeed;

import java.util.Map;
import java.util.concurrent.*;

@RestController
public class LocalController {
    private final SingleWriter.Engine writer;
    private final SingleWriter.Engine bankWriter;
    private final RfqBook.Desk desk = new RfqBook.Desk();
    private final PriceLevels.Book orderBook = new PriceLevels.Book();
    private final OrderEndpoint.Boundary receipts = new OrderEndpoint.Boundary();
    private static final Map<String,String> SYNTHETIC_SLOW = Map.of("checksum","true","depth","81","lag","70");
    private final ObjectProvider<OllamaChatModel> model;
    private final boolean localModelEnabled;

    public LocalController(@Qualifier("venueWriter") SingleWriter.Engine writer,
                           @Qualifier("bankWriter") SingleWriter.Engine bankWriter,ObjectProvider<OllamaChatModel> model,
                           @Value("${tradinglab.local-model:false}") boolean localModelEnabled) {
        this.writer = writer;
        this.bankWriter = bankWriter;
        this.model = model;
        this.localModelEnabled = localModelEnabled;
    }

    @GetMapping("/health")
    public Map<String,String> health() {
        return Map.of("status","ready","mode","synthetic");
    }

    @GetMapping("/triage")
    public Triage.Report inspect() {
        return Triage.assess(SYNTHETIC_SLOW);
    }

    @GetMapping("/triage/local-model")
    public ResponseEntity<?> localModel() {
        if (!localModelEnabled) return ResponseEntity.notFound().build();
        var local = model.getIfAvailable();
        if (local == null) return ResponseEntity.status(503).body(Map.of("error","local model is unavailable"));
        try {
            String report = local.call("Summarize a synthetic queue-delay hypothesis. Use only these facts: "
                    + SYNTHETIC_SLOW + ". State uncertainty. Do not suggest or perform any mutating action.");
            return ResponseEntity.ok(Map.of("modelText",report,"evidence",SYNTHETIC_SLOW));
        } catch (RuntimeException unavailable) {
            return ResponseEntity.status(503).body(Map.of("error","local model request failed"));
        }
    }

    @PostMapping("/orders")
    public ResponseEntity<?> post(@RequestHeader(name = "Idempotency-Key",required = false) String key,@RequestBody Order order) {
        try {
            var result = OrderEndpoint.submit(receipts,key,order,
                    incoming -> execute(incoming));
            return ResponseEntity.status(result.status()).body(result);
        } catch (RejectedExecutionException unavailable) {
            return ResponseEntity.status(503).body(Map.of("error","owner unavailable"));
        } catch (IllegalArgumentException invalid) {
            return ResponseEntity.badRequest().body(Map.of("error","invalid order"));
        }
    }

    public record Rfq(String client,Side side,long units) {}

    @PostMapping("/quotes")
    public ResponseEntity<?> requestQuote(@RequestBody Rfq request) {
        if (request.client() == null || request.client().isBlank() || request.side() == null
                || request.units() <= 0 || request.units() > 1000) return ResponseEntity.badRequest().build();
        try {
            return ResponseEntity.ok(bankWriter.submit(sequence -> {
                var synthetic = new VenueFeed.Best(110_000,110_004);
                var quoted = Pricing.quote(synthetic,request.units(),0,0);
                return RfqBook.issue(desk,request.client(),request.side(),request.units(),quoted,
                        System.currentTimeMillis(),30_000);
            }).get());
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return ResponseEntity.status(503).build();
        } catch (ExecutionException failure) {
            if (failure.getCause() instanceof IllegalStateException) return ResponseEntity.status(429).build();
            throw new IllegalStateException(failure.getCause());
        } catch (RejectedExecutionException unavailable) {
            return ResponseEntity.status(503).build();
        }
    }

    private String execute(Order order) {
        try {
            var fills = writer.submit(seq -> Matching.submit(orderBook,order)).get();
            return order.id() + " fills=" + fills.size();
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new RejectedExecutionException("outcome may be unknown",interrupted);
        } catch (ExecutionException failure) {
            if (failure.getCause() instanceof IllegalArgumentException invalid) throw invalid;
            throw new IllegalStateException(failure.getCause());
        }
    }
}
