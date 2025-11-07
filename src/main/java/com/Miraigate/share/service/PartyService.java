package com.Miraigate.share.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.Miraigate.share.dto.PartyHierarchyDTO;
import com.Miraigate.share.entity.Agent;
import com.Miraigate.share.entity.Customer;
import com.Miraigate.share.entity.Operator;
import com.Miraigate.share.entity.Owner;
import com.Miraigate.share.entity.Party;
import com.Miraigate.share.repository.PartyRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PartyService {

	private final PartyRepository partyRepository;

	@Transactional
	public Party createPartyWithParent(String name, String roleType, Long parentId) {
		Party party;

		switch (roleType.toUpperCase()) {
		case "OWNER" -> party = new Owner();
		case "OPERATOR" -> party = new Operator();
		case "AGENT" -> party = new Agent();
		case "CUSTOMER" -> party = new Customer();
		default -> throw new IllegalArgumentException("Invalid role type: " + roleType);
		}

		party.setName(name);
		party.setBalance(0.0);
		if (parentId != null) {
			Party parent = partyRepository.findById(parentId)
					.orElseThrow(() -> new IllegalArgumentException("Parent not found with ID: " + parentId));

			validateHierarchy(parent, party);
			party.setParent(parent);
			parent.getChildren().add(party);
		}

		return partyRepository.saveAndFlush(party);
	}

	@Transactional
	public Party assignParent(Long childId, Long parentId) {
		Party child = partyRepository.findById(childId)
				.orElseThrow(() -> new IllegalArgumentException("Child not found with ID: " + childId));
		Party parent = partyRepository.findById(parentId)
				.orElseThrow(() -> new IllegalArgumentException("Parent not found with ID: " + parentId));

		validateHierarchy(parent, child);

		child.setParent(parent);
		parent.getChildren().add(child);

		// Persist both
		partyRepository.save(parent);
		return partyRepository.saveAndFlush(child);
	}

	@Transactional(readOnly = true)
	public List<Party> getAllParties() {
		return partyRepository.findAll();
	}

	@Transactional(readOnly = true)
	public List<PartyHierarchyDTO> getCleanHierarchy() {
		List<Party> all = partyRepository.findAll();

		for (Party p : all)
			p.setChildren(all.stream().filter(c -> c.getParent() != null && c.getParent().getId().equals(p.getId()))
					.toList());

		return all.stream().filter(p -> p.getParent() == null).map(PartyHierarchyDTO::fromEntity).toList();
	}

	@Transactional(readOnly = true)
	public List<Party> getAllPartiesWithHierarchy() {
		List<Party> allParties = partyRepository.findAll();
		return allParties.stream().filter(p -> p.getParent() == null).peek(this::loadChildrenRecursively)
				.collect(Collectors.toList());
	}

	private void loadChildrenRecursively(Party p) {
		if (p.getChildren() != null && !p.getChildren().isEmpty())
			p.getChildren().forEach(child -> {
				child.getName();
				loadChildrenRecursively(child);
			});
	}

	private void validateHierarchy(Party parent, Party child) {
		if (child instanceof Owner)
			throw new IllegalArgumentException("❌ Owner cannot have a parent.");

		if (child instanceof Operator && !(parent instanceof Owner))
			throw new IllegalArgumentException("❌ Operator must have an Owner as parent.");

		if (child instanceof Agent && !(parent instanceof Operator))
			throw new IllegalArgumentException("❌ Agent must have an Operator as parent.");

		if (child instanceof Customer && !(parent instanceof Agent))
			throw new IllegalArgumentException("❌ Customer must have an Agent as parent.");
	}

}
