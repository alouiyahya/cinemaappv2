package com.aflami.service;

import com.aflami.model.Seance;
import com.aflami.repository.SeanceRepository;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

@Service
public class SeanceService extends AbstractService<Seance, Long> {

    private static final int PAGE_SIZE = 5;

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

    public Page<Seance> search(String query, Integer pageNumber) {
        PageRequest pageRequest = PageRequest.of(pageNumber - 1, PAGE_SIZE, Sort.Direction.ASC, "id");
        return seanceRepository.findByFilm_TitreContainingIgnoreCase(query, pageRequest);
    }

    public Page<Seance> getUpcoming(Integer pageNumber) {
        PageRequest pageRequest = PageRequest.of(pageNumber - 1, PAGE_SIZE, Sort.Direction.ASC, "dateProjection");
        return seanceRepository.findByDateProjectionGreaterThanEqual(startOfToday(), pageRequest);
    }

    public Page<Seance> getPast(Integer pageNumber) {
        PageRequest pageRequest = PageRequest.of(pageNumber - 1, PAGE_SIZE, Sort.Direction.DESC, "dateProjection");
        return seanceRepository.findByDateProjectionLessThan(startOfToday(), pageRequest);
    }

    private Date startOfToday() {
        java.util.Calendar calendar = java.util.Calendar.getInstance();
        calendar.set(java.util.Calendar.HOUR_OF_DAY, 0);
        calendar.set(java.util.Calendar.MINUTE, 0);
        calendar.set(java.util.Calendar.SECOND, 0);
        calendar.set(java.util.Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

}
