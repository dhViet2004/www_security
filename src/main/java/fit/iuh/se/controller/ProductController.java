package fit.iuh.se.controller;


import fit.iuh.se.entities.Product;
import fit.iuh.se.services.CategoryService;
import fit.iuh.se.services.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/product")
public class ProductController {

    private final ProductService productService;
    private final CategoryService categoryService;

    @Autowired
    public ProductController(ProductService productService, CategoryService categoryService) {
        this.productService = productService;
        this.categoryService = categoryService;
    }

    // Hiển thị danh sách tất cả sản phẩm - AI CŨNG XEM ĐƯỢC (Guest, Customer, Admin)
    @GetMapping
    public String showAllProducts(Model model) {
        List<Product> productList = productService.findAll();
        model.addAttribute("products", productList);
        return "product/list";
    }

    // Hiển thị chi tiết sản phẩm theo ID - AI CŨNG XEM ĐƯỢC (Guest, Customer, Admin)
    @GetMapping("/{id}")
    public String showProductDetails(@PathVariable("id") Integer id, Model model) {
        Product product = productService.findById(id).orElse(null);
        model.addAttribute("product", product);
        return "product/productdetail";
    }

    // Hiển thị form thêm mới - CHỈ ADMIN
    @GetMapping("/add")
    @PreAuthorize("hasRole('ADMIN')")
    public String showAddForm(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.findAll());
        return "product/add";
    }

    // Lưu sản phẩm mới - CHỈ ADMIN
    @PostMapping("/save")
    @PreAuthorize("hasRole('ADMIN')")
    public String saveProduct(@ModelAttribute Product product,
                              @RequestParam("fileImage") MultipartFile file) throws IOException {
        // Thư mục uploads ở project root
        String uploadDir = System.getProperty("user.dir") + File.separator + "uploads";
        File uploadFolder = new File(uploadDir);
        if (!uploadFolder.exists()) {
            uploadFolder.mkdirs();
        }

        if (!file.isEmpty()) {
            String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
            File dest = new File(uploadFolder, fileName);
            file.transferTo(dest);
            product.setImage(fileName);
        }

        productService.save(product);
        return "redirect:/product";
    }

    // Hiển thị form sửa sản phẩm - CHỈ ADMIN
    @GetMapping("/edit/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String showEditForm(@PathVariable("id") Integer id, Model model) {
        Product product = productService.findById(id).orElse(null);
        if (product == null) {
            return "redirect:/product";
        }
        model.addAttribute("product", product);
        model.addAttribute("categories", categoryService.findAll());
        return "product/edit";
    }

    // Cập nhật sản phẩm - CHỈ ADMIN
    @PostMapping("/update")
    @PreAuthorize("hasRole('ADMIN')")
    public String updateProduct(@ModelAttribute("product") Product product,
                                @RequestParam("fileImage") MultipartFile file) throws IOException {
        // Thư mục uploads ở project root
        String uploadDir = System.getProperty("user.dir") + File.separator + "uploads";
        File uploadFolder = new File(uploadDir);
        if (!uploadFolder.exists()) {
            uploadFolder.mkdirs();
        }

        if (!file.isEmpty()) {
            String fileName = UUID.randomUUID() + "_" + file.getOriginalFilename();
            File dest = new File(uploadFolder, fileName);
            file.transferTo(dest);
            product.setImage(fileName);
        } else {
            // Giữ ảnh cũ nếu không upload ảnh mới
            Product existing = productService.findById(product.getId()).orElse(null);
            if (existing != null) {
                product.setImage(existing.getImage());
            }
        }
        productService.save(product);
        return "redirect:/product";
    }

    // Xóa sản phẩm - CHỈ ADMIN
    @GetMapping("/delete/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public String deleteProduct(@PathVariable("id") Integer id) {
        productService.deleteById(id);
        return "redirect:/product";
    }
}