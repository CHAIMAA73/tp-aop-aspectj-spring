package ma.enset.springaop;

import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.EnableAspectJAutoProxy;

@Configuration
@ComponentScan("ma.enset.springaop")
@EnableAspectJAutoProxy
public class AppConfig {
}