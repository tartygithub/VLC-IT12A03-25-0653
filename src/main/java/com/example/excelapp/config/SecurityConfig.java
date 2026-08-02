package com.example.excelapp.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.ldap.authentication.BindAuthenticator;
import org.springframework.security.ldap.authentication.LdapAuthenticationProvider;
import org.springframework.security.ldap.search.FilterBasedLdapUserSearch;
import org.springframework.security.ldap.search.LdapUserSearch;
import org.springframework.security.ldap.userdetails.DefaultLdapAuthoritiesPopulator;
import org.springframework.security.ldap.DefaultSpringSecurityContextSource;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.util.matcher.AntPathRequestMatcher;

import java.util.Collections;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Value("${security.ldap.enabled:false}")
    private boolean ldapEnabled;

    @Value("${security.ldap.url:ldap://localhost:8389/dc=example,dc=com}")
    private String ldapUrl;

    @Value("${security.ldap.managerDn:cn=admin,dc=example,dc=com}")
    private String ldapManagerDn;

    @Value("${security.ldap.managerPassword:admin}")
    private String ldapManagerPassword;

    @Value("${security.ldap.userDnPatterns:uid={0},ou=users}")
    private String ldapUserDnPatterns;

    @Value("${security.ldap.userSearchBase:ou=users}")
    private String ldapUserSearchBase;

    @Value("${security.ldap.userSearchFilter:uid={0}}")
    private String ldapUserSearchFilter;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf
                .ignoringRequestMatchers(
                    new AntPathRequestMatcher("/h2-console/**"),
                    new AntPathRequestMatcher("/api/**"),
                    new AntPathRequestMatcher("/v3/api-docs/**"),
                    new AntPathRequestMatcher("/swagger-ui/**"),
                    new AntPathRequestMatcher("/swagger-ui.html")
                )
            )
            .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin())) // Allow H2 console frames
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(
                    new AntPathRequestMatcher("/login"),
                    new AntPathRequestMatcher("/register"),
                    new AntPathRequestMatcher("/css/**"),
                    new AntPathRequestMatcher("/js/**"),
                    new AntPathRequestMatcher("/images/**"),
                    new AntPathRequestMatcher("/webjars/**"),
                    new AntPathRequestMatcher("/h2-console/**"),
                    new AntPathRequestMatcher("/v3/api-docs/**"),
                    new AntPathRequestMatcher("/swagger-ui/**"),
                    new AntPathRequestMatcher("/swagger-ui.html"),
                    new AntPathRequestMatcher("/swagger-resources/**")
                ).permitAll()
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutRequestMatcher(new AntPathRequestMatcher("/logout"))
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            );

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) throws Exception {

        if (ldapEnabled) {
            // Configure LDAP Authentication Provider
            DefaultSpringSecurityContextSource contextSource = new DefaultSpringSecurityContextSource(ldapUrl);
            contextSource.setUserDn(ldapManagerDn);
            contextSource.setPassword(ldapManagerPassword);
            contextSource.afterPropertiesSet();

            BindAuthenticator authenticator = new BindAuthenticator(contextSource);
            if (ldapUserDnPatterns != null && !ldapUserDnPatterns.trim().isEmpty()) {
                authenticator.setUserDnPatterns(new String[]{ldapUserDnPatterns});
            }

            LdapUserSearch userSearch = new FilterBasedLdapUserSearch(
                    ldapUserSearchBase,
                    ldapUserSearchFilter,
                    contextSource
            );
            authenticator.setUserSearch(userSearch);

            DefaultLdapAuthoritiesPopulator authoritiesPopulator =
                    new DefaultLdapAuthoritiesPopulator(contextSource, "ou=groups");
            authoritiesPopulator.setGroupRoleAttribute("cn");
            authoritiesPopulator.setConvertToUpperCase(true);
            authoritiesPopulator.setRolePrefix("ROLE_");

            LdapAuthenticationProvider ldapProvider = new LdapAuthenticationProvider(authenticator, authoritiesPopulator);
            return new ProviderManager(Collections.singletonList(ldapProvider));
        } else {
            // Configure JPA (Database) Authentication Provider
            DaoAuthenticationProvider daoProvider = new DaoAuthenticationProvider();
            daoProvider.setUserDetailsService(userDetailsService);
            daoProvider.setPasswordEncoder(passwordEncoder);
            return new ProviderManager(Collections.singletonList(daoProvider));
        }
    }
}
