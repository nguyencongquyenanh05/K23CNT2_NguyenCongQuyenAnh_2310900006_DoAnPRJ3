package K23CNT2_NguyenCongQuyenAnh_2310900006.config;

import K23CNT2_NguyenCongQuyenAnh_2310900006.service.NcqaUserDetailsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class NcqaSecurityConfig {

    @Autowired
    private NcqaUserDetailsService userDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        // 1. File tĩnh
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**").permitAll()

                        // 2. Trang công khai
                        .requestMatchers("/", "/login", "/register", "/home/**", "/products/**", "/product/**").permitAll()
                        .requestMatchers("/services", "/news", "/contact", "/about", "/promotions", "/cart/**").permitAll()

                        // 3. QUYỀN ADMIN (Vào trang quản trị)
                        .requestMatchers("/admin/**").hasAnyAuthority("ADMIN")

                        // 4. QUYỀN NHÂN VIÊN & ADMIN (Vào trang xử lý đơn hàng)
                        .requestMatchers("/staff/**").hasAnyAuthority("STAFF", "ADMIN")

                        // 5. Các trang còn lại (Profile, Lưu voucher...) cần đăng nhập
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .loginProcessingUrl("/login")
                        .defaultSuccessUrl("/", true) // Luôn về trang chủ sau khi login
                        .failureUrl("/login?error=true")
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutUrl("/logout")
                        .logoutSuccessUrl("/login?logout=true")
                        .permitAll()
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }
}