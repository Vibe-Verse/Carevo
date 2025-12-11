package com.vaibhav.Controllers;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.vaibhav.Models.CarBrand;
import com.vaibhav.Services.CarBrandService;

@RestController
@CrossOrigin("*")
@RequestMapping("/api/v1")
public class CarBrandController {

    @Autowired
    CarBrandService carbrandService;

    // Accept a real CarBrand payload so JSON binds cleanly
    @PostMapping("/admin/add-car-brand")
    public ResponseEntity<?> addCarBrand(@RequestBody CarBrand request) {
        return carbrandService.addCarBrandWithBodyStyles(request);
    }

    @GetMapping("/admin/get-all-car-brand")
    public ResponseEntity<?> getAllCarBrands() {
        return carbrandService.getAllCarBrands();
    }

    // Public endpoint for getting all car brands (for user interface)
    @GetMapping("/get/all-car-brands")
    public ResponseEntity<?> getAllCarBrandsPublic() {
        return carbrandService.getAllCarBrands();
    }

}
