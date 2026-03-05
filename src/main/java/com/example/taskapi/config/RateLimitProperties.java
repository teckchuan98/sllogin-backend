package com.example.taskapi.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "app.rate-limit")
public class RateLimitProperties {

    private int loginCapacity = 5;
    private int loginRefillMinutes = 1;
    private int apiCapacity = 30;
    private int apiRefillSeconds = 10;

    public int getLoginCapacity() {
        return loginCapacity;
    }

    public void setLoginCapacity(int loginCapacity) {
        this.loginCapacity = loginCapacity;
    }

    public int getLoginRefillMinutes() {
        return loginRefillMinutes;
    }

    public void setLoginRefillMinutes(int loginRefillMinutes) {
        this.loginRefillMinutes = loginRefillMinutes;
    }

    public int getApiCapacity() {
        return apiCapacity;
    }

    public void setApiCapacity(int apiCapacity) {
        this.apiCapacity = apiCapacity;
    }

    public int getApiRefillSeconds() {
        return apiRefillSeconds;
    }

    public void setApiRefillSeconds(int apiRefillSeconds) {
        this.apiRefillSeconds = apiRefillSeconds;
    }
}
