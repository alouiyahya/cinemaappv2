package com.aflami.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.aflami.model.Film;

@Repository
public interface FilmRepository extends JpaRepository<Film, Long> {

	Page<Film> findByTitreContainingIgnoreCase(String titre, Pageable pageable);

	List<Film> findTop4ByOrderByAddedDateDesc();

}
