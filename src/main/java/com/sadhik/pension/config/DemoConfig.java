package com.sadhik.pension.config;

import org.springframework.context.annotation.*;
import java.time.Clock;

@Configuration
public class DemoConfig {
    @Bean Clock clock() { return Clock.systemDefaultZone(); }
}
