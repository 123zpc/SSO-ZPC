package com.zpc.sso.client.service;

import java.io.Serializable;
import java.time.Instant;

public record SsoTokenBundle(String accessToken, String refreshToken, Instant expiresAt, SsoPrincipal principal) implements Serializable {
}
