package com.vaibhav.Repositorys;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vaibhav.Models.Car;

@Repository
public interface CarRepository extends JpaRepository<Car, Long>{
	
}

