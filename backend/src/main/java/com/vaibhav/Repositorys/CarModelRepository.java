package com.vaibhav.Repositorys;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vaibhav.Models.CarModel;

@Repository
public interface CarModelRepository extends JpaRepository<CarModel, Long> {

    // Get models by Brand
    List<CarModel> findByCarBrand_Id(long carBrandId);

    // Get models by Style
    List<CarModel> findByCarStyleModel_Id(long styleId);

    // Get models by Brand AND Style
    List<CarModel> findByCarBrand_IdAndCarStyleModel_Id(long brandId, long styleId);

}
