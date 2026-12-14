package com.example.backendMiga.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/** Habilita las tareas programadas (expiración de pagos Onepay abandonados). */
@Configuration
@EnableScheduling
public class SchedulingConfig {
}
