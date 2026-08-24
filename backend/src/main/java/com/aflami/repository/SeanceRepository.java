package com.aflami.repository;

import java.util.Date;
import java.util.List;

import javax.persistence.TemporalType;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Temporal;
import org.springframework.stereotype.Repository;

import com.aflami.model.Seance;

@Repository
public interface SeanceRepository extends JpaRepository<Seance, Long> {
	List<Seance> findByDateProjection(@Temporal(TemporalType.DATE) Date dateProjection);

	List<Seance> findByFilm_IdOrderByDateProjectionAscHeureDebutAsc(Long filmId);

	List<Seance> findAllByOrderByDateProjectionAscHeureDebutAsc();

	Page<Seance> findByFilm_TitreContainingIgnoreCase(String titre, Pageable pageable);

	Page<Seance> findByDateProjectionGreaterThanEqual(@Temporal(TemporalType.DATE) Date date, Pageable pageable);

	Page<Seance> findByDateProjectionLessThan(@Temporal(TemporalType.DATE) Date date, Pageable pageable);
}
