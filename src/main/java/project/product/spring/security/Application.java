package project.product.spring.security;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

//@SpringBootApplication
public class Application {

	private  static  PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
	public static void main(String[] args) {
		System.out.println(passwordEncoder.encode("123456789"));
		//SpringApplication.run(Application.class, args);
	}

}
