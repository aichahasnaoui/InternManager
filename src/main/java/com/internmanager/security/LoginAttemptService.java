package com.internmanager.security;

import org.springframework.stereotype.Service;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;

/** Anti force brute : 5 echecs => compte verrouille 10 minutes. */
@Service
public class LoginAttemptService {

    private static final int MAX = 5;
    private static final Duration VERROU = Duration.ofMinutes(10);

    private record Entry(int count, Instant until) {}
    private final ConcurrentHashMap<String, Entry> map = new ConcurrentHashMap<>();

    private static String key(String email) { return email == null ? "" : email.trim().toLowerCase(); }

    public void echec(String email) {
        Instant now = Instant.now();
        map.compute(key(email), (k, e) -> {
            int c = (e == null || (e.until() != null && e.until().isBefore(now))) ? 1 : e.count() + 1;
            return new Entry(c, c >= MAX ? now.plus(VERROU) : null);
        });
    }

    public boolean bloque(String email) {
        Entry e = map.get(key(email));
        return e != null && e.until() != null && e.until().isAfter(Instant.now());
    }

    public void reussite(String email) { map.remove(key(email)); }
}
