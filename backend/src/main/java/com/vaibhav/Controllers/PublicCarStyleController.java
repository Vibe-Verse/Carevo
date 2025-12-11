package com.vaibhav.Controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.vaibhav.Services.CarStyleModelService;

@RestController
@CrossOrigin("*")
@RequestMapping("/api/v1/get")
public class PublicCarStyleController {

    @Autowired
    private CarStyleModelService carStyleModelService;

    // Public endpoint for getting styles by brand id
    @GetMapping("/styles-by-brand/{brandId}")
    public ResponseEntity<?> getStylesByBrandPublic(@PathVariable Long brandId) {
        return carStyleModelService.getStylesByBrandId(brandId);
    }
}

