package hr.algebra.issfinal.grpc;

import hr.algebra.issfinal.grpc.weather.WeatherGrpcServiceImpl;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "grpc.server.enabled", havingValue = "true", matchIfMissing = true)
public class GrpcServerLifecycle {

    private final WeatherGrpcServiceImpl weatherGrpcService;
    private final int port;
    private Server server;

    public GrpcServerLifecycle(WeatherGrpcServiceImpl weatherGrpcService,
                               @Value("${grpc.server.port:9090}") int port) {
        this.weatherGrpcService = weatherGrpcService;
        this.port = port;
    }

    @PostConstruct
    public void start() throws Exception {
        server = ServerBuilder.forPort(port)
                .addService(weatherGrpcService)
                .build()
                .start();
    }

    @PreDestroy
    public void stop() {
        if (server != null) {
            server.shutdown();
        }
    }
}