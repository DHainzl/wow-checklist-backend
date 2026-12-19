package at.dhainzl.spring.wowchecklistbackend;

import at.dhainzl.spring.wowchecklistbackend.configuration.CustomLogoutSuccessHandler;
import at.dhainzl.spring.wowchecklistbackend.configuration.CustomSuccessHandler;
import jakarta.servlet.DispatcherType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

@SpringBootApplication
public class WowChecklistBackendApplication {
	@Autowired
	private CustomSuccessHandler customSuccessHandler;

	@Autowired
	private CustomLogoutSuccessHandler customLogoutHandler;

	private static final String[] UNSECURED_URLS = {
			"/",
			"/login**",
			"/logout**",
			"/redirect**",
			"/healthz/**"
	};

	@Bean
	public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
		return http
			.cors(Customizer.withDefaults())
			.csrf(csrf -> csrf.disable())
			.authorizeHttpRequests(requests -> requests
				// Otherwise errors on public URLs redirect to the login instead of being shown
				.dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
				.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
				.requestMatchers(UNSECURED_URLS).permitAll()
				.anyRequest().authenticated())
			.oauth2Login(login -> login.successHandler(customSuccessHandler))
			.logout(logout -> logout.logoutSuccessHandler(customLogoutHandler))
			.build();
	}

	public static void main(String[] args) {
		SpringApplication.run(WowChecklistBackendApplication.class, args);
	}
}
