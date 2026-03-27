package com.zpc.sso.server.repository;

import com.zpc.sso.server.domain.SigningKeyRecord;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SigningKeyRepository extends JpaRepository<SigningKeyRecord, Long> {

    Optional<SigningKeyRecord> findFirstByActiveTrueOrderByCreatedAtDesc();
}
