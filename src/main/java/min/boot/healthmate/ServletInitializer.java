package min.boot.healthmate;

import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

// WAR 배포 시 외부 Servlet 컨테이너가 애플리케이션을 시작하도록 연결합니다.
public class ServletInitializer extends SpringBootServletInitializer {

    // 외부 Servlet 컨테이너에서 실행할 때 Spring Boot 애플리케이션 클래스를 지정합니다.
    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(HealthmateApplication.class);
    }

}
