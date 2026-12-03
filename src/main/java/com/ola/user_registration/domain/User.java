package com.ola.user_registration.domain;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.Instant;

/**
 * Domain model for a registered user.
 * Fields in the order produced by {@code @AllArgsConstructor}:
 * id, name, certificate (DER-encoded), registeredAt.
 */
@Data
@AllArgsConstructor
public class User {
    private Long id;
    private String name;
    private byte[] certificate;
    private Instant registeredAt;
}
