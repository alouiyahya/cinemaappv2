package com.aflami.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.ModelAndView;

import lombok.extern.slf4j.Slf4j;

/**
 * Gestion centralisee des erreurs pour l'espace admin Thymeleaf (com.aflami.controller.admin) :
 * remplace les 500 bruts (NoSuchElementException...) par des pages lisibles.
 * Les conflits de suppression (entite encore reference ailleurs) sont geres directement
 * dans chaque controller admin (message + redirection vers la bonne liste), donc non traites ici.
 */
@Slf4j
@ControllerAdvice(basePackages = "com.aflami.controller.admin")
public class AdminExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public ModelAndView handleNotFound(ResourceNotFoundException ex) {
        ModelAndView mav = new ModelAndView("error/404");
        mav.addObject("message", ex.getMessage());
        return mav;
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public ModelAndView handleConflict(DataIntegrityViolationException ex) {
        log.warn("Conflit d'integrite dans l'admin : {}", ex.getMessage());
        ModelAndView mav = new ModelAndView("error/404");
        mav.addObject("message", "Operation impossible : cette ressource est encore utilisee ailleurs.");
        return mav;
    }
}
