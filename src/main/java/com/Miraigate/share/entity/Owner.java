package com.Miraigate.share.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("OWNER")
public class Owner extends Party {
	@Override
	public double getSharePercentage() {
		return 10.0;
	}
}
