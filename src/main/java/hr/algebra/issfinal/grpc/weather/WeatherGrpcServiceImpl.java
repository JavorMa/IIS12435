package hr.algebra.issfinal.grpc.weather;

import hr.algebra.issfinal.weather.WeatherLocation;
import hr.algebra.issfinal.weather.WeatherService;
import io.grpc.stub.StreamObserver;
import org.springframework.stereotype.Service;

@Service
public class WeatherGrpcServiceImpl extends WeatherServiceGrpc.WeatherServiceImplBase {

    private final WeatherService weatherService;

    public WeatherGrpcServiceImpl(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @Override
    public void getTemperature(WeatherRequest request, StreamObserver<WeatherResponse> responseObserver) {
        WeatherResponse.Builder responseBuilder = WeatherResponse.newBuilder();
        for (WeatherLocation location : weatherService.searchTemperature(request.getCityQuery())) {
            responseBuilder.addReadings(WeatherReading.newBuilder()
                    .setCity(location.city())
                    .setTemperature(location.temperature())
                    .setDescription(location.description())
                    .build());
        }
        responseObserver.onNext(responseBuilder.build());
        responseObserver.onCompleted();
    }
}