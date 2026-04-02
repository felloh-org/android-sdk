package com.felloh.sdk;

import java.util.regex.Pattern;

/**
 * Validates UUID format strings.
 */
final class UUIDValidator {
    private static final Pattern UUID_PATTERN = Pattern.compile(
            "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}$"
    );

    private UUIDValidator() {
    }

    static boolean isValid(String uuid) {
        if (uuid == null) {
            return false;
        }
        return UUID_PATTERN.matcher(uuid).matches();
    }
}
