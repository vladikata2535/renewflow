package com.vdobrev.renewflow.customer;

import java.util.Locale;
import java.util.regex.Pattern;

record CustomerSearch(String textPattern, String phonePattern) {

    private static final Pattern SEPARATORS = Pattern.compile("[\\s()-]");
    private static final Pattern NATIONAL_MOBILE = Pattern.compile("0\\d+");

    static CustomerSearch of(String query) {
        var trimmed = query.trim();
        var text = "%" + trimmed.toLowerCase(Locale.ROOT) + "%";
        var phone = SEPARATORS.matcher(trimmed).replaceAll("");
        if (NATIONAL_MOBILE.matcher(phone).matches()) {
            phone = "+359" + phone.substring(1);
        }
        return new CustomerSearch(text, "%" + phone + "%");
    }
}
