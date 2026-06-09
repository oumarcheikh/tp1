package com.oumar.TP1.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.oumar.TP1.form.ProductForm;
import com.oumar.TP1.service.ProductService;

import jakarta.validation.Valid;

/**
 * Interface web (Thymeleaf) de gestion des produits — CRUD côté serveur.
 *
 * <p>La validation des formulaires utilise {@code @Valid} + {@link BindingResult} :
 * quand le formulaire est invalide, Spring MVC réaffiche la vue avec les messages
 * d'erreur <em>sans</em> lancer d'exception. C'est le patron adapté aux
 * controllers de rendu HTML (à distinguer de l'API REST qui, elle, lance une
 * exception interceptée par le {@code GlobalExceptionHandler}).</p>
 *
 * <p>On n'applique pas {@code @Validated} au niveau classe ici : ce mécanisme
 * AOP court-circuiterait le {@link BindingResult} en lançant une
 * {@link jakarta.validation.ConstraintViolationException} avant que la méthode
 * ne récupère les erreurs. La validation des paramètres scalaires ({@code @Positive}
 * sur {@code @PathVariable}) est démontrée dans {@link ProductRestController}.</p>
 *
 * <p>Patron <b>POST-Redirect-GET</b> : après chaque écriture, on redirige pour
 * éviter la double soumission ; le message de confirmation passe en attribut flash.</p>
 */
@Controller
@RequestMapping("/products")
public class ProductController {

    private static final String FORM_VIEW = "products/form";
    private static final String LIST_REDIRECT = "redirect:/products";

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    /** Liste tous les produits. */
    @GetMapping
    public String list(Model model) {
        model.addAttribute("products", service.getAll());
        return "products/list";
    }

    /** Affiche le formulaire de création (vierge). */
    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("productForm", new ProductForm());
        return FORM_VIEW;
    }

    /** Traite la soumission du formulaire de création. */
    @PostMapping
    public String create(@Valid @ModelAttribute("productForm") ProductForm form,
                         BindingResult result, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return FORM_VIEW;
        }
        service.create(form.toRequest());
        redirect.addFlashAttribute("message", "Produit créé avec succès.");
        return LIST_REDIRECT;
    }

    /** Affiche le formulaire d'édition pré-rempli. */
    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("productForm", ProductForm.from(service.getById(id)));
        return FORM_VIEW;
    }

    /** Traite la soumission du formulaire d'édition. */
    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("productForm") ProductForm form,
                         BindingResult result, RedirectAttributes redirect) {
        if (result.hasErrors()) {
            return FORM_VIEW;
        }
        service.update(id, form.toRequest());
        redirect.addFlashAttribute("message", "Produit mis à jour avec succès.");
        return LIST_REDIRECT;
    }

    /** Supprime un produit puis revient à la liste. */
    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, RedirectAttributes redirect) {
        service.delete(id);
        redirect.addFlashAttribute("message", "Produit supprimé.");
        return LIST_REDIRECT;
    }
}
