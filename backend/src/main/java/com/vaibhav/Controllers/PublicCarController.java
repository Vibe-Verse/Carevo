package com.vaibhav.Controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.vaibhav.Models.Car;
import com.vaibhav.Repositorys.CarRepository;
import com.vaibhav.ResponseWrapper.MyResponseWrapper;
import com.vaibhav.dto.CarResponseDTO;
import com.vaibhav.Services.CarService;

@RestController
@CrossOrigin("*")
@RequestMapping("/api/v1")
public class PublicCarController {

    @Autowired
    private CarRepository carRepository;

    @Autowired
    private CarService carService;

    @Autowired
    private MyResponseWrapper myResponseWrapper;

    @GetMapping("/get-all-cars")
    public ResponseEntity<?> getAllCarsPublic() {
        List<CarResponseDTO> cars = carRepository.findAll()
                                        .stream()
                                        .map(CarResponseDTO::new)
                                        .toList();
        myResponseWrapper.setMessage("Cars fetched successfully");
        myResponseWrapper.setData(cars);
        return new ResponseEntity<>(myResponseWrapper, HttpStatus.OK);
    }

    @GetMapping("/get-car/{id}")
    public ResponseEntity<?> getCarPublic(@PathVariable("id") long id) {
        return carRepository.findById(id)
                .map(car -> {
                    CarResponseDTO carDTO = new CarResponseDTO(car);
                    myResponseWrapper.setMessage("Following Car Found");
                    myResponseWrapper.setData(carDTO);
                    return new ResponseEntity<>(myResponseWrapper, HttpStatus.OK);
                })
                .orElseGet(() -> {
                    myResponseWrapper.setMessage("Car Not Found!");
                    myResponseWrapper.setData(null);
                    return new ResponseEntity<>(myResponseWrapper, HttpStatus.NOT_FOUND);
                });
    }

    // Public filter/search endpoint for browsing inventory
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
}

