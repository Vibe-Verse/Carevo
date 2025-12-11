package com.vaibhav.Services;

import java.util.List;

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
public class CarBrandService {

    @Autowired
    private CarBrandRepository carBrandRepository;

    @Autowired
    private CarStyleRepository carStyleRepository;

    @Autowired
    private MyResponseWrapper myResponseWrapper;

    private ResponseEntity<?> universalResponse(String message, Object data, HttpStatus httpStatus) {
        myResponseWrapper.setMessage(message);
        myResponseWrapper.setData(data);
        return new ResponseEntity<>(myResponseWrapper, httpStatus);
    }

    // Add CarBrand with Body Styles
    public ResponseEntity<?> addCarBrandWithBodyStyles(CarBrand carBrand) {
        try {
            // Validate brand name
            if (carBrand.getBrandName() == null || carBrand.getBrandName().trim().isEmpty()) {
                return universalResponse("Brand name is required", null, HttpStatus.BAD_REQUEST);
            }

            // Create brand first
            CarBrand brand = new CarBrand();
            brand.setBrandName(carBrand.getBrandName().trim());
            
            // Create new styles from style names (if styles are provided)
            if (carBrand.getStyles() != null && !carBrand.getStyles().isEmpty()) {
                List<CarStyleModel> newStyles = carBrand.getStyles().stream()
                    .filter(style -> style != null && style.getStyleName() != null && !style.getStyleName().trim().isEmpty())
                    .map(style -> {
                        CarStyleModel newStyle = new CarStyleModel();
                        newStyle.setStyleName(style.getStyleName().trim());
                        newStyle.setCarBrand(brand);
                        return newStyle;
                    })
                    .toList();
                brand.setStyles(newStyles);
            }

            // Save brand (cascades to styles)
            CarBrand saved = carBrandRepository.save(brand);

            return universalResponse("Brand added with styles", saved, HttpStatus.OK);

        } catch (Exception e) {
            e.printStackTrace();
            return universalResponse("Failed to add brand. Error: " + e.getMessage(),
                                     null,
                                     HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Fetch all car brands
    public ResponseEntity<?> getAllCarBrands() {
        try {
            List<CarBrand> allBrands = carBrandRepository.findAll();
            if (allBrands.isEmpty()) {
                return universalResponse("No car brands found", null, HttpStatus.NOT_FOUND);
            }
            return universalResponse("Car brands fetched successfully", allBrands, HttpStatus.OK);

        } catch (Exception e) {
            e.printStackTrace();
            return universalResponse("Error fetching brands", null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
