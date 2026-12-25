package com.example.hotel.soap;

import jakarta.xml.bind.annotation.*;

// Classes JAXB correspondant au schéma reservations.xsd
public class Messages {
    public static final String NS = "http://hotel.example.com/reservations";

    @XmlAccessorType(XmlAccessType.FIELD) @XmlType(name = "reservation", namespace = NS, propOrder = {"id", "clientId", "chambreId", "dateDebut", "dateFin", "preferences"})
    public static class Res { public Long id; public long clientId; public long chambreId; public String dateDebut; public String dateFin; public String preferences; }

    @XmlRootElement(name = "createReservationRequest", namespace = NS) @XmlAccessorType(XmlAccessType.FIELD) @XmlType(name = "", namespace = NS)
    public static class CreateReq { @XmlElement(namespace = NS) public Res reservation; }
    @XmlRootElement(name = "createReservationResponse", namespace = NS) @XmlAccessorType(XmlAccessType.FIELD) @XmlType(name = "", namespace = NS)
    public static class CreateResp { @XmlElement(namespace = NS) public Res reservation; }

    @XmlRootElement(name = "getReservationRequest", namespace = NS) @XmlAccessorType(XmlAccessType.FIELD) @XmlType(name = "", namespace = NS)
    public static class GetReq { @XmlElement(namespace = NS) public long id; }
    @XmlRootElement(name = "getReservationResponse", namespace = NS) @XmlAccessorType(XmlAccessType.FIELD) @XmlType(name = "", namespace = NS)
    public static class GetResp { @XmlElement(namespace = NS) public Res reservation; }

    @XmlRootElement(name = "updateReservationRequest", namespace = NS) @XmlAccessorType(XmlAccessType.FIELD) @XmlType(name = "", namespace = NS)
    public static class UpdateReq { @XmlElement(namespace = NS) public long id; @XmlElement(namespace = NS) public Res reservation; }
    @XmlRootElement(name = "updateReservationResponse", namespace = NS) @XmlAccessorType(XmlAccessType.FIELD) @XmlType(name = "", namespace = NS)
    public static class UpdateResp { @XmlElement(namespace = NS) public Res reservation; }

    @XmlRootElement(name = "deleteReservationRequest", namespace = NS) @XmlAccessorType(XmlAccessType.FIELD) @XmlType(name = "", namespace = NS)
    public static class DeleteReq { @XmlElement(namespace = NS) public long id; }
    @XmlRootElement(name = "deleteReservationResponse", namespace = NS) @XmlAccessorType(XmlAccessType.FIELD) @XmlType(name = "", namespace = NS)
    public static class DeleteResp { @XmlElement(namespace = NS) public boolean deleted; }
}
