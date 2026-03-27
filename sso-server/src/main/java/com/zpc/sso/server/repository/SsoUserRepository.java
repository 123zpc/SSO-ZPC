package com.zpc.sso.server.repository;

import com.zpc.sso.server.domain.SsoUser;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SsoUserRepository extends JpaRepository<SsoUser, String> {

    long countByEnabledTrue();

    Optional<SsoUser> findByUsername(String username);

    Optional<SsoUser> findByEmail(String email);
}
