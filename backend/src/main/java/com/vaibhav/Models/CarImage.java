package com.vaibhav.Models;

import jakarta.persistence.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnore;

@Entity
@Data
@Table(name = "car_images")
public class CarImage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String imageName; // File name stored on disk

    @Column(nullable = false)
    private Integer displayOrder; // Order for displaying images (0 = primary/main image)

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "car_id", nullable = false)
    @JsonIgnore // Prevent circular reference in JSON
    private Car car;

    // Default constructor
    public CarImage() {}

    // Constructor with image name and order
    public CarImage(String imageName, Integer displayOrder) {
        this.imageName = imageName;
        this.displayOrder = displayOrder;
    }
}

