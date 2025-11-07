package com.Miraigate.share.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.Miraigate.share.service.TransactionService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173", allowCredentials = "true")
public class TransactionController {

	private final TransactionService transactionService;

	@PostMapping
	public ResponseEntity<?> process(@RequestBody Map<String, Object> request) {
		try {
			Long fromPartyId = Long.valueOf(request.get("fromPartyId").toString());
			double amount = Double.parseDouble(request.get("amount").toString());
			String description = request.get("description").toString();
			String type = request.get("type").toString();
			Map<String, Object> result = transactionService.processTransaction(fromPartyId, amount, description, type);
			return ResponseEntity.ok(result);

		} catch (RuntimeException e) {
			return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
		} catch (Exception e) {
			return ResponseEntity.internalServerError().body(Map.of("message", "Unexpected error occurred"));
		}
	}

	@GetMapping
	public ResponseEntity<?> getAll() {
		return ResponseEntity.ok(transactionService.getAllTransactions());
	}
}
