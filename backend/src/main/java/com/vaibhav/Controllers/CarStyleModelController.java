package com.vaibhav.Controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.vaibhav.Models.CarStyleModel;
import com.vaibhav.Services.CarStyleModelService;

@RestController
@CrossOrigin("*")
@RequestMapping("/api/v1/admin")
public class CarStyleModelController {

    @Autowired
    private CarStyleModelService carStyleModelService;

    // Add style under brand
    @PostMapping("/add-car-style/{brandId}")
    public ResponseEntity<?> addCarStyle(
            @PathVariable Long brandId,
            @RequestBody CarStyleModel styleModel) {

        return carStyleModelService.addCarStyle(brandId, styleModel);
    }

    // Get styles by brand id
    @GetMapping("/get-styles-by-brand/{brandId}")
    public ResponseEntity<?> getStylesByBrand(@PathVariable Long brandId) {
        return carStyleModelService.getStylesByBrandId(brandId);
    }

    // Get all styles
    @GetMapping("/get-all-styles")
    public ResponseEntity<?> getAllStyles() {
        return carStyleModelService.getAllStyles();
    }
}