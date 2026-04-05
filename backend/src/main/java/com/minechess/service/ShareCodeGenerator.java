package com.minechess.service;

import com.minechess.repository.MatchRepository;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

@Component
public class ShareCodeGenerator {

    private static final String CHARS = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
    private static final int CODE_LENGTH = 6;
    private final SecureRandom random = new SecureRandom();
    private final MatchRepository matchRepository;

    public ShareCodeGenerator(MatchRepository matchRepository) {
        this.matchRepository = matchRepository;
    }

    public String generate() {
        String code;
        do {
            code = generateCode();
        } while (matchRepository.existsByShareCode(code));
        return code;
    }

    private String generateCode() {
        StringBuilder sb = new StringBuilder(CODE_LENGTH);
        for (int i = 0; i < CODE_LENGTH; i++) {
            sb.append(CHARS.charAt(random.nextInt(CHARS.length())));
        }
        return sb.toString();
    }
}
