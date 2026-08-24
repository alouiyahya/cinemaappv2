package com.aflami.controller.admin;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

import com.aflami.model.Media;
import com.aflami.model.Media.TypeMedia;
import com.aflami.service.FilmService;
import com.aflami.service.MediaService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Gestion des medias (affiches, videos, documents) rattaches a un film.
 * Un media peut etre fourni soit par upload de fichier (stocke sous app.upload-dir,
 * servi via /uploads/**), soit par une URL externe directement saisie.
 */
@Controller
@RequestMapping("/admin/medias")
public class MediaAdminController {

    @Autowired
    private MediaService mediaService;

    @Autowired
    private FilmService filmService;

    @Value("${app.upload-dir}")
    private String uploadDir;

    @GetMapping
    public String list(@RequestParam(defaultValue = "1") Integer page, Model model) {
        model.addAttribute("medias", mediaService.getList(page));
        return "admin/medias/list";
    }

    @GetMapping("/new")
    public String createForm(@RequestParam(required = false) Long filmId, Model model) {
        Media media = new Media();
        if (filmId != null) {
            media.setFilm(filmService.get(filmId));
        }
        model.addAttribute("media", media);
        addReferenceData(model);
        return "admin/medias/form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("media", mediaService.get(id));
        addReferenceData(model);
        return "admin/medias/form";
    }

    @PostMapping("/save")
    public String save(@RequestParam(required = false) Long id,
                        @RequestParam Long filmId,
                        @RequestParam TypeMedia typeMedia,
                        @RequestParam(required = false) String mediaUrl,
                        @RequestParam(required = false) MultipartFile file,
                        Model model,
                        RedirectAttributes redirectAttributes) throws IOException {

        Media media = (id != null) ? mediaService.get(id) : new Media();
        boolean isNew = id == null;
        media.setFilm(filmService.get(filmId));
        media.setTypeMedia(typeMedia);

        if (file != null && !file.isEmpty()) {
            media.setMedia(storeFile(file));
        } else if (StringUtils.hasText(mediaUrl)) {
            media.setMedia(mediaUrl);
        }

        if (!StringUtils.hasText(media.getMedia())) {
            model.addAttribute("media", media);
            model.addAttribute("error", "Fournissez un fichier a uploader ou une URL de media.");
            addReferenceData(model);
            return "admin/medias/form";
        }

        mediaService.save(media);
        redirectAttributes.addFlashAttribute("success", isNew ? "Media ajoute." : "Media modifie.");
        return "redirect:/admin/medias";
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        try {
            mediaService.delete(id);
            redirectAttributes.addFlashAttribute("success", "Media supprime.");
        } catch (DataIntegrityViolationException e) {
            redirectAttributes.addFlashAttribute("error", "Impossible de supprimer ce media.");
        }
        return "redirect:/admin/medias";
    }

    private String storeFile(MultipartFile file) throws IOException {
        String cleanName = StringUtils.cleanPath(file.getOriginalFilename() != null ? file.getOriginalFilename() : "fichier");
        String filename = System.currentTimeMillis() + "_" + cleanName;
        Path targetDir = Paths.get(uploadDir);
        Files.createDirectories(targetDir);
        Path target = targetDir.resolve(filename).normalize();
        file.transferTo(target);
        return "/uploads/" + filename;
    }

    private void addReferenceData(Model model) {
        model.addAttribute("films", filmService.getListAll());
        model.addAttribute("typesMedia", TypeMedia.values());
    }
}
