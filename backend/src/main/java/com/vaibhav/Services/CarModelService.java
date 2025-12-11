package com.vaibhav.Services;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.vaibhav.Models.CarBrand;
import com.vaibhav.Models.CarModel;
import com.vaibhav.Models.CarStyleModel;
import com.vaibhav.Repositorys.CarBrandRepository;
import com.vaibhav.Repositorys.CarModelRepository;
import com.vaibhav.Repositorys.CarStyleRepository;
import com.vaibhav.ResponseWrapper.MyResponseWrapper;

@Service
public class CarModelService {
	
	@Autowired
	MyResponseWrapper myResponseWrapper;
	
	@Autowired
	CarModelRepository carModelRepository;
	
	@Autowired
	CarBrandRepository carBrandRepository;

	@Autowired
	CarStyleRepository carStyleRepository;// ✔ correct repository
	
	
	private ResponseEntity<?> universalResponse(String message, Object data, HttpStatus httpStatus)
	{
		myResponseWrapper.setMessage(message);
		myResponseWrapper.setData(data);
		return new ResponseEntity<>(myResponseWrapper, httpStatus);
	}
	
	
	// ⭐ Add Car Model under Brand + Style
	public ResponseEntity<?> addModelforBrand (CarModel carModel, long carBrandId, long styleId)
	{
		// Check brand
		Optional<CarBrand> carBrand = carBrandRepository.findById(carBrandId);
		if(carBrand.isEmpty()) {
			return universalResponse("No Car Brand Found With This ID", null, HttpStatus.NOT_FOUND);
		}

		// Check style
		Optional<CarStyleModel> carStyle = carStyleRepository.findById(styleId);
		if(carStyle.isEmpty()) {
			return universalResponse("No Car Style Found With This ID", null, HttpStatus.NOT_FOUND);
		}

		// Set relations
		carModel.setCarBrand(carBrand.get());
		carModel.setCarStyleModel(carStyle.get());  // ✔ IMPORTANT (Fix)

		// Save
		CarModel savedCarModel = carModelRepository.save(carModel);

		return universalResponse("Car Model Added Successfully", savedCarModel, HttpStatus.OK);
	}
	
	
	// Get Car Models by Brand ID
	public ResponseEntity<?> getCarModelByCarBrandId(long carBrandId)
	{
		List<CarModel> filterCarModels = carModelRepository.findByCarBrand_Id(carBrandId);
		
		if(filterCarModels.isEmpty())
		{
			return universalResponse("No Models Found For This Car Brand", null, HttpStatus.NOT_FOUND);
		}
		else
		{
			return universalResponse("Car Models Found", filterCarModels, HttpStatus.OK);
		}
	}
	
	
	// Get All Models
	public ResponseEntity<?> getAllModels()
	{
		List<CarModel> allModels = carModelRepository.findAll();
		
		if(allModels.isEmpty())
		{
			return universalResponse("No Car Models Found", null, HttpStatus.NOT_FOUND);
		}
		else
		{
			return universalResponse("Following Car Models Found", allModels, HttpStatus.OK);
		}
	}
	
	public ResponseEntity<?> getModelsByBrandAndStyle(long brandId, long styleId) {

	    List<CarModel> models = carModelRepository
	            .findByCarBrand_IdAndCarStyleModel_Id(brandId, styleId);

	    return ResponseEntity.ok(
	            Map.of(
	                "message", "Models fetched successfully",
	                "data", models
	            )
	    );
	}

	// Update Car Model
	public ResponseEntity<?> updateCarModel(long modelId, long brandId, long styleId, CarModel carModel) {
		Optional<CarModel> existingOpt = carModelRepository.findById(modelId);
		if (existingOpt.isEmpty()) {
			return universalResponse("Car Model Not Found!", null, HttpStatus.NOT_FOUND);
		}

		Optional<CarBrand> carBrand = carBrandRepository.findById(brandId);
		if (carBrand.isEmpty()) {
			return universalResponse("No Car Brand Found With This ID", null, HttpStatus.NOT_FOUND);
		}

		Optional<CarStyleModel> carStyle = carStyleRepository.findById(styleId);
		if (carStyle.isEmpty()) {
			return universalResponse("No Car Style Found With This ID", null, HttpStatus.NOT_FOUND);
		}

		CarModel existing = existingOpt.get();
		existing.setModelName(carModel.getModelName());
		existing.setCarBrand(carBrand.get());
		existing.setCarStyleModel(carStyle.get());

		CarModel saved = carModelRepository.save(existing);
		return universalResponse("Car Model Updated Successfully", saved, HttpStatus.OK);
	}

	// Delete Car Model
	public ResponseEntity<?> deleteCarModel(long modelId) {
		Optional<CarModel> existingOpt = carModelRepository.findById(modelId);
		if (existingOpt.isEmpty()) {
			return universalResponse("Car Model Not Found!", null, HttpStatus.NOT_FOUND);
		}

		carModelRepository.deleteById(modelId);
		return universalResponse("Car Model Deleted Successfully", null, HttpStatus.OK);
	}
}
