package chnu.edu.websecurity26.config;

import org.springframework.data.domain.AuditorAware;
import org.springframework.lang.NonNull;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Supplies the auditor for the audit notes. The name is taken from the
 * authentication the JWT filter put into the security context, so a row records
 * the user whose token performed the write. Rows written outside a request, for
 * example the startup seed, are attributed to "system".
 */
@Component
public class JwtAuditorAware implements AuditorAware<String> {

    private static final String SYSTEM = "system";

    @Override
    @NonNull
    public Optional<String> getCurrentAuditor() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            return Optional.of(SYSTEM);
        }

        return Optional.of(authentication.getName());
    }
}
