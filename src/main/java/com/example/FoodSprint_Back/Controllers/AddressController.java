package com.example.FoodSprint_Back.Controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.example.FoodSprint_Back.Entity.Address;
import com.example.FoodSprint_Back.Repositories.AddressRepo;

@RestController
@RequestMapping ("/api")
@CrossOrigin (origins="*")
public class AddressController {
    @Autowired
    private AddressRepo repo;
    @GetMapping("/getAddress/{id}")
    public List<Address> getAddress(@PathVariable Integer id){
        return repo.findByUser(id);
    }
    @PostMapping("/addAddress")
    public String addAddress(@RequestBody Address address){
        repo.save(address);
        return "Address Added Successfully";
    }
}
