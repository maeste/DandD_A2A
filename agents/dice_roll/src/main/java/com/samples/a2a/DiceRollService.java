package com.samples.a2a;

import jakarta.enterprise.context.ApplicationScoped;
import java.security.SecureRandom;

/**
 * Service for rolling dice (no LLM required).
 */
@ApplicationScoped
public class DiceRollService {

    private final SecureRandom random = new SecureRandom();

    /**
     * Roll a d20 dice (generates random number 1-20).
     *
     * @return random number between 1 and 20 (inclusive)
     */
    public int rollD20() {
        return random.nextInt(20) + 1;
    }
}
