package hr.algebra.issfinal.security;

import hr.algebra.issfinal.config.AppProperties;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserAccountDetailsService implements UserDetailsService {

    private final AppProperties appProperties;
    private final UserDetails readOnlyUser;
    private final UserDetails fullAccessUser;

    public UserAccountDetailsService(AppProperties appProperties, PasswordEncoder passwordEncoder) {
        this.appProperties = appProperties;
        this.readOnlyUser = new User(
                appProperties.getSecurity().getReadOnly().getUsername(),
                passwordEncoder.encode(appProperties.getSecurity().getReadOnly().getPassword()),
                List.of(new SimpleGrantedAuthority("ROLE_READ_ONLY"))
        );
        this.fullAccessUser = new User(
                appProperties.getSecurity().getFullAccess().getUsername(),
                passwordEncoder.encode(appProperties.getSecurity().getFullAccess().getPassword()),
                List.of(new SimpleGrantedAuthority("ROLE_FULL_ACCESS"))
        );
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        if (appProperties.getSecurity().getReadOnly().getUsername().equals(username)) {
            return readOnlyUser;
        }

        if (appProperties.getSecurity().getFullAccess().getUsername().equals(username)) {
            return fullAccessUser;
        }

        throw new UsernameNotFoundException("Unknown user: " + username);
    }
}