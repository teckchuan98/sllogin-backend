package com.example.taskapi.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.session")
public class SessionProperties {

    private long timeoutHours = 12;

    public long getTimeoutHours() {
        return timeoutHours;
    }

    public void setTimeoutHours(long timeoutHours) {
        this.timeoutHours = timeoutHours;
    }
}
