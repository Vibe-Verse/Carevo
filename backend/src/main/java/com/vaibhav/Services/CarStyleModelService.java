package com.vaibhav.Services;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.vaibhav.Models.CarBrand;
import com.vaibhav.Models.CarStyleModel;
import com.vaibhav.Repositorys.CarBrandRepository;
import com.vaibhav.Repositorys.CarStyleRepository;
import com.vaibhav.ResponseWrapper.MyResponseWrapper;

@Service
public class CarStyleModelService {

    @Autowired
    private CarStyleRepository carStyleRepository;

    @Autowired
    private CarBrandRepository carBrandRepository;

    @Autowired
    private MyResponseWrapper myResponseWrapper;

    private ResponseEntity<?> universalResponse(String message, Object data, HttpStatus status) {
        myResponseWrapper.setMessage(message);
        myResponseWrapper.setData(data);
        return new ResponseEntity<>(myResponseWrapper, status);
    }

    // Add new style under a brand
    public ResponseEntity<?> addCarStyle(Long brandId, CarStyleModel styleModel) {

        Optional<CarBrand> brand = carBrandRepository.findById(brandId);

        if (brand.isEmpty()) {
            return universalResponse("Invalid Brand ID", null, HttpStatus.NOT_FOUND);
        }

        // Prevent duplicate style under same brand
        boolean exists = carStyleRepository
                .existsByStyleNameAndCarBrand_Id(styleModel.getStyleName(), brandId);

        if (exists) {
            return universalResponse("Style already exists for this brand", null, HttpStatus.BAD_REQUEST);
        }

        styleModel.setCarBrand(brand.get());
        CarStyleModel savedStyle = carStyleRepository.save(styleModel);

        return universalResponse("Car Style Added Successfully", savedStyle, HttpStatus.OK);
    }

    // Get styles under specific brand
    public ResponseEntity<?> getStylesByBrandId(Long brandId) {
        List<CarStyleModel> styles = carStyleRepository.findByCarBrand_Id(brandId);

        if (styles.isEmpty()) {
            return universalResponse("No styles found for this brand", null, HttpStatus.NOT_FOUND);
        }
        return universalResponse("Car Styles Found", styles, HttpStatus.OK);
    }

    // Get all styles
    public ResponseEntity<?> getAllStyles() {
        List<CarStyleModel> styles = carStyleRepository.findAll();

        if (styles.isEmpty()) {
            return universalResponse("No Car Styles Found", null, HttpStatus.NOT_FOUND);
        }
        return universalResponse("All Car Styles", styles, HttpStatus.OK);
    }
}
