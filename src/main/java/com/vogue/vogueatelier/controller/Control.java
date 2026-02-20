package com.vogue.vogueatelier.controller;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import com.vogue.vogueatelier.model.CartItem;
import com.vogue.vogueatelier.model.Order;
import com.vogue.vogueatelier.model.OrderItem;
import com.vogue.vogueatelier.model.PasswordResetOtp;
import com.vogue.vogueatelier.model.Product;
import com.vogue.vogueatelier.model.User;
import com.vogue.vogueatelier.model.UserSubscription;
import com.vogue.vogueatelier.repository.OrderRepository;
import com.vogue.vogueatelier.repository.PasswordResetOtpRepository;
import com.vogue.vogueatelier.repository.UserRepository;
import com.vogue.vogueatelier.repository.UserSubscriptionRepository;
import com.vogue.vogueatelier.service.ProductService;

import jakarta.servlet.http.HttpSession;

@Controller
public class Control {
	@Autowired
	private OtpService otpService;

	@Autowired
	private PasswordResetOtpRepository otpResetRepository;
    @Autowired
    private ProductService service;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private UserSubscriptionRepository subRepo;

    @Autowired
    private OrderRepository orderRepository;

    // ===================== GLOBAL ATTRIBUTE =====================

    @ModelAttribute
    public void addCommonAttributes(Model model) {
        model.addAttribute("showShopIcons", true);
    }

    // ===================== BASIC PAGES =====================

    @GetMapping("/")
    public String root() { return "login"; }

    @GetMapping("/home")
    public String homePage() { return "home"; }

    @GetMapping("/index")
    public String shop(Model model) {
        List<Product> all = service.getProducts();

        // Pick ~3-4 from each category then shuffle, limit to 10
        List<Product> women = all.stream()
                .filter(p -> p.getCategory().toLowerCase().contains("women"))
                .collect(java.util.stream.Collectors.toList());
        List<Product> men = all.stream()
                .filter(p -> p.getCategory().toLowerCase().contains("men"))
                .collect(java.util.stream.Collectors.toList());
        List<Product> accessories = all.stream()
                .filter(p -> !p.getCategory().toLowerCase().contains("women")
                          && !p.getCategory().toLowerCase().contains("men"))
                .collect(java.util.stream.Collectors.toList());

        java.util.Collections.shuffle(women);
        java.util.Collections.shuffle(men);
        java.util.Collections.shuffle(accessories);

        List<Product> mixed = new ArrayList<>();
        mixed.addAll(women.stream().limit(4).toList());
        mixed.addAll(men.stream().limit(3).toList());
        mixed.addAll(accessories.stream().limit(3).toList());

        java.util.Collections.shuffle(mixed);

        model.addAttribute("products", mixed);
        return "index";
    }

    @GetMapping("/laundry")
    public String laundry() { return "laundry"; }

    @GetMapping("/signup")
    public String signUp() { return "signup"; }

    @GetMapping("/login")
    public String loginPage() { return "login"; }

    // ===================== PROFILE =====================

    @GetMapping("/profile")
    public String profile(Model model, @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) return "redirect:/login";
        User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
        if (user == null) return "redirect:/home";
        UserSubscription subscription = subRepo.findTopByUserOrderByStartDateDesc(user);
        model.addAttribute("user", user);
        model.addAttribute("subscription", subscription);
        return "profile";
    }

    // ===================== CATEGORY =====================

    @GetMapping("/category/{type}")
    public String category(@PathVariable String type, Model model) {
        List<Product> allProducts = service.getProducts();
        List<Product> filtered = allProducts.stream()
                .filter(p -> p.getCategory().toLowerCase().contains(type.toLowerCase()))
                .toList();
        model.addAttribute("products", filtered);
        model.addAttribute("categoryName", type.toUpperCase());

        String heroImage = switch (type.toLowerCase()) {
            case "men"   -> "https://images.unsplash.com/photo-1490578474895-699cd4e2cf59?w=1600&h=900&fit=crop";
            case "women" -> "https://images.unsplash.com/photo-1483985988355-763728e1935b?w=1600&h=900&fit=crop";
            default      -> "https://images.unsplash.com/photo-1490481651871-ab68de25d43d?w=1600&h=900&fit=crop";
        };
        model.addAttribute("heroImage", heroImage);
        return "category";
    }

    // ===================== CART — ADD =====================

    @PostMapping("/add-to-cart")
    public String addToCart(@RequestParam int id,
                            @RequestParam String title,
                            @RequestParam double price,
                            @RequestParam String thumbnail,
                            @RequestParam(defaultValue = "") String category,
                            @RequestParam(defaultValue = "1") int quantity,
                            HttpSession session) {

        List<CartItem> cart = getCart(session);

        // If item already exists, increase quantity
        boolean found = false;
        for (CartItem item : cart) {
            if (item.getId() == id) {
                item.setQuantity(item.getQuantity() + quantity);
                found = true;
                break;
            }
        }

        if (!found) {
            CartItem item = new CartItem();
            item.setId(id);
            item.setTitle(title);
            item.setPrice(price);
            item.setThumbnail(thumbnail);
            item.setCategory(category);
            item.setQuantity(quantity);
            cart.add(item);
        }

        session.setAttribute("cart", cart);
        return "redirect:/cart";
    }

    // ===================== CART — VIEW =====================

    @GetMapping("/cart")
    public String viewCart(HttpSession session, Model model,
                           @AuthenticationPrincipal UserDetails userDetails) {

        List<CartItem> cart = getCart(session);
        model.addAttribute("cartItems", cart);

        // Cart totals for Thymeleaf
        double subtotal = cart.stream().mapToDouble(CartItem::getLineTotal).sum();
        double tax = subtotal * 0.08;
        double total = subtotal + tax;
        model.addAttribute("subtotal", String.format("%.2f", subtotal));
        model.addAttribute("tax", String.format("%.2f", tax));
        model.addAttribute("total", String.format("%.2f", total));

        // Order history
        if (userDetails != null) {
            User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
            if (user != null) {
                List<Order> orders = orderRepository.findByUserOrderByCreatedAtDesc(user);
                model.addAttribute("orderHistory", orders);
            }
        }

        return "cart";
    }

    // ===================== CART — UPDATE QUANTITY =====================

    @PostMapping("/cart/update-qty")
    @ResponseBody
    public Map<String, Object> updateQty(@RequestParam int productId,
                                         @RequestParam int delta,
                                         HttpSession session) {
        List<CartItem> cart = getCart(session);
        for (CartItem item : cart) {
            if (item.getId() == productId) {
                int newQty = item.getQuantity() + delta;
                if (newQty <= 0) {
                    cart.remove(item);
                    session.setAttribute("cart", cart);
                    return Map.of("qty", 0, "lineTotal", 0.0, "removed", true,
                            "cartTotal", calcTotal(cart));
                }
                item.setQuantity(newQty);
                session.setAttribute("cart", cart);
                return Map.of("qty", newQty, "lineTotal", item.getLineTotal(),
                        "removed", false, "cartTotal", calcTotal(cart));
            }
        }
        return Map.of("error", "Item not found");
    }

    // ===================== CART — REMOVE =====================

    @PostMapping("/cart/remove")
    @ResponseBody
    public Map<String, Object> removeFromCart(@RequestParam int productId,
                                               HttpSession session) {
        List<CartItem> cart = getCart(session);
        cart.removeIf(item -> item.getId() == productId);
        session.setAttribute("cart", cart);
        return Map.of("success", true, "cartTotal", calcTotal(cart),
                "cartCount", cart.size());
    }

    // ===================== ORDER — PLACE =====================

    @PostMapping("/order/place")
    @ResponseBody
    public Map<String, Object> placeOrder(
            @RequestParam String paymentMethod,
            @RequestParam(required = false) String cardLast4,
            @RequestParam(required = false) String cardHolder,
            @RequestParam(required = false) String upiId,
            @RequestParam(required = false) String promoCode,
            HttpSession session,
            @AuthenticationPrincipal UserDetails userDetails) {

        List<CartItem> cart = getCart(session);
        if (cart.isEmpty()) return Map.of("success", false, "message", "Cart is empty");

        double subtotal = cart.stream().mapToDouble(CartItem::getLineTotal).sum();
        double discount = 0;
        if ("SAVE10".equalsIgnoreCase(promoCode)) { discount = subtotal * 0.10; subtotal -= discount; }
        double tax = subtotal * 0.08;
        double total = subtotal + tax;

        Order order = new Order();
        order.setStatus("PLACED");
        order.setPaymentMethod(paymentMethod.toUpperCase());
        order.setPaymentStatus("COD".equalsIgnoreCase(paymentMethod) ? "PENDING" : "PAID");
        order.setSubtotal(subtotal);
        order.setTax(tax);
        order.setTotal(total);
        order.setDiscount(discount);
        order.setPromoCode(promoCode);
        if (cardLast4 != null) order.setCardLast4(cardLast4);
        if (cardHolder != null) order.setCardHolder(cardHolder);
        if (upiId != null) order.setUpiId(upiId);

        // Link to user if logged in
        if (userDetails != null) {
            userRepository.findByEmail(userDetails.getUsername()).ifPresent(order::setUser);
        }

        // Add items
        for (CartItem ci : cart) {
            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setProductId(ci.getId());
            oi.setTitle(ci.getTitle());
            oi.setThumbnail(ci.getThumbnail());
            oi.setCategory(ci.getCategory());
            oi.setPrice(ci.getPrice());
            oi.setQuantity(ci.getQuantity());
            oi.setLineTotal(ci.getLineTotal());
            order.getItems().add(oi);
        }

        Order saved = orderRepository.save(order);

        // Clear cart
        session.setAttribute("cart", new ArrayList<>());
        session.setAttribute("lastOrderId", saved.getId());

        return Map.of("success", true, "orderId", saved.getId(),
                "total", String.format("%.2f", total),
                "paymentStatus", order.getPaymentStatus());
    }

    // ===================== ORDER — CANCEL =====================

    @PostMapping("/order/cancel")
    @ResponseBody
    public Map<String, Object> cancelOrder(@RequestParam Long orderId,
                                            @RequestParam String reason,
                                            @AuthenticationPrincipal UserDetails userDetails) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) return Map.of("success", false, "message", "Order not found");

        boolean wasPaid = "PAID".equals(order.getPaymentStatus());
        order.setStatus("CANCELLED");
        order.setCancelReason(reason);
        if (wasPaid) order.setPaymentStatus("REFUNDED");
        orderRepository.save(order);

        return Map.of("success", true,
                "wasPaid", wasPaid,
                "paymentMethod", order.getPaymentMethod());
    }

    // ===================== ORDER — REORDER =====================

    @PostMapping("/order/reorder")
    public String reorder(@RequestParam Long orderId,
                          HttpSession session) {
        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) return "redirect:/cart";

        List<CartItem> cart = getCart(session);
        for (OrderItem oi : order.getItems()) {
            boolean found = false;
            for (CartItem ci : cart) {
                if (ci.getId() == oi.getProductId()) {
                    ci.setQuantity(ci.getQuantity() + oi.getQuantity());
                    found = true; break;
                }
            }
            if (!found) {
                CartItem ci = new CartItem();
                ci.setId(oi.getProductId());
                ci.setTitle(oi.getTitle());
                ci.setPrice(oi.getPrice());
                ci.setThumbnail(oi.getThumbnail());
                ci.setCategory(oi.getCategory());
                ci.setQuantity(oi.getQuantity());
                cart.add(ci);
            }
        }
        session.setAttribute("cart", cart);
        return "redirect:/cart";
    }

    // ===================== SEARCH =====================


    @GetMapping("/search")
    public String search(@RequestParam(defaultValue = "") String keyword, Model model) {
        String kw = keyword.trim().toLowerCase();
        List<Product> filtered = kw.isEmpty()
                ? service.getProducts()
                : service.getProducts().stream()
                    .filter(p ->
                        p.getTitle().toLowerCase().contains(kw) ||
                        p.getCategory().toLowerCase().contains(kw) ||
                        (p.getDescription() != null && p.getDescription().toLowerCase().contains(kw))
                    )
                    .toList();
        model.addAttribute("products", filtered);
        model.addAttribute("keyword", keyword);
        model.addAttribute("resultCount", filtered.size());
        return "search";
    }

    // ===================== SIGNUP =====================

    @PostMapping("/signup")
    public String registerUser(@ModelAttribute User user, Model model) {
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            model.addAttribute("error", "Email already registered");
            return "signup";
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userRepository.save(user);
        return "redirect:/login";
    }

    // ===================== SUBSCRIPTION =====================

    @PostMapping("/subscribe")
    @ResponseBody
    public Map<String, String> subscribe(@RequestParam("plan") String planName,
                                         @AuthenticationPrincipal UserDetails userDetails) {
        if (userDetails == null) return Map.of("status", "error");
        User user = userRepository.findByEmail(userDetails.getUsername()).orElse(null);
        if (user == null) return Map.of("status", "error");

        UserSubscription sub = new UserSubscription();
        sub.setUser(user);
        sub.setPlanName(planName);
        sub.setStartDate(LocalDate.now());
        sub.setStatus("ACTIVE");
        subRepo.save(sub);
        return Map.of("status", "success");
    }

    // ===================== DEBUG =====================

    @GetMapping("/debug-products")
    @ResponseBody
    public List<Product> debugProducts() { return service.getProducts(); }

    // ===================== HELPERS =====================

    @SuppressWarnings("unchecked")
    private List<CartItem> getCart(HttpSession session) {
        List<CartItem> cart = (List<CartItem>) session.getAttribute("cart");
        if (cart == null) { cart = new ArrayList<>(); session.setAttribute("cart", cart); }
        return cart;
    }

    private Map<String, Object> calcTotal(List<CartItem> cart) {
        double subtotal = cart.stream().mapToDouble(CartItem::getLineTotal).sum();
        double tax = subtotal * 0.08;
        return Map.of("subtotal", String.format("%.2f", subtotal),
                "tax", String.format("%.2f", tax),
                "total", String.format("%.2f", subtotal + tax),
                "count", cart.size());
    }
 // ===================== FORGOT PASSWORD =====================

    @PostMapping("/forgot-password")
    @ResponseBody
    public Map<String, String> forgotPassword(@RequestParam String email) {
        if (userRepository.findByEmail(email).isEmpty()) {
            return Map.of("status", "error", "message", "Email not found.");
        }
        otpService.generateAndSendOtp(email);
        return Map.of("status", "success", "message", "OTP sent to your email.");
    }

    @PostMapping("/reset-password")
    @ResponseBody
    public Map<String, String> resetPassword(@RequestParam String email,
                                              @RequestParam String otp,
                                              @RequestParam String newPassword) 
    {
        boolean valid = otpService.verifyOtp(email, otp);
        if (!valid) 
        {
            return Map.of("status", "error", "message", "Invalid or expired OTP.");
        }
        User user = userRepository.findByEmail(email).get();
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
        return Map.of("status", "success", "message", "Password reset successful.");
    }
    @GetMapping("/map")
    public String map() { return "map"; }
}
