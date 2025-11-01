package fit.iuh.se.controller;

import fit.iuh.se.entities.Customer;
import fit.iuh.se.entities.Order;
import fit.iuh.se.entities.OrderLine;
import fit.iuh.se.entities.Product;
import fit.iuh.se.model.CartItem;
import fit.iuh.se.services.CustomerService;
import fit.iuh.se.services.OrderService;
import fit.iuh.se.services.ProductService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@Controller
@RequestMapping("/cart")
@SessionAttributes("cart")
public class CartController {

    private final ProductService productService;
    private final OrderService orderService;
    private final CustomerService customerService;

    public CartController(ProductService productService, OrderService orderService, CustomerService customerService) {
        this.productService = productService;
        this.orderService = orderService;
        this.customerService = customerService;
    }

    @ModelAttribute("cart")
    public Map<Integer, CartItem> initCart() {
        return new LinkedHashMap<>();
    }

    @GetMapping
    public String viewCart(@ModelAttribute("cart") Map<Integer, CartItem> cart, Model model) {
        List<CartItem> items = new ArrayList<>(cart.values());
        BigDecimal total = items.stream()
                .map(CartItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        model.addAttribute("items", items);
        model.addAttribute("total", total);
        return "cart/view";
    }

    @GetMapping("/add/{productId}")
    public String addToCartGet(@PathVariable int productId,
                               @RequestParam(name = "qty", defaultValue = "1") int qty,
                               @ModelAttribute("cart") Map<Integer, CartItem> cart) {
        return addInternal(productId, qty, cart);
    }

    @PostMapping("/add/{productId}")
    public String addToCartPost(@PathVariable int productId,
                                @RequestParam(name = "qty", defaultValue = "1") int qty,
                                @ModelAttribute("cart") Map<Integer, CartItem> cart) {
        return addInternal(productId, qty, cart);
    }

    private String addInternal(int productId, int qty, Map<Integer, CartItem> cart) {
        if (qty <= 0) qty = 1;
        Optional<Product> opt = productService.findById(productId);
        if (opt.isEmpty()) {
            return "redirect:/product";
        }
        Product p = opt.get();
        CartItem existing = cart.get(productId);
        if (existing == null) {
            cart.put(productId, new CartItem(p, qty));
        } else {
            existing.setQuantity(existing.getQuantity() + qty);
        }
        return "redirect:/cart";
    }

    @PostMapping("/update")
    public String updateQuantity(@RequestParam int productId,
                                 @RequestParam int qty,
                                 @ModelAttribute("cart") Map<Integer, CartItem> cart) {
        if (!cart.containsKey(productId)) return "redirect:/cart";
        if (qty <= 0) {
            cart.remove(productId);
        } else {
            cart.get(productId).setQuantity(qty);
        }
        return "redirect:/cart";
    }

    @GetMapping("/remove/{productId}")
    public String removeItem(@PathVariable int productId,
                             @ModelAttribute("cart") Map<Integer, CartItem> cart) {
        cart.remove(productId);
        return "redirect:/cart";
    }

    @PostMapping("/clear")
    public String clear(@ModelAttribute("cart") Map<Integer, CartItem> cart) {
        cart.clear();
        return "redirect:/cart";
    }

    @PostMapping("/checkout")
    public String checkout(@ModelAttribute("cart") Map<Integer, CartItem> cart) {
        if (cart.isEmpty()) return "redirect:/cart";

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = (auth != null) ? auth.getName() : "guest";

        Customer customer = customerService.findByName(username)
                .orElseGet(() -> {
                    Customer c = Customer.builder()
                            .name(username)
                            .customerSince(Calendar.getInstance())
                            .orders(new ArrayList<>())
                            .build();
                    return customerService.save(c);
                });

        Order order = Order.builder()
                .date(Calendar.getInstance())
                .customer(customer)
                .orderLines(new ArrayList<>())
                .build();

        cart.values().forEach(ci -> {
            OrderLine line = OrderLine.builder()
                    .order(order)
                    .product(ci.getProduct())
                    .amount(ci.getQuantity())
                    .purchasePrice(ci.getProduct().getPrice())
                    .build();
            order.getOrderLines().add(line);
        });

        Order saved = orderService.save(order);
        cart.clear();
        return "redirect:/order/" + saved.getId();
    }

    @GetMapping("/buy/{productId}")
    public String buyNowGet(@PathVariable int productId,
                            @RequestParam(name = "qty", defaultValue = "1") int qty) {
        return buyNowInternal(productId, qty);
    }

    @PostMapping("/buy/{productId}")
    public String buyNowPost(@PathVariable int productId,
                             @RequestParam(name = "qty", defaultValue = "1") int qty) {
        return buyNowInternal(productId, qty);
    }

    private String buyNowInternal(int productId, int qty) {
        if (qty <= 0) qty = 1;
        Optional<Product> opt = productService.findById(productId);
        if (opt.isEmpty()) return "redirect:/product";

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = (auth != null) ? auth.getName() : "guest";
        Customer customer = customerService.findByName(username)
                .orElseGet(() -> customerService.save(Customer.builder()
                        .name(username)
                        .customerSince(Calendar.getInstance())
                        .orders(new ArrayList<>())
                        .build()));

        Product product = opt.get();
        Order order = Order.builder()
                .date(Calendar.getInstance())
                .customer(customer)
                .orderLines(new ArrayList<>())
                .build();
        OrderLine line = OrderLine.builder()
                .order(order)
                .product(product)
                .amount(qty)
                .purchasePrice(product.getPrice())
                .build();
        order.getOrderLines().add(line);
        Order saved = orderService.save(order);
        return "redirect:/order/" + saved.getId();
    }
}
