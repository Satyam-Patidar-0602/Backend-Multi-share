package com.Miraigate.share.dto;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.Hibernate;
import org.hibernate.proxy.HibernateProxy;

import com.Miraigate.share.entity.Party;

import lombok.Data;

@Data
public class PartyDTO {
	private Long id;
	private String name;
	private String role_type;
	private Double balance;
	private Long parentId;
	private String parentName;
	private List<PartyDTO> children = new ArrayList<>();

	public static PartyDTO fromEntity(Party p) {
		PartyDTO dto = new PartyDTO();
		dto.setId(p.getId());
		dto.setName(p.getName());
		dto.setBalance(p.getBalance());
		String roleValue = getDiscriminatorValue(p);
		dto.setRole_type(roleValue);

		if (p.getParent() != null) {
			dto.setParentId(p.getParent().getId());
			dto.setParentName(p.getParent().getName());
		}

		return dto;
	}

	private static String getDiscriminatorValue(Party p) {
		try {
			Object unproxied = (p instanceof HibernateProxy)
					? ((HibernateProxy) p).getHibernateLazyInitializer().getImplementation()
					: p;
			String className = Hibernate.getClass(unproxied).getSimpleName().toUpperCase();
			if (className.equalsIgnoreCase("PARTY"))
				try {
					var roleField = unproxied.getClass().getDeclaredField("role_type");
					roleField.setAccessible(true);
					Object value = roleField.get(unproxied);
					return value != null ? value.toString().toUpperCase() : "UNKNOWN";
				} catch (Exception ignored) {
				}

			return className;
		} catch (Exception e) {
			return "UNKNOWN";
		}
	}
}
