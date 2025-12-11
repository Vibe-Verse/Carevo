package com.vaibhav.Repositorys;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vaibhav.Models.CarStyleModel;

@Repository
public interface CarStyleRepository extends JpaRepository<CarStyleModel, Long> {
	List<CarStyleModel> findByCarBrand_Id(Long brandId);
	
	 boolean existsByStyleNameAndCarBrand_Id(String styleName, Long brandId);
}
