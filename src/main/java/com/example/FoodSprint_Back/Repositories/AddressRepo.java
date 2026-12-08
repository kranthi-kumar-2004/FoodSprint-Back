package com.example.FoodSprint_Back.Repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.example.FoodSprint_Back.Entity.Address;

public interface AddressRepo extends JpaRepository<Address,Integer>{
    List<Address> findByUser(Integer i);
}
