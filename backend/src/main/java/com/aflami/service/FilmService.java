package com.aflami.service;

import java.util.List;

import com.aflami.model.Film;
import com.aflami.repository.FilmRepository;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Service;

@Service
public class FilmService extends AbstractService<Film, Long> {

    private static final int PAGE_SIZE = 5;

    @Autowired
    private FilmRepository filmRepository;

    @Override
    protected JpaRepository<Film, Long> getRepository() {
        return filmRepository;
    }

    public Page<Film> search(String query, Integer pageNumber) {
        PageRequest pageRequest = PageRequest.of(pageNumber - 1, PAGE_SIZE, Sort.Direction.ASC, "id");
        return filmRepository.findByTitreContainingIgnoreCase(query, pageRequest);
    }

    public List<Film> getRecent() {
        return filmRepository.findTop4ByOrderByAddedDateDesc();
    }

}
