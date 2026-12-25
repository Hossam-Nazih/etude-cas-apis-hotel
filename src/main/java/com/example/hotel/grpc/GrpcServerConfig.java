package com.example.hotel.grpc;

import com.example.hotel.Reservation;
import com.example.hotel.ReservationService;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import io.grpc.Status;
import io.grpc.stub.StreamObserver;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

@Configuration
@Profile("grpc")
public class GrpcServerConfig {

    static class Impl extends ReservationServiceGrpc.ReservationServiceImplBase {
        private final ReservationService service;
        Impl(ReservationService service) { this.service = service; }

        private static Reservation toEntity(com.example.hotel.grpc.Reservation r) {
            Reservation e = new Reservation(); e.setClientId(r.getClientId()); e.setChambreId(r.getChambreId()); e.setDateDebut(r.getDateDebut()); e.setDateFin(r.getDateFin()); e.setPreferences(r.getPreferences()); return e; }
        private static com.example.hotel.grpc.Reservation toMsg(Reservation e) {
            return com.example.hotel.grpc.Reservation.newBuilder().setId(e.getId()).setClientId(e.getClientId()).setChambreId(e.getChambreId())
                    .setDateDebut(e.getDateDebut()).setDateFin(e.getDateFin()).setPreferences(e.getPreferences() == null ? "" : e.getPreferences()).build(); }

        @Override public void create(com.example.hotel.grpc.Reservation r, StreamObserver<com.example.hotel.grpc.Reservation> o) { o.onNext(toMsg(service.create(toEntity(r)))); o.onCompleted(); }
        @Override public void get(ReservationId id, StreamObserver<com.example.hotel.grpc.Reservation> o) {
            service.get(id.getId()).ifPresentOrElse(e -> { o.onNext(toMsg(e)); o.onCompleted(); }, () -> o.onError(Status.NOT_FOUND.asRuntimeException())); }
        @Override public void update(com.example.hotel.grpc.Reservation r, StreamObserver<com.example.hotel.grpc.Reservation> o) {
            service.update(r.getId(), toEntity(r)).ifPresentOrElse(e -> { o.onNext(toMsg(e)); o.onCompleted(); }, () -> o.onError(Status.NOT_FOUND.asRuntimeException())); }
        @Override public void delete(ReservationId id, StreamObserver<Empty> o) {
            if (service.delete(id.getId())) { o.onNext(Empty.getDefaultInstance()); o.onCompleted(); } else o.onError(Status.NOT_FOUND.asRuntimeException()); }
    }

    @Bean
    CommandLineRunner startGrpc(ReservationService service) {
        return args -> {
            Server server = ServerBuilder.forPort(50051).maxInboundMessageSize(16 * 1024 * 1024).addService(new Impl(service)).build().start();
            Thread t = new Thread(() -> { try { server.awaitTermination(); } catch (InterruptedException ignored) { } }, "grpc-await");
            t.setDaemon(false); t.start();
        };
    }
}
