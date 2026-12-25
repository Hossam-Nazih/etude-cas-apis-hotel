package com.example.hotel.soap;

import com.example.hotel.Reservation;
import com.example.hotel.ReservationService;
import org.springframework.context.annotation.Profile;
import org.springframework.ws.server.endpoint.annotation.Endpoint;
import org.springframework.ws.server.endpoint.annotation.PayloadRoot;
import org.springframework.ws.server.endpoint.annotation.RequestPayload;
import org.springframework.ws.server.endpoint.annotation.ResponsePayload;

@Endpoint
@Profile("soap")
public class ReservationEndpoint {
    private final ReservationService service;
    public ReservationEndpoint(ReservationService service) { this.service = service; }

    private static Reservation toEntity(Messages.Res r) {
        Reservation e = new Reservation(); e.setClientId(r.clientId); e.setChambreId(r.chambreId); e.setDateDebut(r.dateDebut); e.setDateFin(r.dateFin); e.setPreferences(r.preferences); return e; }
    private static Messages.Res toDto(Reservation e) {
        Messages.Res r = new Messages.Res(); r.id = e.getId(); r.clientId = e.getClientId(); r.chambreId = e.getChambreId(); r.dateDebut = e.getDateDebut(); r.dateFin = e.getDateFin(); r.preferences = e.getPreferences(); return r; }

    @PayloadRoot(namespace = Messages.NS, localPart = "createReservationRequest") @ResponsePayload
    public Messages.CreateResp create(@RequestPayload Messages.CreateReq q) { Messages.CreateResp p = new Messages.CreateResp(); p.reservation = toDto(service.create(toEntity(q.reservation))); return p; }

    @PayloadRoot(namespace = Messages.NS, localPart = "getReservationRequest") @ResponsePayload
    public Messages.GetResp get(@RequestPayload Messages.GetReq q) { Messages.GetResp p = new Messages.GetResp(); p.reservation = service.get(q.id).map(ReservationEndpoint::toDto).orElse(null); return p; }

    @PayloadRoot(namespace = Messages.NS, localPart = "updateReservationRequest") @ResponsePayload
    public Messages.UpdateResp update(@RequestPayload Messages.UpdateReq q) { Messages.UpdateResp p = new Messages.UpdateResp(); p.reservation = service.update(q.id, toEntity(q.reservation)).map(ReservationEndpoint::toDto).orElse(null); return p; }

    @PayloadRoot(namespace = Messages.NS, localPart = "deleteReservationRequest") @ResponsePayload
    public Messages.DeleteResp delete(@RequestPayload Messages.DeleteReq q) { Messages.DeleteResp p = new Messages.DeleteResp(); p.deleted = service.delete(q.id); return p; }
}
