package com.billing.invoicing.service.impl;

import com.billing.invoicing.entity.Customer;
import com.billing.invoicing.repository.ICustomerRepository;
import com.billing.invoicing.service.ICustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class CustomerService implements ICustomerService {
    @Autowired
    ICustomerRepository customerRepository;
    @Override
    @Transactional(readOnly = true)
    public List<Customer> findAllCustomers() {

        return customerRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public Customer findCustomerById(Long id) {

        return customerRepository.findById(id).orElse(null);
    }


    @Override
    @Transactional(readOnly = true)
    public Page<Customer> findAllCustomers(String keyword, Pageable pageable) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return customerRepository.findAll(pageable);
        } else {
            return customerRepository.findByKeyword(keyword, pageable);
        }
    }



    @Override
    @Transactional
    public Customer saveCustomer(Customer customer) {

        return customerRepository.save(customer);
    }

    @Override
    @Transactional
    public void deleteCustomer(Long id) {

        customerRepository.deleteById(id);
    }
}
