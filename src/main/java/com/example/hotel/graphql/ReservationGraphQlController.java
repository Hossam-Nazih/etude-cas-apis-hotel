package com.example.hotel.graphql;

import com.example.hotel.Reservation;
import com.example.hotel.ReservationService;
import org.springframework.context.annotation.Profile;
import org.springframework.graphql.data.method.annotation.Argument;
import org.springframework.graphql.data.method.annotation.MutationMapping;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.stereotype.Controller;

import java.util.Map;

@Controller
@Profile("graphql")
public class ReservationGraphQlController {
    private final ReservationService service;
    public ReservationGraphQlController(ReservationService service) { this.service = service; }

    private static Reservation from(Map<String, Object> in) {
        Reservation r = new Reservation();
        r.setClientId(Long.valueOf(String.valueOf(in.get("clientId")))); r.setChambreId(Long.valueOf(String.valueOf(in.get("chambreId"))));
        r.setDateDebut((String) in.get("dateDebut")); r.setDateFin((String) in.get("dateFin")); r.setPreferences((String) in.get("preferences"));
        return r;
    }
    @QueryMapping public Reservation reservation(@Argument Long id) { return service.get(id).orElse(null); }
    @MutationMapping public Reservation createReservation(@Argument Map<String, Object> input) { return service.create(from(input)); }
    @MutationMapping public Reservation updateReservation(@Argument Long id, @Argument Map<String, Object> input) { return service.update(id, from(input)).orElse(null); }
    @MutationMapping public boolean deleteReservation(@Argument Long id) { return service.delete(id); }
}
