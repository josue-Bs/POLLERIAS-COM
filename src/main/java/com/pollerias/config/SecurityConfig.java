package com.pollerias.config;


import com.pollerias.security.SuscripcionSecurityFilter;
import org.springframework.security.web.authentication.AnonymousAuthenticationFilter;
import com.pollerias.security.CustomUserDetailsService;
import com.pollerias.security.superadmin.SuperAdminDetailsService;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;

import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // ==========================================
    // SERVICIO DE AUTENTICACION SUPERADMIN
    // ==========================================

    @Bean
    public SuperAdminDetailsService superAdminDetailsService(
            com.pollerias.repository.SuperAdminRepository repository
    ) {
        return new SuperAdminDetailsService(repository);
    }

    // ==========================================
    // PROVIDER SUPERADMIN
    // ==========================================

    @Bean
    public DaoAuthenticationProvider superAdminAuthenticationProvider(
            SuperAdminDetailsService detailsService,
            PasswordEncoder passwordEncoder
    ) {
        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider();

        provider.setUserDetailsService(detailsService);
        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    // ==========================================
    // PROVIDER POLLERIAS
    // ==========================================

    @Bean
    public DaoAuthenticationProvider tenantAuthenticationProvider(
            CustomUserDetailsService detailsService,
            PasswordEncoder passwordEncoder
    ) {
        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider();

        provider.setUserDetailsService(detailsService);
        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    // ==========================================
    // CONTEXTO DE SEGURIDAD SUPERADMIN
    // ==========================================

    @Bean
    public SecurityContextRepository superAdminSecurityContextRepository() {
        HttpSessionSecurityContextRepository repository =
                new HttpSessionSecurityContextRepository();

        repository.setSpringSecurityContextKey(
                "SUPERADMIN_SECURITY_CONTEXT"
        );

        return repository;
    }

    // ==========================================
    // CONTEXTO DE SEGURIDAD POLLERIAS
    // ==========================================

    @Bean
    public SecurityContextRepository tenantSecurityContextRepository() {
        HttpSessionSecurityContextRepository repository =
                new HttpSessionSecurityContextRepository();

        repository.setSpringSecurityContextKey(
                "TENANT_SECURITY_CONTEXT"
        );

        return repository;
    }

    // ==========================================
    // SEGURIDAD SUPERADMIN
    // ==========================================

    @Bean
    @Order(1)
    public SecurityFilterChain superAdminSecurityFilterChain(
            HttpSecurity http,
            DaoAuthenticationProvider superAdminAuthenticationProvider,
            SecurityContextRepository superAdminSecurityContextRepository
    ) throws Exception {

        http
            .securityMatcher("/superadmin/**")

            .authenticationProvider(superAdminAuthenticationProvider)

            .securityContext(context -> context
                    .securityContextRepository(
                            superAdminSecurityContextRepository
                    )
            )

            .authorizeHttpRequests(auth -> auth
                    .requestMatchers(
                            "/superadmin/login",
                            "/superadmin/css/**",
                            "/superadmin/js/**"
                    ).permitAll()

                    .anyRequest().hasRole("SUPERADMIN")
            )

            .formLogin(form -> form
                    .loginPage("/superadmin/login")
                    .loginProcessingUrl("/superadmin/login")
                    .defaultSuccessUrl("/superadmin", true)
                    .failureUrl("/superadmin/login?error")
                    .permitAll()
            )

            .logout(logout -> logout
                    .logoutUrl("/superadmin/logout")
                    .logoutSuccessUrl("/superadmin/login?logout")
                    .invalidateHttpSession(false)
                    .clearAuthentication(true)
                    .permitAll()
            );

        return http.build();
    }

    // ==========================================
    // SEGURIDAD POLLERIAS
    // ==========================================

    @Bean
@Order(2)
public SecurityFilterChain tenantSecurityFilterChain(
        HttpSecurity http,
        DaoAuthenticationProvider tenantAuthenticationProvider,
        SecurityContextRepository tenantSecurityContextRepository,
        SuscripcionSecurityFilter suscripcionSecurityFilter
) throws Exception {

    http
        .authenticationProvider(tenantAuthenticationProvider)

        .securityContext(context -> context
                .securityContextRepository(
                        tenantSecurityContextRepository
                )
        )

        .addFilterAfter(
                suscripcionSecurityFilter,
                AnonymousAuthenticationFilter.class
        )

        .authorizeHttpRequests(auth -> auth

                .requestMatchers(
                        "/css/**",
                        "/js/**",
                        "/images/**",
                        "/login",
                        "/error",
                        "/suscripcion-vencida"
                ).permitAll()

                .requestMatchers("/dashboard/**")
                .hasAnyRole("PROPIETARIO", "ADMINISTRADOR")

                .requestMatchers("/admin/**")
                .hasAnyRole("PROPIETARIO", "ADMINISTRADOR")

                .requestMatchers("/pos/**")
                .hasAnyRole(
                        "PROPIETARIO",
                        "ADMINISTRADOR",
                        "CAJERO",
                        "MOZO"
                )

                .requestMatchers("/cocina/**")
                .hasAnyRole(
                        "PROPIETARIO",
                        "ADMINISTRADOR",
                        "COCINA"
                )

                .requestMatchers("/caja/**")
                .hasAnyRole(
                        "PROPIETARIO",
                        "ADMINISTRADOR",
                        "CAJERO"
                )

                .requestMatchers("/inventario/**")
                .hasAnyRole(
                        "PROPIETARIO",
                        "ADMINISTRADOR",
                        "ALMACEN"
                )

                .requestMatchers("/recetas/**")
                .hasAnyRole(
                        "PROPIETARIO",
                        "ADMINISTRADOR",
                        "ALMACEN",
                        "COCINA"
                )

                .anyRequest().authenticated()
        )

        .formLogin(form -> form
                .loginPage("/login")
                .defaultSuccessUrl("/", true)
                .permitAll()
        )

        .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(false)
                .clearAuthentication(true)
                .permitAll()
        );

    return http.build();
}
}