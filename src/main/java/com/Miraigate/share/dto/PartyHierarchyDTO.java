package com.Miraigate.share.dto;

import java.util.ArrayList;
import java.util.List;

import com.Miraigate.share.entity.Party;

import lombok.Data;

@Data
public class PartyHierarchyDTO {
	private Long id;
	private String name;
	private String role_type;
	private Double balance;
	private List<PartyHierarchyDTO> children = new ArrayList<>();

	public static PartyHierarchyDTO fromEntity(Party party) {
		PartyHierarchyDTO dto = new PartyHierarchyDTO();
		dto.setId(party.getId());
		dto.setName(party.getName());
		dto.setRole_type(party.getClass().getSimpleName().toUpperCase());
		dto.setBalance(party.getBalance());
		if (party.getChildren() != null && !party.getChildren().isEmpty())
			dto.setChildren(party.getChildren().stream().map(PartyHierarchyDTO::fromEntity).toList());
		return dto;
	}
}
