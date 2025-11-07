package com.Miraigate.share.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.Miraigate.share.entity.Party;

public interface PartyRepository extends JpaRepository<Party, Long> {
}
