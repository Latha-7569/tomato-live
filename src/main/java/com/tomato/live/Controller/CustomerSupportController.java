
package com.tomato.live.Controller;

import com.tomato.live.dto.SupportRequest;
import com.tomato.live.dto.SupportResponse;
import com.tomato.live.service.CustomerSupportService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/customer/support")
public class CustomerSupportController {

    private final CustomerSupportService customerSupportService;

    public CustomerSupportController(
            CustomerSupportService customerSupportService) {
        this.customerSupportService = customerSupportService;
    }

    @PostMapping("/ask")
    public ResponseEntity<SupportResponse> askQuestion(
            @RequestBody SupportRequest request,
            Authentication authentication) {

        SupportResponse response =
                customerSupportService.answerQuestion(request, authentication);

        return ResponseEntity.ok(response);
    }
}
