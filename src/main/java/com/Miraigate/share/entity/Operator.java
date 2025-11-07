package com.Miraigate.share.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("OPERATOR")
public class Operator extends Party {
	@Override
	public double getSharePercentage() {
		return 10.0; // Operator keeps 10%
	}
}
