package com.banking.repository;

import com.banking.model.Client;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClientRepository extends MongoRepository<Client, String> {
    List<Client> findByRmId(String rmId);
    List<Client> findByCompanyNameContainingIgnoreCase(String companyName);
    List<Client> findByIndustryContainingIgnoreCase(String industry);
}
