package com.Miraigate.share.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("AGENT")
public class Agent extends Party {
	@Override
	public double getSharePercentage() {
		return 20.0; // Agent keeps 20%
	}
}
