package com.mario.main.model;

import jakarta.persistence.*;

@Entity
@Table(name = "hotels")
public class Hotel {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String location;
    private String imageUrl;

    private double acSinglePrice;
    private double acDoublePrice;
    private double nonAcSinglePrice;
    private double nonAcDoublePrice;

    @Column(columnDefinition = "TEXT")
    private String description;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "destination_id")
    private Destination destination;

    public Hotel() {}

    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getLocation() { return location; }
    public void setLocation(String location) { this.location = location; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

    public double getAcSinglePrice() { return acSinglePrice; }
    public void setAcSinglePrice(double acSinglePrice) { this.acSinglePrice = acSinglePrice; }

    public double getAcDoublePrice() { return acDoublePrice; }
    public void setAcDoublePrice(double acDoublePrice) { this.acDoublePrice = acDoublePrice; }

    public double getNonAcSinglePrice() { return nonAcSinglePrice; }
    public void setNonAcSinglePrice(double nonAcSinglePrice) { this.nonAcSinglePrice = nonAcSinglePrice; }

    public double getNonAcDoublePrice() { return nonAcDoublePrice; }
    public void setNonAcDoublePrice(double nonAcDoublePrice) { this.nonAcDoublePrice = nonAcDoublePrice; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Destination getDestination() { return destination; }
    public void setDestination(Destination destination) { this.destination = destination; }
}