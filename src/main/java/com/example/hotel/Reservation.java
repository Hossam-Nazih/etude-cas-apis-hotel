package com.example.hotel;

import jakarta.persistence.*;

// Réservation : client, chambre, dates, préférences (1 KB / 10 KB / 100 KB selon le scénario)
@Entity
@Table(name = "reservation")
public class Reservation {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long clientId;
    private Long chambreId;
    private String dateDebut;
    private String dateFin;
    @Column(columnDefinition = "text")
    private String preferences;

    public Long getId() { return id; } public void setId(Long id) { this.id = id; }
    public Long getClientId() { return clientId; } public void setClientId(Long v) { this.clientId = v; }
    public Long getChambreId() { return chambreId; } public void setChambreId(Long v) { this.chambreId = v; }
    public String getDateDebut() { return dateDebut; } public void setDateDebut(String v) { this.dateDebut = v; }
    public String getDateFin() { return dateFin; } public void setDateFin(String v) { this.dateFin = v; }
    public String getPreferences() { return preferences; } public void setPreferences(String v) { this.preferences = v; }
}
