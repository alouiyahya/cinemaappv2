package com.aflami.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.aflami.model.Salle;

@Repository
public interface SalleRepository extends JpaRepository<Salle, Long> {

}
