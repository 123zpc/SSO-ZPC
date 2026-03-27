package com.zpc.sso.server.repository;

import com.zpc.sso.server.domain.RefreshTokenRecord;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RefreshTokenRepository extends JpaRepository<RefreshTokenRecord, Long> {

    Optional<RefreshTokenRecord> findByTokenId(String tokenId);
}
