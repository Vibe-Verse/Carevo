package com.vaibhav.Repositorys;

import com.vaibhav.Models.CarImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CarImageRepository extends JpaRepository<CarImage, Long> {
    // Find all images for a specific car, ordered by display order
    List<CarImage> findByCarIdOrderByDisplayOrderAsc(Long carId);
    
    // Delete all images for a specific car
    void deleteByCarId(Long carId);
}

