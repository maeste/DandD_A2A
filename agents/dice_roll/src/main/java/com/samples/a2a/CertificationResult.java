package com.samples.a2a;

/**
 * Result of dice roll certification.
 */
public class CertificationResult {

    private final int diceValue;
    private final String timestamp;
    private final String hashcode;
    private final String certificationId;

    /**
     * Constructor for CertificationResult.
     *
     * @param diceValue the dice value
     * @param timestamp the timestamp
     * @param hashcode the hashcode
     * @param certificationId the certification ID
     */
    public CertificationResult(final int diceValue,
                               final String timestamp,
                               final String hashcode,
                               final String certificationId) {
        this.diceValue = diceValue;
        this.timestamp = timestamp;
        this.hashcode = hashcode;
        this.certificationId = certificationId;
    }

    /**
     * Gets the dice value.
     *
     * @return the dice value
     */
    public int getDiceValue() {
        return diceValue;
    }

    /**
     * Gets the timestamp.
     *
     * @return the timestamp
     */
    public String getTimestamp() {
        return timestamp;
    }

    /**
     * Gets the hashcode.
     *
     * @return the hashcode
     */
    public String getHashcode() {
        return hashcode;
    }

    /**
     * Gets the certification ID.
     *
     * @return the certification ID
     */
    public String getCertificationId() {
        return certificationId;
    }
}
