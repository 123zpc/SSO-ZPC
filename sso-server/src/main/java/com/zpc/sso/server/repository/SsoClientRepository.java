package com.zpc.sso.server.repository;

import com.zpc.sso.server.domain.SsoClient;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SsoClientRepository extends JpaRepository<SsoClient, Long> {

    long countByEnabledTrue();

    List<SsoClient> findAllByOrderByCreatedAtDesc();

    Optional<SsoClient> findByClientId(String clientId);
}
