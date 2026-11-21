package com.yurtar.features.subs.repository;

import com.yurtar.features.subs.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface SubsRepository extends JpaRepository<Subscription, UUID> {

}
