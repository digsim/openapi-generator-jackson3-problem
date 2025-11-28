package com.example.demo;

import com.acme.financials.service.api.demo.SampleApi;
import com.acme.financials.service.api.demo.model.FinancialDataRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@RequiredArgsConstructor
@RestController
@Slf4j
public class FinancialServicesApi implements SampleApi {
    
    
    @Override
    public ResponseEntity<Void> saveFinancialData(FinancialDataRequest financialDataRequest) {
        log.info("Got the following currency type {}", financialDataRequest.getvCurrencyType());
        return ResponseEntity.noContent().build();
    }

}