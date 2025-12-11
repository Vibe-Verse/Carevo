package com.vaibhav.Repositorys;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.vaibhav.Models.CarBrand;

@Repository
public interface CarBrandRepository extends JpaRepository<CarBrand, Long>{

}
