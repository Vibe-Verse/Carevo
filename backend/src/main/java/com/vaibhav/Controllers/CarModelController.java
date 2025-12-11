package com.vaibhav.Controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.vaibhav.Models.CarModel;
import com.vaibhav.Services.CarModelService;

@RestController
@CrossOrigin("*")
@RequestMapping("/api/v1")
public class CarModelController {

    @Autowired
    private CarModelService carModalService;

    // ========== ADD CAR MODEL ==========
    @PostMapping("/admin/add-car-model/{carBrandId}/{styleId}")
    public ResponseEntity<?> addModelForBrand(@RequestBody CarModel carModel, @PathVariable long carBrandId, @PathVariable long styleId) {
        return carModalService.addModelforBrand(carModel, carBrandId, styleId);
    }

    // ========== GET CAR MODELS BY BRAND ID ==========
    @GetMapping("/admin/findCarModelByCarBrandId/{carBrandId}")
    public ResponseEntity<?> getCarModelByCarBrandId(@PathVariable long carBrandId) {
        return carModalService.getCarModelByCarBrandId(carBrandId);
    }

    // ========== GET ALL CAR MODELS ==========
    @GetMapping("/admin/get-all-car-models")
    public ResponseEntity<?> getAllCarModels() {
        return carModalService.getAllModels();
    }

    // ========== GET MODELS BY BRAND AND STYLE ==========
    @GetMapping("/admin/get-models-by-brand-style/{brandId}/{styleId}")
    public ResponseEntity<?> getModelsByBrandAndStyle(
            @PathVariable long brandId,
            @PathVariable long styleId) {
        return carModalService.getModelsByBrandAndStyle(brandId, styleId);
    }

    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
    
}
