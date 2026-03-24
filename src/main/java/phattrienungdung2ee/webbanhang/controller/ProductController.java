package phattrienungdung2ee.webbanhang.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import phattrienungdung2ee.webbanhang.model.*;
import phattrienungdung2ee.webbanhang.service.CategoryService;
import phattrienungdung2ee.webbanhang.service.ProductService;

import java.util.*;

@Controller
@RequestMapping("/products")
public class ProductController {

    @Autowired
    private ProductService productService;

    @Autowired
    private CategoryService categoryService;

    // ========================
    // NHÓM 1: DUYỆT SẢN PHẨM
    // ========================

    @GetMapping
    public String index(@RequestParam(value = "q", required = false) String keyword,
                        @RequestParam(value = "categoryId", required = false) Integer categoryId,
                        @RequestParam(value = "sort", required = false) String sortDir,
                        @RequestParam(value = "page", defaultValue = "0") int page,
                        Model model) {

        Page<Product> productPage = productService.searchProducts(keyword, categoryId, page, 5, sortDir);

        model.addAttribute("listproduct", productPage.getContent());
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", productPage.getTotalPages());
        model.addAttribute("totalItems", productPage.getTotalElements());
        model.addAttribute("keyword", keyword);
        model.addAttribute("categoryId", categoryId);
        model.addAttribute("sortDir", sortDir);
        model.addAttribute("categories", categoryService.getAll());

        return "product/products";
    }

    // =======================
    // NHÓM 1: CRUD SẢN PHẨM
    // =======================

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("product", new Product());
        model.addAttribute("categories", categoryService.getAll());
        return "product/create";
    }

    @PostMapping("/create")
    public String create(@Valid @ModelAttribute("product") Product newProduct,
                         BindingResult result,
                         @RequestParam(value = "category.id", required = false) Integer categoryId,
                         @RequestParam(value = "imageProduct", required = false) MultipartFile imageProduct,
                         Model model) {
        if (categoryId == null || categoryId <= 0) {
            result.rejectValue("category", "category.required", "Vui lòng chọn danh mục");
        }
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getAll());
            return "product/create";
        }
        try {
            if (imageProduct != null && !imageProduct.isEmpty()) {
                productService.updateImage(newProduct, imageProduct);
            }
            Category selectedCategory = categoryService.get(categoryId);
            newProduct.setCategory(selectedCategory);
            productService.add(newProduct);
            return "redirect:/products";
        } catch (Exception e) {
            result.reject("error.general", "Lỗi: " + e.getMessage());
            model.addAttribute("categories", categoryService.getAll());
            return "product/create";
        }
    }

    @GetMapping("/edit/{id}")
    public String edit(@PathVariable int id, Model model) {
        Product find = productService.get(id);
        if (find == null) {
            return "redirect:/products";
        }
        model.addAttribute("product", find);
        model.addAttribute("categories", categoryService.getAll());
        return "product/edit";
    }

    @PostMapping("/edit")
    public String edit(@Valid @ModelAttribute("product") Product editProduct,
                       BindingResult result,
                       @RequestParam(value = "imageProduct", required = false) MultipartFile imageProduct,
                       Model model) {
        if (result.hasErrors()) {
            model.addAttribute("categories", categoryService.getAll());
            return "product/edit";
        }
        try {
            if (editProduct.getCategory() != null && editProduct.getCategory().getId() != null && editProduct.getCategory().getId() > 0) {
                Category cat = categoryService.get(editProduct.getCategory().getId());
                editProduct.setCategory(cat);
            }
            if (imageProduct != null && !imageProduct.isEmpty()) {
                productService.updateImage(editProduct, imageProduct);
            }
            productService.update(editProduct);
            return "redirect:/products";
        } catch (Exception e) {
            result.reject("error.general", "Lỗi: " + e.getMessage());
            model.addAttribute("categories", categoryService.getAll());
            return "product/edit";
        }
    }

    @GetMapping("/delete/{id}")
    public String delete(@PathVariable int id) {
        productService.delete(id);
        return "redirect:/products";
    }

    // ============================
    // NHÓM 2: GIỎ HÀNG (SESSION)
    // ============================

    @PostMapping("/cart/add/{id}")
    public String addToCart(@PathVariable int id,
                           @RequestParam(value = "quantity", defaultValue = "1") int quantity,
                           HttpSession session) {
        Product product = productService.get(id);
        if (product == null) return "redirect:/products";

        // Lấy giỏ hàng từ session
        @SuppressWarnings("unchecked")
        Map<Integer, CartItem> cart = (Map<Integer, CartItem>) session.getAttribute("cart");
        if (cart == null) {
            cart = new LinkedHashMap<>();
        }

        // Nếu sản phẩm đã tồn tại → tăng số lượng
        if (cart.containsKey(id)) {
            CartItem item = cart.get(id);
            item.setQuantity(item.getQuantity() + quantity);
        } else {
            CartItem item = new CartItem();
            item.setProductId(product.getId());
            item.setProductName(product.getName());
            item.setPrice(product.getPrice());
            item.setImage(product.getImage());
            item.setQuantity(quantity);
            cart.put(id, item);
        }

        session.setAttribute("cart", cart);
        session.setAttribute("cartCount", cart.values().stream().mapToInt(CartItem::getQuantity).sum());

        return "redirect:/products";
    }

    @GetMapping("/cart")
    public String viewCart(HttpSession session, Model model) {
        @SuppressWarnings("unchecked")
        Map<Integer, CartItem> cart = (Map<Integer, CartItem>) session.getAttribute("cart");

        if (cart == null) cart = new LinkedHashMap<>();

        long totalAmount = cart.values().stream()
                .mapToLong(item -> item.getPrice() * item.getQuantity())
                .sum();

        model.addAttribute("cartItems", cart.values());
        model.addAttribute("totalAmount", totalAmount);
        return "product/cart";
    }

    @PostMapping("/cart/update/{id}")
    public String updateCart(@PathVariable int id,
                            @RequestParam("quantity") int quantity,
                            HttpSession session) {
        @SuppressWarnings("unchecked")
        Map<Integer, CartItem> cart = (Map<Integer, CartItem>) session.getAttribute("cart");

        if (cart != null && cart.containsKey(id)) {
            if (quantity <= 0) {
                cart.remove(id);
            } else {
                cart.get(id).setQuantity(quantity);
            }
            session.setAttribute("cart", cart);
            session.setAttribute("cartCount", cart.values().stream().mapToInt(CartItem::getQuantity).sum());
        }
        return "redirect:/products/cart";
    }

    @GetMapping("/cart/remove/{id}")
    public String removeFromCart(@PathVariable int id, HttpSession session) {
        @SuppressWarnings("unchecked")
        Map<Integer, CartItem> cart = (Map<Integer, CartItem>) session.getAttribute("cart");

        if (cart != null) {
            cart.remove(id);
            session.setAttribute("cart", cart);
            session.setAttribute("cartCount", cart.values().stream().mapToInt(CartItem::getQuantity).sum());
        }
        return "redirect:/products/cart";
    }
}
