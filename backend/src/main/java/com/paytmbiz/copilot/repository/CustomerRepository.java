package com.paytmbiz.copilot.repository;

import com.paytmbiz.copilot.model.CustomerEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CustomerRepository extends JpaRepository<CustomerEntity, String> {
    List<CustomerEntity> findAllByOrderByIdAsc();
}
