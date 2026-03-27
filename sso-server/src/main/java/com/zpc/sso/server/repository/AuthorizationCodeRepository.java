package com.zpc.sso.server.repository;

import com.zpc.sso.server.domain.AuthorizationCodeRecord;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuthorizationCodeRepository extends JpaRepository<AuthorizationCodeRecord, Long> {

    Optional<AuthorizationCodeRecord> findByCode(String code);
}
