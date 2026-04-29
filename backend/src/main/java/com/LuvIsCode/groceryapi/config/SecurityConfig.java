package com.LuvIsCode.groceryapi.config;

import java.util.Arrays;
import java.util.List;

import com.LuvIsCode.groceryapi.auth.CookieProperties;
import com.LuvIsCode.groceryapi.auth.JwtProperties;
import com.LuvIsCode.groceryapi.auth.SellerAuthenticationFilter;
import com.LuvIsCode.groceryapi.auth.SellerProperties;
import com.LuvIsCode.groceryapi.auth.UserAuthenticationFilter;
import com.LuvIsCode.groceryapi.cloudinary.CloudinaryProperties;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableMethodSecurity
@EnableConfigurationProperties({
	SellerProperties.class,
	JwtProperties.class,
	CookieProperties.class,
	CloudinaryProperties.class
})
public class SecurityConfig {

	private final UserAuthenticationFilter userAuthenticationFilter;
	private final SellerAuthenticationFilter sellerAuthenticationFilter;
	private final SecurityErrorResponseWriter securityErrorResponseWriter;

	@Value("${app.cors.allowed-origins}")
	private String allowedOrigins;

	public SecurityConfig(
		UserAuthenticationFilter userAuthenticationFilter,
		SellerAuthenticationFilter sellerAuthenticationFilter,
		SecurityErrorResponseWriter securityErrorResponseWriter
	) {
		this.userAuthenticationFilter = userAuthenticationFilter;
		this.sellerAuthenticationFilter = sellerAuthenticationFilter;
		this.securityErrorResponseWriter = securityErrorResponseWriter;
	}

	@Bean
	SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		http
			.csrf(AbstractHttpConfigurer::disable)
			.cors(Customizer.withDefaults())
			.formLogin(AbstractHttpConfigurer::disable)
			.httpBasic(AbstractHttpConfigurer::disable)
			.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
			.exceptionHandling(exceptions -> exceptions
				.authenticationEntryPoint((request, response, exception) ->
					securityErrorResponseWriter.writeUnauthorized(response))
				.accessDeniedHandler((request, response, exception) ->
					securityErrorResponseWriter.writeForbidden(response)))
			.authorizeHttpRequests(authorize -> authorize
				.requestMatchers("/api/user/login", "/api/seller/login", "/api/users/register").permitAll()
				.requestMatchers(
					"/api/seller/is-auth",
					"/api/seller/products",
					"/api/seller/product/add",
					"/api/product/add",
					"/api/product/stock",
					"/api/order/seller"
				)
				.hasRole("SELLER")
				.anyRequest().authenticated())
			.addFilterBefore(userAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
			.addFilterBefore(sellerAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

		return http.build();
	}

	@Bean
	PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	@Bean
	CorsConfigurationSource corsConfigurationSource() {
		CorsConfiguration configuration = new CorsConfiguration();
		configuration.setAllowedOrigins(Arrays.stream(allowedOrigins.split(","))
			.map(String::trim)
			.toList());
		configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
		configuration.setAllowedHeaders(List.of("*"));
		configuration.setExposedHeaders(List.of(HttpHeaders.SET_COOKIE));
		configuration.setAllowCredentials(true);

		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
		source.registerCorsConfiguration("/**", configuration);
		return source;
	}
}
