package com.Miraigate.share.controller;

import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.Miraigate.share.entity.Party;
import com.Miraigate.share.service.PartyService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/parties")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:5173")
public class PartyController {

	private final PartyService partyService;

	@PostMapping
	public ResponseEntity<?> createParty(@RequestBody Map<String, Object> request) {
		String name = (String) request.get("name");
		String roleType = ((String) request.get("role_type")).toUpperCase();
		Long parentId = request.get("parentId") != null ? Long.valueOf(request.get("parentId").toString()) : null;

		Party party = partyService.createPartyWithParent(name, roleType, parentId);
		return ResponseEntity.ok(party);
	}

	@GetMapping
	public ResponseEntity<List<Party>> getAllParties() {
		return ResponseEntity.ok(partyService.getAllParties());
	}

	@GetMapping("/flat")
	public ResponseEntity<List<Party>> getAllPartiesFlat() {
		return ResponseEntity.ok(partyService.getAllParties());
	}

	@GetMapping("/hierarchy")
	public ResponseEntity<List<Party>> getHierarchy() {
		return ResponseEntity.ok(partyService.getAllPartiesWithHierarchy());
	}

	@PutMapping("/{childId}/assign-parent/{parentId}")
	public ResponseEntity<?> assignParent(@PathVariable Long childId, @PathVariable Long parentId) {
		Party updated = partyService.assignParent(childId, parentId);
		return ResponseEntity.ok(updated);
	}
}
