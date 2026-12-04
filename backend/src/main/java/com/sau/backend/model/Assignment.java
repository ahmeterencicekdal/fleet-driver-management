package com.sau.backend.model;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.io.Serializable;

@Data
@Entity
@Table(name = "assignments")
public class Assignment implements Serializable{
    private static final long serialVersionUID = 1L;
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "assignment_seq")
    @SequenceGenerator(name = "assignment_seq", sequenceName = "assignments_id_seq", allocationSize = 1)
    private Integer id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "driver_id")
    private Driver driver;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "vehicle_id")
    private Vehicle vehicle;

    private LocalDate assignedDate;
    private LocalDate returnDate;
}