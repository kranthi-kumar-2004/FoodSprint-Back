package com.example.FoodSprint_Back.Controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.example.FoodSprint_Back.Entity.Address;
import com.example.FoodSprint_Back.Entity.User;
import com.example.FoodSprint_Back.Repositories.AddressRepo;
import com.example.FoodSprint_Back.Repositories.LoginRepo;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class AddressController {

    @Autowired
    private AddressRepo addressRepo;

    @Autowired
    private LoginRepo userRepo;

    @PostMapping("/add")
    public ResponseEntity<String> addAddress(@RequestBody Address address) {

        // Check whether user information is provided
        if (address.getUser() == null ||
            address.getUser().getUserId() == null) {

            return ResponseEntity.badRequest()
                    .body("User ID is required");
        }

        // Fetch existing user
        Integer userId = address.getUser().getUserId();

        User user = userRepo.findById(userId)
                .orElse(null);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("User not found");
        }

        // Associate user with address
        address.setUser(user);

        // Save address
        addressRepo.save(address);

        return ResponseEntity.ok("Address added successfully");
    }
}