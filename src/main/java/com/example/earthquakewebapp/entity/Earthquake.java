package com.example.earthquakewebapp.entity;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "earthquakes")
public class Earthquake extends BaseEntity {

    @Column(nullable = false)
    private double magnitude;

    @Column(length = 32)
    private String magType;

    @Column(nullable = false)
    private String place;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private Instant eventTime;

    @Column(nullable = false)
    private double latitude;

    @Column(nullable = false)
    private double longitude;
}
