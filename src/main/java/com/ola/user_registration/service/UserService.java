package com.ola.user_registration.service;

import com.ola.user_registration.domain.User;
import org.bouncycastle.asn1.x500.X500Name;
import org.bouncycastle.cert.jcajce.JcaX509CertificateConverter;
import org.bouncycastle.cert.jcajce.JcaX509v3CertificateBuilder;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.bouncycastle.operator.jcajce.JcaContentSignerBuilder;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayInputStream;
import java.math.BigInteger;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.Security;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * Business logic for user registration.
 *
 * <p>Enforces the unique-letter rule: a new name may not share any letter with
 * any name that was registered before. Also issues a self-signed X.509
 * certificate (3-year validity) for every new user via BouncyCastle.</p>
 */
@Service
public class UserService {

    static {
        Security.addProvider(new BouncyCastleProvider());
    }

    private static final Pattern LETTERS = Pattern.compile("[a-z]+");

    /** Metadata extracted from an X.509 certificate for the API response. */
    public record Metadata(String issuer,
                           String subject,
                           Instant validityDate,
                           Instant expirationDate) {}

    private final List<User> users = new ArrayList<>();
    private final AtomicLong seq = new AtomicLong();

    /** Register a new user. Creates a certificate and stores the user. */
    public User register(String name) {
        if (name == null || !LETTERS.matcher(name).matches()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
                    "Name must consist only of lowercase letters a-z.");
        }

        Set<Character> used = users.stream()
                .flatMap(u -> u.getName().chars().mapToObj(c -> (char) c))
                .collect(Collectors.toSet());

        Set<Character> wanted = name.chars().mapToObj(c -> (char) c)
                                            .collect(Collectors.toSet());
        wanted.retainAll(used);
        if (!wanted.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Letters already used by other users: " + wanted);
        }

        byte[] cert = createSelfSigned(name);
        User u = new User(seq.incrementAndGet(), name, cert, Instant.now());
        users.add(u);
        return u;
    }

    public List<User> all() {
        return List.copyOf(users);
    }

    /** All users registered strictly after the given time. */
    public List<User> after(Instant t) {
        return users.stream()
                .filter(u -> u.getRegisteredAt().isAfter(t))
                .toList();
    }

    /** Extract issuer, subject, validity and expiration from a user's cert. */
    public Metadata metadataOf(Long id) {
        User u = users.stream()
                .filter(x -> x.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "User " + id + " not found."));
        try {
            X509Certificate c = (X509Certificate) CertificateFactory
                    .getInstance("X.509")
                    .generateCertificate(new ByteArrayInputStream(u.getCertificate()));
            return new Metadata(
                    c.getIssuerX500Principal().getName(),
                    c.getSubjectX500Principal().getName(),
                    c.getNotBefore().toInstant(),
                    c.getNotAfter().toInstant());
        } catch (Exception e) {
            throw new RuntimeException("Failed to read certificate", e);
        }
    }

    /**
     * Build a self-signed X.509 v3 certificate with 3-year validity.
     * RSA 2048-bit key, SHA256withRSA signature.
     */
    private byte[] createSelfSigned(String commonName) {
        try {
            KeyPairGenerator kpg = KeyPairGenerator.getInstance("RSA");
            kpg.initialize(2048);
            KeyPair kp = kpg.generateKeyPair();

            X500Name dn = new X500Name("CN=" + commonName);
            Instant now = Instant.now();

            JcaX509v3CertificateBuilder builder = new JcaX509v3CertificateBuilder(
                    dn,
                    BigInteger.valueOf(System.currentTimeMillis()),
                    Date.from(now),
                    Date.from(now.plus(3 * 365, ChronoUnit.DAYS)),
                    dn,
                    kp.getPublic());

            return new JcaX509CertificateConverter()
                    .setProvider("BC")
                    .getCertificate(builder.build(
                            new JcaContentSignerBuilder("SHA256WithRSA")
                                    .setProvider("BC")
                                    .build(kp.getPrivate())))
                    .getEncoded();
        } catch (Exception e) {
            throw new RuntimeException("Failed to create self-signed certificate", e);
        }
    }
}
