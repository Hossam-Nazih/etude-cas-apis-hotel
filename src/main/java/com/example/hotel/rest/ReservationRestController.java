package com.example.hotel.rest;

import com.example.hotel.Reservation;
import com.example.hotel.ReservationService;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@Profile("rest")
@RequestMapping("/api/reservations")
public class ReservationRestController {
    private final ReservationService service;
    public ReservationRestController(ReservationService service) { this.service = service; }

    @PostMapping @ResponseStatus(HttpStatus.CREATED) public Reservation create(@RequestBody Reservation r) { return service.create(r); }
    @GetMapping("/{id}") public ResponseEntity<Reservation> get(@PathVariable Long id) { return service.get(id).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build()); }
    @PutMapping("/{id}") public ResponseEntity<Reservation> update(@PathVariable Long id, @RequestBody Reservation r) { return service.update(id, r).map(ResponseEntity::ok).orElse(ResponseEntity.notFound().build()); }
    @DeleteMapping("/{id}") public ResponseEntity<Void> delete(@PathVariable Long id) { return service.delete(id) ? ResponseEntity.noContent().build() : ResponseEntity.notFound().build(); }
}
