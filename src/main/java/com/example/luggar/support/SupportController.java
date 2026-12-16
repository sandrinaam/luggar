package com.example.luggar.support;

import com.example.luggar.support.dto.SupportRequest;
import com.example.luggar.support.dto.SupportResponse;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/support")
public class SupportController {

    private final SupportService supportService;

    public SupportController(SupportService supportService) {
        this.supportService = supportService;
    }

    @PostMapping("/chat")
    public ResponseEntity<SupportResponse> chat(@Valid @RequestBody SupportRequest request){
        return supportService.execute(request);
    }
}
