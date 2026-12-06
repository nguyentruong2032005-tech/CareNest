package com.carenest.common.util;

/**
 * Checked exception thrown when real OTP delivery (Gmail SMTP or SMS Gateway) fails or is unconfigured.
 */
public class OtpDeliveryException extends Exception {

    public OtpDeliveryException(String message) {
        super(message);
    }

    public OtpDeliveryException(String message, Throwable cause) {
        super(message, cause);
    }
}
