package com.demo.loan;

import org.slf4j.*;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class LoanEventListener {
    private static final Logger log = LoggerFactory.getLogger(LoanEventListener.class);

    @KafkaListener(topics = "loan-events", groupId = "loan-audit")
    public void onEvent(String event) { log.info("Audit: {}", event); }
}
