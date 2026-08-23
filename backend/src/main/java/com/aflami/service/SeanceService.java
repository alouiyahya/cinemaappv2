package com.aflami.service;

import com.aflami.model.Seance;
import com.aflami.repository.SeanceRepository;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

@Service
public class SeanceService extends AbstractService<Seance, Long> {

    @Autowired
    private SeanceRepository seanceRepository;

    @Override
    protected JpaRepository<Seance, Long> getRepository() {
        return seanceRepository;
    }
    
    public List<Seance> getSeancesParDate(Date date){
    	return seanceRepository.findByDateProjection(date);
    }

    public List<Seance> getSeancesForFilm(Long filmId) {
        return seanceRepository.findByFilm_IdOrderByDateProjectionAscHeureDebutAsc(filmId);
    }

    public List<Seance> getAllOrderedByDate() {
        return seanceRepository.findAllByOrderByDateProjectionAscHeureDebutAsc();
    }

}
