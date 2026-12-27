package com.letsgoip.auth;

import java.security.SecureRandom;
import java.util.Locale;

/** 비밀번호를 잊었을 때 쓰는 코드. 예: K7QF-29XM-4TRB */
final class RecoveryCode {

    /** 손으로 옮겨 적을 때 헷갈리는 0, O, 1, I, L은 뺀다. */
    private static final String LETTERS = "ABCDEFGHJKMNPQRSTUVWXYZ23456789";
    private static final int LENGTH = 12;
    private static final SecureRandom RANDOM = new SecureRandom();

    private RecoveryCode() {
    }

    static String create() {
        StringBuilder code = new StringBuilder();
        for (int i = 0; i < LENGTH; i++) {
            if (i > 0 && i % 4 == 0) {
                code.append('-');
            }
            code.append(LETTERS.charAt(RANDOM.nextInt(LETTERS.length())));
        }
        return code.toString();
    }

    /** 소문자로 쓰거나 줄표, 띄어쓰기를 빼먹어도 같은 코드로 본다. */
    static String normalize(String code) {
        return code.replaceAll("[\\s-]", "").toUpperCase(Locale.ROOT);
    }
}
