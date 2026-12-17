package com.banking.utility;

import java.util.concurrent.ThreadLocalRandom;


public class AccountNumberGenerator {

	public static long generate() {
        return ThreadLocalRandom.current().nextLong(1000000000L, 10000000000L);

	}

}
