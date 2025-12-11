package com.vaibhav.Controllers;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;


import com.vaibhav.Repositorys.CarRepository;
import com.vaibhav.ResponseWrapper.MyResponseWrapper;
import com.vaibhav.Services.CarService;
import com.vaibhav.dto.CarResponseDTO;

@RestController
@CrossOrigin("*")
@RequestMapping("/api/v1/admin")
public class CarController {

    @Autowired
    private CarRepository carRepository;

    @Autowired
    private CarService carService;

    @Autowired
    private MyResponseWrapper myResponseWrapper;

    @GetMapping("/get-all-cars")
    public ResponseEntity<?> getAllCars() {
        List<CarResponseDTO> cars = carRepository.findAll()
                                        .stream()
                                        .map(CarResponseDTO::new)
                                        .toList();
        myResponseWrapper.setMessage("Cars fetched successfully");
        myResponseWrapper.setData(cars);
        return new ResponseEntity<>(myResponseWrapper, HttpStatus.OK);
    }


    // ========== ADD CAR WITH MULTIPLE IMAGES ==========
    @PostMapping("/add-car")
    public ResponseEntity<?> addCar(
            @RequestParam("car") String carObjectStringify,
            @RequestParam("files") MultipartFile[] files) throws IOException {
        return carService.addCar(carObjectStringify, files);
    }

    // GET car by id
    @GetMapping("/get-car/{id}")
    public ResponseEntity<?> getCarById(@PathVariable("id") long id) {
        return carService.getCarById(id);
    }
    
    @GetMapping("/filter-cars")
    public ResponseEntity<?> filterCars(
            @RequestParam(required = false) Long brandId,
            @RequestParam(required = false) Long styleId,
            @RequestParam(required = false) String modelName,
            @RequestParam(required = false) String sortDirection,
            @RequestParam(required = false) Integer minYear,
            @RequestParam(required = false) Integer maxYear
    ) {
        return carService.filterCars(brandId, styleId, modelName, sortDirection, minYear, maxYear);
    }

    // ========== UPDATE CAR WITH MULTIPLE IMAGES ==========
    @PutMapping("/update-car/{id}")
    public ResponseEntity<?> updateCar(
            @PathVariable("id") long id,
            @RequestParam("car") String carObjectStringify,
            @RequestParam(value = "files", required = false) MultipartFile[] files
    ) throws IOException {
        return carService.updateCar(id, carObjectStringify, files);
    }

    // DELETE car (and image)
    @DeleteMapping("/delete-car/{id}")
    public ResponseEntity<?> deleteCar(@PathVariable("id") long id) {
        return carService.deleteCar(id);
    }

    // UPDATE car soldout status
    @PutMapping("/update-car-soldout/{id}")
    public ResponseEntity<?> updateCarSoldout(
            @PathVariable("id") long id,
            @RequestBody Map<String, Boolean> request) {
        boolean soldout = request.getOrDefault("soldout", false);
        return carService.updateCarSoldout(id, soldout);
    }

}
