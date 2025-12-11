package com.vaibhav.Services;

import java.io.IOException;
import java.nio.file.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vaibhav.Models.Car;
import com.vaibhav.Models.CarImage;
import com.vaibhav.Models.CarModel;
import com.vaibhav.Repositorys.CarImageRepository;
import com.vaibhav.Repositorys.CarModelRepository;
import com.vaibhav.Repositorys.CarRepository;
import com.vaibhav.ResponseWrapper.MyResponseWrapper;
import com.vaibhav.dto.CarResponseDTO;

import java.util.List;
import java.util.ArrayList;
import java.util.Optional;

@Service
public class CarService {

    @Autowired
    CarRepository carRepository;

    @Autowired
    CarModelRepository carModelRepository;

    @Autowired
    CarImageRepository carImageRepository;

    @Autowired
    MyResponseWrapper myResponseWrapper;

    private static final String UPLOAD_DIR =
            System.getProperty("user.dir") + "/uploads/images";

    private ResponseEntity<?> universalResponse(String message, Object data, HttpStatus status) {
        myResponseWrapper.setMessage(message);
        myResponseWrapper.setData(data);
        return new ResponseEntity<>(myResponseWrapper, status);
    }

    // ========== ADD CAR WITH MULTIPLE IMAGES ==========
    public ResponseEntity<?> addCar(String carObjectStringify, MultipartFile[] files) throws IOException {

        // Validate at least one image is provided
        if (files == null || files.length == 0 || files[0].isEmpty()) {
            return universalResponse("At least one image is required!", null, HttpStatus.BAD_REQUEST);
        }

        ObjectMapper objectMapper = new ObjectMapper();
        Car car = objectMapper.readValue(carObjectStringify, Car.class);

        // Validate Car Model
        long carModelId = car.getCarModel().getId();
        Optional<CarModel> model = carModelRepository.findById(carModelId);

        if (model.isEmpty()) {
            return universalResponse("Invalid Car Model ID!", null, HttpStatus.BAD_REQUEST);
        }

        car.setCarModel(model.get());

        // Create folder if not exists
        Path folderPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(folderPath)) {
            Files.createDirectories(folderPath);
        }

        // Save all images
        List<CarImage> carImages = new ArrayList<>();
        String primaryImageName = null;

        for (int i = 0; i < files.length; i++) {
            MultipartFile file = files[i];
            if (file.isEmpty()) continue;

            // Generate unique filename
            String fileName = System.currentTimeMillis() + "_" + i + "_" + file.getOriginalFilename();
            Path imagePath = folderPath.resolve(fileName);

            try {
                Files.write(imagePath, file.getBytes());
            } catch (IOException e) {
                return universalResponse("Error saving image: " + file.getOriginalFilename(), null, HttpStatus.INTERNAL_SERVER_ERROR);
            }

            // First image is primary (for backward compatibility)
            if (i == 0) {
                primaryImageName = fileName;
                car.setImageName(fileName);
            }

            // Create CarImage entity
            CarImage carImage = new CarImage(fileName, i);
            carImage.setCar(car);
            carImages.add(carImage);
        }

        // Set images list
        car.setImages(carImages);

        // Save car (cascade will save images)
        Car savedCar = carRepository.save(car);
        return universalResponse("Car Added Successfully with " + carImages.size() + " image(s)!", savedCar, HttpStatus.CREATED);
    }

	    // ---------------- GET CAR BY ID ----------------
	    public ResponseEntity<?> getCarById(long carId) {
	
	        Optional<Car> car = carRepository.findById(carId);
	
	        if (car.isEmpty()) {
	            return universalResponse("Car Not Found!", null, HttpStatus.NOT_FOUND);
	        }
	
        return universalResponse("Following Car Found", car.get(), HttpStatus.OK);
    }
	    
	    public ResponseEntity<?> filterCars(
	            Long brandId,
	            Long styleId,
	            String modelName,
	            String sortDirection,
	            Integer minYear,
	            Integer maxYear) {

	        List<Car> cars = carRepository.findAll();

	        // ⭐ Filter by Brand
	        if (brandId != null) {
	            cars = cars.stream()
	                    .filter(c -> c.getCarModel().getCarBrand().getId() == brandId)
	                    .toList();
	        }

	        // ⭐ Filter by Body Style
	        if (styleId != null) {
	            cars = cars.stream()
	                    .filter(c -> c.getCarModel().getCarStyleModel().getId() == styleId)
	                    .toList();
	        }

	        // ⭐ Filter by Model Name
	        if (modelName != null && !modelName.isBlank()) {
	            String lowercase = modelName.toLowerCase();
	            cars = cars.stream()
	                    .filter(c -> c.getCarModel().getModelName().toLowerCase().contains(lowercase))
	                    .toList();
	        }

	        // ⭐ Filter by Year Range
	        if (minYear != null) {
	            cars = cars.stream()
	                    .filter(c -> c.getYear() >= minYear)
	                    .toList();
	        }

	        if (maxYear != null) {
	            cars = cars.stream()
	                    .filter(c -> c.getYear() <= maxYear)
	                    .toList();
	        }

	        // ⭐ Sorting (by price)
	        if ("asc".equalsIgnoreCase(sortDirection)) {
	            cars = cars.stream()
	                    .sorted((a, b) -> Integer.compare(a.getPrice(), b.getPrice()))
	                    .toList();
	        } else if ("desc".equalsIgnoreCase(sortDirection)) {
	            cars = cars.stream()
	                    .sorted((a, b) -> Integer.compare(b.getPrice(), a.getPrice()))
	                    .toList();
	        }

	        // Convert to CarResponseDTO
	        List<CarResponseDTO> carDTOs = cars.stream()
	                .map(CarResponseDTO::new)
	                .toList();

        return universalResponse("Cars filtered successfully", carDTOs, HttpStatus.OK);
    }

    // ========== UPDATE CAR WITH MULTIPLE IMAGES ==========
    public ResponseEntity<?> updateCar(long carId, String carObjectStringify, MultipartFile[] files) throws IOException {
        Optional<Car> existingOpt = carRepository.findById(carId);
        if (existingOpt.isEmpty()) {
            return universalResponse("Car Not Found!", null, HttpStatus.NOT_FOUND);
        }

        ObjectMapper objectMapper = new ObjectMapper();
        Car incoming = objectMapper.readValue(carObjectStringify, Car.class);

        // Validate Car Model
        long carModelId = incoming.getCarModel().getId();
        Optional<CarModel> model = carModelRepository.findById(carModelId);
        if (model.isEmpty()) {
            return universalResponse("Invalid Car Model ID!", null, HttpStatus.BAD_REQUEST);
        }

        Car existing = existingOpt.get();

        existing.setCarModel(model.get());
        existing.setYear(incoming.getYear());
        existing.setColor(incoming.getColor());
        existing.setMileage(incoming.getMileage());
        existing.setFuelType(incoming.getFuelType());
        existing.setPrice(incoming.getPrice());

        // Handle multiple images update if provided
        if (files != null && files.length > 0 && !files[0].isEmpty()) {
            Path folderPath = Paths.get(UPLOAD_DIR);
            if (!Files.exists(folderPath)) {
                Files.createDirectories(folderPath);
            }

            // Delete old images (both from database and filesystem)
            List<CarImage> oldImages = existing.getImages();
            if (oldImages != null && !oldImages.isEmpty()) {
                for (CarImage oldImg : oldImages) {
                    if (oldImg.getImageName() != null) {
                        Path oldImagePath = folderPath.resolve(oldImg.getImageName());
                        try { Files.deleteIfExists(oldImagePath); } catch (Exception ignored) {}
                    }
                }
                // Clear existing images list
                existing.getImages().clear();
            }

            // Delete old primary image file if exists (for backward compatibility)
            if (existing.getImageName() != null) {
                Path oldImage = folderPath.resolve(existing.getImageName());
                try { Files.deleteIfExists(oldImage); } catch (Exception ignored) {}
            }

            // Save new images
            List<CarImage> newImages = new ArrayList<>();
            String primaryImageName = null;

            for (int i = 0; i < files.length; i++) {
                MultipartFile file = files[i];
                if (file.isEmpty()) continue;

                // Generate unique filename
                String fileName = System.currentTimeMillis() + "_" + i + "_" + file.getOriginalFilename();
                Path imagePath = folderPath.resolve(fileName);

                try {
                    Files.write(imagePath, file.getBytes());
                } catch (IOException e) {
                    return universalResponse("Error saving image: " + file.getOriginalFilename(), null, HttpStatus.INTERNAL_SERVER_ERROR);
                }

                // First image is primary (for backward compatibility)
                if (i == 0) {
                    primaryImageName = fileName;
                    existing.setImageName(fileName);
                }

                // Create CarImage entity
                CarImage carImage = new CarImage(fileName, i);
                carImage.setCar(existing);
                newImages.add(carImage);
            }

            // Set new images list
            existing.setImages(newImages);
        }

        Car saved = carRepository.save(existing);
        return universalResponse("Car Updated Successfully!", saved, HttpStatus.OK);
    }

    // ---------------- DELETE CAR ----------------
    public ResponseEntity<?> deleteCar(long carId) {
        Optional<Car> existingOpt = carRepository.findById(carId);
        if (existingOpt.isEmpty()) {
            return universalResponse("Car Not Found!", null, HttpStatus.NOT_FOUND);
        }

        Car existing = existingOpt.get();
        // Attempt to delete image file
        try {
            if (existing.getImageName() != null) {
                Path folderPath = Paths.get(UPLOAD_DIR);
                Path oldImage = folderPath.resolve(existing.getImageName());
                Files.deleteIfExists(oldImage);
            }
        } catch (Exception ignored) {}

        carRepository.deleteById(carId);
        return universalResponse("Car Deleted Successfully!", null, HttpStatus.OK);
    }

    // ---------------- UPDATE CAR SOLDOUT STATUS ----------------
    public ResponseEntity<?> updateCarSoldout(long carId, boolean soldout) {
        Optional<Car> existingOpt = carRepository.findById(carId);
        if (existingOpt.isEmpty()) {
            return universalResponse("Car Not Found!", null, HttpStatus.NOT_FOUND);
        }

        Car existing = existingOpt.get();
        existing.setSoldout(soldout);
        Car saved = carRepository.save(existing);
        
        String message = soldout ? "Car marked as sold out!" : "Car marked as available!";
        return universalResponse(message, saved, HttpStatus.OK);
    }

}
