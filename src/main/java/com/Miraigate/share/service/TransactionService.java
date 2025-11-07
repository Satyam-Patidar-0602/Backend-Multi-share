package com.Miraigate.share.service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.Miraigate.share.entity.Party;
import com.Miraigate.share.entity.Transaction;
import com.Miraigate.share.repository.PartyRepository;
import com.Miraigate.share.repository.TransactionRepository;

import lombok.RequiredArgsConstructor;

@Service
@Transactional
@RequiredArgsConstructor
public class TransactionService {

	private final TransactionRepository transactionRepository;
	private final PartyRepository partyRepository;

	public Map<String, Object> processTransaction(Long fromPartyId, double amount, String description, String type) {
		Party customer = partyRepository.findById(fromPartyId)
				.orElseThrow(() -> new RuntimeException("Customer not found"));

		Party agent = customer.getParent();
		Party operator = agent != null ? agent.getParent() : null;
		Party owner = operator != null ? operator.getParent() : null;
		if (agent == null || operator == null || owner == null)
			throw new RuntimeException("Incomplete hierarchy! Customer must be linked to Agent → Operator → Owner.");

		double agentShare = amount * 0.20;
		double operatorShare = amount * 0.10;
		double ownerShare = amount * 0.10;

		Map<String, Object> response = new LinkedHashMap<>();
		List<Map<String, Object>> distribution = new ArrayList<>();

		if (type.equalsIgnoreCase("LOSS")) {
			// Money flows upward: Customer → Agent → Operator → Owner
			customer.debit(amount);
			agent.credit(agentShare);
			operator.credit(operatorShare);
			owner.credit(ownerShare);

			distribution
					.add(Map.of("party", customer.getName(), "role", "CUSTOMER", "amount", -amount, "percent", 100));
			distribution.add(Map.of("party", agent.getName(), "role", "AGENT", "amount", agentShare, "percent", 20));
			distribution.add(
					Map.of("party", operator.getName(), "role", "OPERATOR", "amount", operatorShare, "percent", 10));
			distribution.add(Map.of("party", owner.getName(), "role", "OWNER", "amount", ownerShare, "percent", 10));

		} else if (type.equalsIgnoreCase("PROFIT")) {
			owner.debit(ownerShare);
			operator.debit(operatorShare);
			agent.debit(agentShare);
			customer.credit(amount - (agentShare + operatorShare + ownerShare));

			distribution.add(Map.of("party", owner.getName(), "role", "OWNER", "amount", -ownerShare, "percent", 10));
			distribution.add(
					Map.of("party", operator.getName(), "role", "OPERATOR", "amount", -operatorShare, "percent", 10));
			distribution.add(Map.of("party", agent.getName(), "role", "AGENT", "amount", -agentShare, "percent", 20));
			distribution.add(Map.of("party", customer.getName(), "role", "CUSTOMER", "amount",
					amount - (agentShare + operatorShare + ownerShare), "percent", 60));
		} else
			throw new RuntimeException("Invalid transaction type: must be LOSS or PROFIT");

		partyRepository.saveAll(List.of(customer, agent, operator, owner));

		Transaction transaction = new Transaction();
		transaction.setFromParty(customer);
		transaction.setAmount(amount);
		transaction.setDescription(description);
		transactionRepository.save(transaction);

		response.put("transaction", transaction);
		response.put("distribution", distribution);
		response.put("type", type);
		response.put("flow", type.equalsIgnoreCase("LOSS") ? "UPWARD" : "DOWNWARD");

		return response;
	}

	public List<Transaction> getAllTransactions() {
		return transactionRepository.findAll();
	}
}
