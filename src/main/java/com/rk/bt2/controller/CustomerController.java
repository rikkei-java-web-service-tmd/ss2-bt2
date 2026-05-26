package com.rk.bt2.controller;

import com.rk.bt2.dto.request.CustomerRequest;
import com.rk.bt2.dto.response.CustomerResponse;
import com.rk.bt2.entity.Customer;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicLong;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {

    private final List<Customer> customers = new ArrayList<>();
    private final AtomicLong nextId = new AtomicLong(1);

    @PostMapping
    public ResponseEntity<CustomerResponse> createCustomer(@RequestBody CustomerRequest request) {
        Customer customer = new Customer(
                nextId.getAndIncrement(),
                request.getName(),
                request.getEmail()
        );

        customers.add(customer);

        return new ResponseEntity<>(toResponse(customer), HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<CustomerResponse> updateCustomer(
            @PathVariable Long id,
            @RequestBody CustomerRequest request
    ) {
        Optional<Customer> existingCustomer = customers.stream()
                .filter(customer -> customer.getId().equals(id))
                .findFirst();

        if (existingCustomer.isEmpty()) {
            return new ResponseEntity<>(HttpStatus.NOT_FOUND);
        }

        Customer customer = existingCustomer.get();
        customer.setName(request.getName());
        customer.setEmail(request.getEmail());

        return new ResponseEntity<>(toResponse(customer), HttpStatus.OK);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CustomerResponse> getCustomerById(@PathVariable Long id) {
        return customers.stream()
                .filter(customer -> customer.getId().equals(id))
                .findFirst()
                .map(customer -> new ResponseEntity<>(toResponse(customer), HttpStatus.OK))
                .orElse(new ResponseEntity<>(HttpStatus.NOT_FOUND));
    }

    private CustomerResponse toResponse(Customer customer) {
        return new CustomerResponse(
                customer.getId(),
                customer.getName(),
                customer.getEmail()
        );
    }
}