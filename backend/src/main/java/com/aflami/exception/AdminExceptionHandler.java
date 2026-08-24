package com.aflami.exception;

import javax.servlet.http.HttpServletRequest;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.ServletRequestBindingException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import lombok.extern.slf4j.Slf4j;

/**
 * Gestion centralisee des erreurs pour l'espace admin Thymeleaf (com.aflami.controller.admin) :
 * remplace les 500 bruts (NoSuchElementException...) par des pages lisibles.
 * Les conflits de suppression (entite encore reference ailleurs) sont geres directement
 * dans chaque controller admin (message + redirection vers la bonne liste), donc non traites ici.
 *
 * handleBadRequest() est un filet de securite generique : les controllers admin valident deja
 * eux-memes les champs attendus et reaffichent le formulaire avec un message precis, mais une
 * requete malformee (parametre absent, type invalide) peut echouer avant meme d'atteindre le
 * corps de la methode - dans ce cas on ne connait pas le formulaire d'origine, donc on redirige
 * vers la page precedente (Referer) plutot que d'afficher la Whitelabel Error Page de Spring Boot.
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

    @ExceptionHandler({
            MissingServletRequestParameterException.class,
            MethodArgumentTypeMismatchException.class,
            ServletRequestBindingException.class,
            BindException.class
    })
    public String handleBadRequest(Exception ex, HttpServletRequest request, RedirectAttributes redirectAttributes) {
        log.warn("Formulaire admin invalide sur {} : {}", request.getRequestURI(), ex.getMessage());
        redirectAttributes.addFlashAttribute("error", "Formulaire invalide : verifiez les champs et reessayez.");
        String referer = request.getHeader("Referer");
        return "redirect:" + (referer != null ? referer : "/admin");
    }
}
