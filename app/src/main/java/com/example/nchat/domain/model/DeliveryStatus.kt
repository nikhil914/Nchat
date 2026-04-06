package com.example.nchat.domain.model

/**
 * Delivery status of a message following WhatsApp's tick model.
 */
enum class DeliveryStatus {
    /** Message created locally, not yet sent */
    PENDING,
    /** Message being sent to XMPP server */
    SENDING,
    /** Server acknowledged receipt (single grey ✓) */
    SENT,
    /** Recipient device received the message (double grey ✓✓) */
    DELIVERED,
    /** Recipient read the message (double blue ✓✓) */
    READ,
    /** Message failed to send */
    FAILED
}
