package fact.it.apigateway;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.context.ApplicationContext;

@SpringBootTest
class ApiGatewayApplicationIT {

    @Test
    void application_starts_gatewayIsActive(@Autowired ApplicationContext context) {
        assertThat(context.getBeansOfType(RouteLocator.class)).isNotEmpty();
    }
}
