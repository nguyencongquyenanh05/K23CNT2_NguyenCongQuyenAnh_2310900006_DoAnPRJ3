package K23CNT2_NguyenCongQuyenAnh_2310900006.controller;

import K23CNT2_NguyenCongQuyenAnh_2310900006.entity.*;
import K23CNT2_NguyenCongQuyenAnh_2310900006.repository.*;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
public class NcqaHomeController {

    @Autowired private NcqaUserRepository userRepo;
    @Autowired private NcqaProductRepository productRepo;
    @Autowired private NcqaVoucherRepository voucherRepo;
    @Autowired private NcqaOrderRepository orderRepo;
    @Autowired private NcqaOrderDetailRepository orderDetailRepo; // QUAN TRỌNG: Lưu chi tiết đơn
    @Autowired private NcqaFeedbackRepository feedbackRepo;
    @Autowired private NcqaArticleRepository articleRepo;
    @Autowired private NcqaTaskRepository taskRepo; // QUAN TRỌNG: Giao việc tự động
    @Autowired private NcqaBannerRepository bannerRepo; // QUAN TRỌNG: Lấy banner
    @Autowired private PasswordEncoder passwordEncoder;

    // ================== 1. TRANG CHỦ & HỆ THỐNG ==================
    @GetMapping("/")
    public String ncqaIndex(Model model) {
        model.addAttribute("appName", "Ncqa Shop");
        model.addAttribute("products", productRepo.findAll());

        // Lấy danh sách banner hoạt động
        model.addAttribute("banners", bannerRepo.findByActiveTrue());

        return "Home/ncqa-home";
    }

    // ================== 2. ĐĂNG NHẬP / ĐĂNG KÝ ==================
    @GetMapping("/login") public String showLoginForm() { return "Login/ncqa-login"; }

    @GetMapping("/register")
    public String showRegisterForm(Model model) {
        model.addAttribute("user", new NcqaUser());
        return "Login/ncqa-register";
    }

    @PostMapping("/register")
    public String processRegister(@ModelAttribute NcqaUser user) {
        if(userRepo.findByUsername(user.getUsername()).isPresent()) return "redirect:/register?error=exists";
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("USER");
        user.setActive(true);
        userRepo.save(user);
        return "redirect:/login?success=true";
    }

    // ================== 3. QUẢN LÝ TÀI KHOẢN (PROFILE) ==================
    @GetMapping("/profile")
    public String userProfile(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Optional<NcqaUser> userOpt = userRepo.findByUsername(auth.getName());
        userOpt.ifPresent(u -> model.addAttribute("user", u));
        return "Login/ncqa-profile";
    }

    @GetMapping("/profile/edit")
    public String editProfile(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Optional<NcqaUser> user = userRepo.findByUsername(auth.getName());
        if(user.isPresent()) {
            model.addAttribute("user", user.get());
            return "Login/ncqa-profile-edit";
        }
        return "redirect:/login";
    }

    @PostMapping("/profile/save")
    public String saveProfile(@ModelAttribute NcqaUser updatedUser) {
        Optional<NcqaUser> existingUserOpt = userRepo.findById(updatedUser.getId());
        if (existingUserOpt.isPresent()) {
            NcqaUser existingUser = existingUserOpt.get();
            existingUser.setFullName(updatedUser.getFullName());
            existingUser.setEmail(updatedUser.getEmail());
            userRepo.save(existingUser);
        }
        return "redirect:/profile";
    }

    // ================== 4. KHUYẾN MÃI & VOUCHER ==================
    @GetMapping("/promotions")
    public String showPromotions(Model model) {
        model.addAttribute("vouchers", voucherRepo.findAll());
        model.addAttribute("myVouchers", new ArrayList<>());
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
            userRepo.findByUsername(auth.getName()).ifPresent(u -> model.addAttribute("myVouchers", u.getSavedVouchers()));
        }
        return "Home/ncqa-promotions";
    }

    @GetMapping("/voucher/save/{id}")
    public String saveVoucher(@PathVariable("id") Long voucherId) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        Optional<NcqaUser> userOpt = userRepo.findByUsername(auth.getName());
        Optional<NcqaVoucher> voucherOpt = voucherRepo.findById(voucherId);
        if (userOpt.isPresent() && voucherOpt.isPresent()) {
            NcqaUser user = userOpt.get();
            user.getSavedVouchers().add(voucherOpt.get());
            userRepo.save(user);
            return "redirect:/promotions?success=saved";
        }
        return "redirect:/login";
    }

    // ================== 5. GIỎ HÀNG (CART) ==================
    @GetMapping("/cart/add/{id}")
    public String addToCart(@PathVariable("id") Long id, HttpSession session) {
        List<NcqaCartItem> cart = (List<NcqaCartItem>) session.getAttribute("cart");
        if (cart == null) cart = new ArrayList<>();

        boolean found = false;
        for (NcqaCartItem item : cart) {
            if (item.getProductId().equals(id)) {
                item.setQuantity(item.getQuantity() + 1);
                found = true; break;
            }
        }

        if (!found) {
            Optional<NcqaProduct> p = productRepo.findById(id);
            if (p.isPresent()) {
                NcqaProduct pr = p.get();
                cart.add(new NcqaCartItem(pr.getId(), pr.getName(), pr.getPrice(), 1, pr.getImage()));
            }
        }
        session.setAttribute("cart", cart);
        return "redirect:/cart";
    }

    // --- XỬ LÝ ÁP DỤNG VOUCHER ---
    @PostMapping("/cart/apply-voucher")
    public String applyVoucher(@RequestParam("code") String code, HttpSession session) {
        if (code == null || code.trim().isEmpty()) {
            return "redirect:/cart";
        }

        String fixedCode = code.trim().toUpperCase();

        Optional<NcqaVoucher> voucherOpt = voucherRepo.findAll().stream()
                .filter(v -> v.getCode().equals(fixedCode) && v.getStatus())
                .findFirst();

        if (voucherOpt.isPresent()) {
            NcqaVoucher voucher = voucherOpt.get();
            if (voucher.getExpirationDate().isAfter(java.time.LocalDate.now()) ||
                    voucher.getExpirationDate().isEqual(java.time.LocalDate.now())) {

                session.setAttribute("discount", voucher.getDiscount());
                session.setAttribute("voucherCode", voucher.getCode());
                return "redirect:/cart?success=voucher_applied";
            } else {
                return "redirect:/cart?error=voucher_expired";
            }
        }
        return "redirect:/cart?error=voucher_invalid";
    }

    @GetMapping("/cart/clear-voucher")
    public String clearVoucher(HttpSession session) {
        session.removeAttribute("discount");
        session.removeAttribute("voucherCode");
        return "redirect:/cart";
    }

    @GetMapping("/cart")
    public String viewCart(Model model, HttpSession session) {
        List<NcqaCartItem> cart = (List<NcqaCartItem>) session.getAttribute("cart");
        if (cart == null) cart = new ArrayList<>();
        double total = cart.stream().mapToDouble(NcqaCartItem::getTotalPrice).sum();

        Double discount = (Double) session.getAttribute("discount");
        if (discount == null) discount = 0.0;

        double finalTotal = total - discount;
        if (finalTotal < 0) finalTotal = 0;

        model.addAttribute("cartItems", cart);
        model.addAttribute("subTotal", total);
        model.addAttribute("discount", discount);
        model.addAttribute("totalAmount", finalTotal);
        model.addAttribute("voucherCode", session.getAttribute("voucherCode"));

        return "Home/ncqa-cart";
    }

    @GetMapping("/cart/remove/{id}")
    public String removeFromCart(@PathVariable("id") Long id, HttpSession session) {
        List<NcqaCartItem> cart = (List<NcqaCartItem>) session.getAttribute("cart");
        if (cart != null) {
            cart.removeIf(item -> item.getProductId().equals(id));
            session.setAttribute("cart", cart);
        }
        return "redirect:/cart";
    }

    // ================== 6. THANH TOÁN & ĐẶT HÀNG ==================

    @GetMapping("/cart/checkout")
    public String showPaymentForm(HttpSession session, Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth.getName().equals("anonymousUser")) {
            return "redirect:/login";
        }

        List<NcqaCartItem> cart = (List<NcqaCartItem>) session.getAttribute("cart");
        if (cart == null || cart.isEmpty()) return "redirect:/cart";

        userRepo.findByUsername(auth.getName()).ifPresent(user -> model.addAttribute("user", user));

        double total = cart.stream().mapToDouble(NcqaCartItem::getTotalPrice).sum();
        Double discount = (Double) session.getAttribute("discount");
        if (discount == null) discount = 0.0;
        double finalTotal = total - discount;
        if (finalTotal < 0) finalTotal = 0;

        model.addAttribute("totalAmount", finalTotal);
        return "Home/ncqa-payment";
    }

    @PostMapping("/cart/place-order")
    public String placeOrder(
            @RequestParam("customerName") String customerName,
            @RequestParam("phone") String phone,
            @RequestParam("address") String address,
            @RequestParam("paymentMethod") String paymentMethod,
            HttpSession session) {

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        List<NcqaCartItem> cart = (List<NcqaCartItem>) session.getAttribute("cart");

        if (cart != null && !cart.isEmpty()) {
            userRepo.findByUsername(auth.getName()).ifPresent(user -> {
                NcqaOrder order = new NcqaOrder();
                order.setUser(user);
                order.setCustomerName(customerName);
                order.setPhone(phone);
                order.setAddress(address);
                order.setPaymentMethod(paymentMethod);

                double total = cart.stream().mapToDouble(NcqaCartItem::getTotalPrice).sum();
                Double discount = (Double) session.getAttribute("discount");
                if (discount == null) discount = 0.0;
                double finalTotal = total - discount;
                if (finalTotal < 0) finalTotal = 0;

                order.setTotalPrice(finalTotal);
                order.setStatus(0); // 0 = Chờ xử lý

                orderRepo.save(order); // Lưu đơn hàng

                // Lưu chi tiết
                for (NcqaCartItem item : cart) {
                    NcqaOrderDetail detail = new NcqaOrderDetail();
                    detail.setOrder(order);
                    productRepo.findById(item.getProductId()).ifPresent(detail::setProduct);
                    detail.setQuantity(item.getQuantity());
                    detail.setPrice(item.getPrice());
                    orderDetailRepo.save(detail);
                }

                // Tự động giao việc cho nhân viên
                List<NcqaUser> staffList = userRepo.findAll().stream()
                        .filter(u -> "STAFF".equals(u.getRole()))
                        .collect(Collectors.toList());

                if (!staffList.isEmpty()) {
                    NcqaUser staffToAssign = staffList.get(0);

                    NcqaTask task = new NcqaTask();
                    task.setTitle("Giao đơn hàng #" + order.getId());
                    task.setDescription("Khách: " + customerName + "\nSĐT: " + phone + "\nĐ/C: " + address + "\nTổng tiền: " + finalTotal);
                    task.setDeadline(java.time.LocalDate.now().plusDays(1));
                    task.setStatus("Pending");
                    task.setStaff(staffToAssign);

                    taskRepo.save(task);
                }

                session.removeAttribute("cart");
                session.removeAttribute("discount");
                session.removeAttribute("voucherCode");
            });
        }
        return "redirect:/cart?success=true";
    }

    // --- ĐÁNH GIÁ ĐƠN HÀNG ---
    @PostMapping("/order/review")
    public String reviewOrder(@RequestParam Long orderId,
                              @RequestParam Integer rating,
                              @RequestParam String reviewText) {

        Optional<NcqaOrder> orderOpt = orderRepo.findById(orderId);
        if (orderOpt.isPresent()) {
            NcqaOrder order = orderOpt.get();
            if (order.getStatus() == 3) {
                order.setRating(rating);
                order.setReviewText(reviewText);
                orderRepo.save(order);
            }
        }
        return "redirect:/order-history";
    }

    // ================== 7. LỊCH SỬ ĐƠN HÀNG ==================
    @GetMapping("/order-history")
    public String orderHistory(Model model) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !auth.getName().equals("anonymousUser")) {
            userRepo.findByUsername(auth.getName()).ifPresent(user -> {
                model.addAttribute("user", user);
                model.addAttribute("orders", orderRepo.findByUserOrderByCreatedAtDesc(user));
            });
        }
        return "Home/ncqa-order-history";
    }

    // ================== 8. CÁC TRANG KHÁC ==================
    @GetMapping("/products")
    public String showProducts(Model model, @RequestParam(value = "category", required = false) String category,
                               @RequestParam(value = "priceRange", required = false) Integer priceRange) {
        List<NcqaProduct> products;
        Double min = 0.0; Double max = Double.MAX_VALUE;

        if (priceRange != null) {
            if (priceRange == 1) max = 100000.0;
            else if (priceRange == 2) { min = 100000.0; max = 500000.0; }
            else if (priceRange == 3) min = 500000.0;
        }

        if (category != null && !category.isEmpty() && !"ALL".equals(category)) {
            products = productRepo.findByCategoryAndPriceBetween(category, min, max);
            model.addAttribute("currentCategory", category);
        } else {
            products = productRepo.findByPriceBetween(min, max);
            model.addAttribute("currentCategory", "ALL");
        }
        model.addAttribute("products", products);
        model.addAttribute("currentPrice", priceRange);
        return "Home/ncqa-products";
    }

    @GetMapping("/product/{id}")
    public String productDetail(@PathVariable("id") Long id, Model model) {
        Optional<NcqaProduct> product = productRepo.findById(id);
        if (product.isPresent()) {
            model.addAttribute("product", product.get());
            return "Home/ncqa-product-detail";
        }
        return "redirect:/products";
    }

    @GetMapping("/news")
    public String showNews(Model model) {
        model.addAttribute("articles", articleRepo.findAll());
        model.addAttribute("hasMore", articleRepo.count() > 4);
        return "Home/ncqa-news";
    }

    @GetMapping("/news/detail/{id}")
    public String showNewsDetail(@PathVariable("id") Long id, Model model) {
        Optional<NcqaArticle> article = articleRepo.findById(id);
        if (article.isPresent()) {
            model.addAttribute("article", article.get());
            model.addAttribute("relatedArticles", articleRepo.findAll());
            return "Home/ncqa-news-detail";
        }
        return "redirect:/news";
    }

    @GetMapping("/services") public String showServices() { return "Home/ncqa-services"; }
    @GetMapping("/about") public String showAbout() { return "Home/ncqa-about"; }

    @GetMapping("/contact") public String showContact(Model model) {
        model.addAttribute("feedback", new NcqaFeedback());
        return "Home/ncqa-contact";
    }
    @PostMapping("/contact/send")
    public String sendFeedback(@ModelAttribute NcqaFeedback feedback) {
        feedback.setCreatedAt(java.time.LocalDateTime.now());
        feedback.setIsRead(false);
        feedbackRepo.save(feedback);
        return "redirect:/contact?success=true";
    }
}