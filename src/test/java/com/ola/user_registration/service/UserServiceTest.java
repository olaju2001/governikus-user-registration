package com.ola.user_registration.service;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class UserServiceTest {

    private final UserService service = new UserService();

    @Test
    void register_firstUser_succeeds() {
        var user = service.register("otto");
        assertThat(user.getId()).isEqualTo(1L);
        assertThat(user.getName()).isEqualTo("otto");
        assertThat(user.getCertificate()).isNotEmpty();
        assertThat(user.getRegisteredAt()).isNotNull();
    }

    @Test
    void register_rejects_whenNameSharesLetterWithExistingUser() {
        service.register("otto");
        assertThatThrownBy(() -> service.register("tom"))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("Letters already used");
    }

    @Test
    void register_allowsMultipleUsers_whenLettersDoNotOverlap() {
        service.register("otto");
        service.register("anna");
        service.register("fred");
        assertThat(service.all()).hasSize(3);
    }

    @Test
    void register_rejects_whenNameContainsUppercase() {
        assertThatThrownBy(() -> service.register("Otto"))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessageContaining("lowercase");
    }

    @Test
    void register_rejects_whenNameIsEmpty() {
        assertThatThrownBy(() -> service.register(""))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void register_rejects_whenNameIsNull() {
        assertThatThrownBy(() -> service.register(null))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void metadataOf_returnsIssuerSubjectAndValidity() {
        var user = service.register("alice");
        var meta = service.metadataOf(user.getId());

        assertThat(meta.issuer()).contains("CN=alice");
        assertThat(meta.subject()).contains("CN=alice");
        assertThat(meta.validityDate()).isNotNull();
        assertThat(meta.expirationDate()).isAfter(meta.validityDate());
    }

    @Test
    void after_returnsOnlyUsersRegisteredAfterGivenTime() throws InterruptedException {
        service.register("otto");
        Thread.sleep(10);
        var cutoff = java.time.Instant.now();
        Thread.sleep(10);
        service.register("anna");

        var recent = service.after(cutoff);
        assertThat(recent).hasSize(1);
        assertThat(recent.get(0).getName()).isEqualTo("anna");
    }
}
