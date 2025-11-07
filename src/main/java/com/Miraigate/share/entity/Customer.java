package com.Miraigate.share.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("CUSTOMER")
public class Customer extends Party {
	@Override
	public double getSharePercentage() {
		return 0.0; // Customer keeps 0 during loss
	}
}
