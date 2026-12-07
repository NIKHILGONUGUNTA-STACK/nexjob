package com.nexjob.source.repository;

import com.nexjob.source.entity.Company;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CompanyRepository extends JpaRepository<Company, UUID> {
    Optional<Company> findBySlug(String slug);
    List<Company> findAllByOrderByPriorityAscNameAsc();
}
