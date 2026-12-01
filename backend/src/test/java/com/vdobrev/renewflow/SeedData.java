package com.vdobrev.renewflow;

final class SeedData {

    static final long ELIGIBLE_CONSUMER = 1;
    static final String ELIGIBLE_CONSUMER_PHONE_NATIONAL = "0881048271";
    static final String ELIGIBLE_CONSUMER_NUMBER = "NT-100201";
    static final long RECENTLY_EXPIRED_CONSUMER = 12;
    static final long EXPIRED_LONG_AGO_CONSUMER = 17;
    static final long UNPAID_BALANCE_CONSUMER = 25;
    static final long RENEWAL_IN_PROGRESS_CUSTOMER = 30;

    static final long CONSUMER_LOYALTY_OFFER = 2;
    static final long SOHO_ONLY_OFFER = 6;
    static final long INACTIVE_OFFER = 9;

    static final int CUSTOMER_COUNT = 40;

    private SeedData() {
    }
}
