package edu.metrostate.bulletin;

import edu.metrostate.bulletin.model.Category;
import jakarta.servlet.http.HttpSession;
import org.hibernate.Session;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.boot.autoconfigure.domain.EntityScan;

import java.security.Principal;
import java.time.LocalDate;
import java.time.ZoneId;

@SpringBootApplication
@Controller // Add @Controller to make this class handle web requests
@EnableJpaRepositories(basePackages = "edu.metrostate.bulletin.repo")
@EntityScan(basePackages = "edu.metrostate.bulletin.model")
public class BulletinApplication {

	public static void main(String[] args) {
		System.out.println(LocalDate.now());
		SpringApplication.run(BulletinApplication.class, args);
	}

	@RequestMapping({ "/", "metrocb" }) // Map the root URL ("/") to the index() method
	public String index(Principal principal) {
		return "redirect:/home";
	}

	// @RequestMapping("/ishita") // Map the root URL ("/") to the index() method
	// public String ishita() {
	// return "index.html"; // Return the name of your HTML file
	// // (index.html)
	// }
	@GetMapping({ "/content" }) // Map the root URL ("/") to the index() method
	public String content() {
		return "user/content.html";
	}

	@GetMapping({ "/content/update" }) // Map the root URL ("/") to the index() method
	public String contentUpdate() {
		return "/cc/edit-content.html";
	}

	@GetMapping({ "/create" }) // Map the root URL ("/") to the index() method
	public String create() {
		return "cc/contentcreate.html";
	}

	@GetMapping("/home")
	public String home(Authentication authentication) {
		if (authentication != null) { // If logged in
			boolean isUser = authentication.getAuthorities().stream()
					.anyMatch(auth -> auth.getAuthority().equals("ROLE_USER"));
			boolean isCC = authentication.getAuthorities().stream()
					.anyMatch(auth -> auth.getAuthority().equals("ROLE_CONTENT_CREATOR"));
			boolean isAdmin = authentication.getAuthorities().stream()
					.anyMatch(auth -> auth.getAuthority().equals("ROLE_ADMIN"));

			if (isAdmin) {
				return "redirect:/admin/home";
			} else if (isCC) {
				return "redirect:/cc/home";
			} else if (isUser) {
				return "redirect:/user/home";
			} else {
				return "redirect:/g/login.html"; // fallback if for some reason role not found
			}
		}
		return "/g/home.html"; // Unauthenticated users will see the regular home page (public content)
	}

	@GetMapping("/cc/home")
	public String ccHome() {
		return "/cc/cchome.html";
	}

	@GetMapping("/user/home")
	public String userHome() {
		return "/user/userhome.html";
	}

	@GetMapping("/admin/home")
	public String adminHome() {
		return "/admin/adminhome.html";
	}

	@GetMapping("/admin/view")
	public String adminView() {
		return "/admin/admin.html";
	}

	@GetMapping("/signup")
	public String signup() {
		return "/g/signup.html";
	}

	@GetMapping("/help")
	public String help() {
		return "/g/help.html";
	}

	@GetMapping("/user/profile")
	public String profile() {
		return "/user/profile.html";
	}

}
