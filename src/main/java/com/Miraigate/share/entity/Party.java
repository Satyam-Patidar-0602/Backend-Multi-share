package com.Miraigate.share.entity;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import jakarta.persistence.CascadeType;
import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.DiscriminatorType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "role_type", discriminatorType = DiscriminatorType.STRING)
@Table(name = "parties")
@JsonIgnoreProperties({ "hibernateLazyInitializer", "handler" })
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "role_type")
@JsonSubTypes({ @JsonSubTypes.Type(value = Owner.class, name = "OWNER"),
		@JsonSubTypes.Type(value = Operator.class, name = "OPERATOR"),
		@JsonSubTypes.Type(value = Agent.class, name = "AGENT"),
		@JsonSubTypes.Type(value = Customer.class, name = "CUSTOMER") })
public abstract class Party {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	private String name;
	private double balance = 0.0;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "parent_id")
	@JsonBackReference // 👈 prevents recursion upward
	private Party parent;

	@OneToMany(mappedBy = "parent", cascade = CascadeType.ALL, orphanRemoval = true)
	@JsonManagedReference // 👈 allows full serialization downward
	private List<Party> children = new ArrayList<>();

	public abstract double getSharePercentage();

	public void credit(double amount) {
		this.balance += amount;
	}

	public void debit(double amount) {
		this.balance -= amount;
	}

	@JsonProperty("parentName")
	public String getParentName() {
		return parent != null ? parent.getName() : null;
	}

	@JsonProperty("role_type")
	public String getRoleType() {
		String type = this.getClass().getSimpleName().toUpperCase();
		// Strip any Hibernate proxy class names
		if (type.contains("HIBERNATEPROXY") || type.contains("PARTY$HIBERNATEPROXY")) {
			if (this instanceof Owner)
				return "OWNER";
			if (this instanceof Operator)
				return "OPERATOR";
			if (this instanceof Agent)
				return "AGENT";
			if (this instanceof Customer)
				return "CUSTOMER";
			return "PARTY";
		}
		return type;
	}

}
