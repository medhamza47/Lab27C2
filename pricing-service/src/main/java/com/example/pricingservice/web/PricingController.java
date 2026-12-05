package com.example.pricingservice.web;

import java.util.concurrent.ThreadLocalRandom;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/prices")
public class PricingController {
    @GetMapping("/{bookId}")
    public double price(@PathVariable long bookId,
                        @RequestParam(defaultValue = "false") boolean fail) {
        if (fail || ThreadLocalRandom.current().nextInt(100) < 30) {
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "Tarif indisponible");
        }
        return 50.0 + Math.floorMod(bookId, 10) * 5.0;
    }
}
