	package com.vaibhav.Models;

import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EntityListeners;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Data;

@Entity
@EntityListeners(AuditingEntityListener.class)
@Data
public class CarModel {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private long id;
	
	@Column(nullable = false)
	private String modelName;
	
	public long getId() {
		return id;
	}

	public void setId(long id) {
		this.id = id;
	}

	public String getModelName() {
		return modelName;
	}

	public void setModelName(String modelName) {
		this.modelName = modelName;
	}

	public int getPrice() {
		return price;
	}

	public void setPrice(int price) {
		this.price = price;
	}

	public CarBrand getCarBrand() {
		return carBrand;
	}

	public void setCarBrand(CarBrand carBrand) {
		this.carBrand = carBrand;
	}

	public CarStyleModel getCarStyleModel() {
		return carStyleModel;
	}

	public void setCarStyleModel(CarStyleModel carStyleModel) {
		this.carStyleModel = carStyleModel;
	}

	@Column(nullable = false)
	private int price;

	@ManyToOne
	@JoinColumn(name="car_brand", nullable = false)
	private CarBrand carBrand ;
	
	@ManyToOne
	@JoinColumn(name = "car_style_id", nullable = false)
	private CarStyleModel carStyleModel;

}
