package fit.iuh.se.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;

import java.io.IOException;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
public class SecurityConfig {

    @Bean
    public BCryptPasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService() {
        UserDetails admin = User.builder()
                .username("admin")
                .password(passwordEncoder().encode("123"))
                .roles("ADMIN")
                .build();

        UserDetails customer = User.builder()
                .username("customer")
                .password(passwordEncoder().encode("111"))
                .roles("CUSTOMER")
                .build();

        return new InMemoryUserDetailsManager(admin, customer);
    }

    @Bean
    public AuthenticationSuccessHandler authenticationSuccessHandler() {
        return new AuthenticationSuccessHandler() {
            @Override
            public void onAuthenticationSuccess(HttpServletRequest request,
                                                HttpServletResponse response,
                                                Authentication authentication) throws IOException, ServletException {
                boolean isAdmin = authentication.getAuthorities().stream()
                        .anyMatch(grantedAuthority -> grantedAuthority.getAuthority().equals("ROLE_ADMIN"));

                if (isAdmin) {
                    response.sendRedirect("/home"); // Admin -> trang home
                } else {
                    response.sendRedirect("/product"); // Customer -> trang product
                }
            }
        };
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        // Guest: Đăng ký, xem sản phẩm không cần đăng nhập
                        .requestMatchers("/login", "/register", "/signup", "/css/**", "/js/**", "/images/**", "/uploads/**", "/test").permitAll()
                        .requestMatchers("/product", "/product/list", "/product/**").permitAll()

                        // Admin: trang home
                        .requestMatchers("/home").hasRole("ADMIN")

                        // Customer + Admin: Order, tra cứu đơn hàng
                        .requestMatchers("/order/**", "/cart/**", "/orderline/**").hasAnyRole("CUSTOMER", "ADMIN")

                        // Admin only: quản trị
                        .requestMatchers("/product/add", "/product/edit/**", "/product/delete/**", "/admin/**", "/customer/manage/**").hasRole("ADMIN")

                        // Các request còn lại phải chứng thực
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        // Nếu có trang login custom thì mở dòng dưới
                        // .loginPage("/login")
                        .successHandler(authenticationSuccessHandler()) // Sử dụng custom success handler
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout=true")
                        .invalidateHttpSession(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                );
        return http.build();
    }
}