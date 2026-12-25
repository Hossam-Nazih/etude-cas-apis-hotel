package com.example.hotel;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

// Même logique métier et mêmes requêtes SQL pour les 4 technologies (équité de la comparaison)
@Service
public class ReservationService {
    private final ReservationRepository repo;
    public ReservationService(ReservationRepository repo) { this.repo = repo; }

    @Transactional public Reservation create(Reservation r) { r.setId(null); return repo.save(r); }
    @Transactional(readOnly = true) public Optional<Reservation> get(Long id) { return repo.findById(id); }
    @Transactional public Optional<Reservation> update(Long id, Reservation r) {
        return repo.findById(id).map(e -> { e.setClientId(r.getClientId()); e.setChambreId(r.getChambreId()); e.setDateDebut(r.getDateDebut()); e.setDateFin(r.getDateFin()); e.setPreferences(r.getPreferences()); return repo.save(e); });
    }
    @Transactional public boolean delete(Long id) { if (!repo.existsById(id)) return false; repo.deleteById(id); return true; }
}
