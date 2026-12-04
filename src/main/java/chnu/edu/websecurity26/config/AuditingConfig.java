package chnu.edu.websecurity26.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@Configuration
@EnableJpaAuditing(auditorAwareRef = "jwtAuditorAware")
public class AuditingConfig {
}
