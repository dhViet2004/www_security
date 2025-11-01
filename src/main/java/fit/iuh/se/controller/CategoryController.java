package fit.iuh.se.controller;

import fit.iuh.se.entities.Category;
import fit.iuh.se.services.CategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/category")
public class CategoryController {

    private final CategoryService categoryService;

    @Autowired
    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    // Display all categories
    @GetMapping
    public String listCategories(Model model) {
        List<Category> categories = categoryService.findAll();
        model.addAttribute("categories", categories);
        return "category/list";
    }

    // Show form to create new category
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("category", new Category());
        model.addAttribute("isEdit", false);
        return "category/form";
    }

    // Save new category
    @PostMapping("/save")
    public String saveCategory(@ModelAttribute("category") Category category, 
                               RedirectAttributes redirectAttributes) {
        categoryService.save(category);
        redirectAttributes.addFlashAttribute("message", "Category saved successfully!");
        return "redirect:/category";
    }

    // Show form to edit category
    @GetMapping("/edit/{id}")
    public String showEditForm(@PathVariable("id") Integer id, Model model) {
        Category category = categoryService.findById(id);
        if (category == null) {
            return "redirect:/category";
        }
        model.addAttribute("category", category);
        model.addAttribute("isEdit", true);
        return "category/form";
    }

    // Update category
    @PostMapping("/update/{id}")
    public String updateCategory(@PathVariable("id") Integer id,
                                 @ModelAttribute("category") Category category,
                                 RedirectAttributes redirectAttributes) {
        category.setId(id);
        categoryService.save(category);
        redirectAttributes.addFlashAttribute("message", "Category updated successfully!");
        return "redirect:/category";
    }

    // Delete category
    @GetMapping("/delete/{id}")
    public String deleteCategory(@PathVariable("id") Integer id, 
                                 RedirectAttributes redirectAttributes) {
        try {
            categoryService.deleteById(id);
            redirectAttributes.addFlashAttribute("message", "Category deleted successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Cannot delete category. It may have associated products.");
        }
        return "redirect:/category";
    }

    // View category details
    @GetMapping("/view/{id}")
    public String viewCategory(@PathVariable("id") Integer id, Model model) {
        Category category = categoryService.findById(id);
        if (category == null) {
            return "redirect:/category";
        }
        model.addAttribute("category", category);
        return "category/view";
    }
}