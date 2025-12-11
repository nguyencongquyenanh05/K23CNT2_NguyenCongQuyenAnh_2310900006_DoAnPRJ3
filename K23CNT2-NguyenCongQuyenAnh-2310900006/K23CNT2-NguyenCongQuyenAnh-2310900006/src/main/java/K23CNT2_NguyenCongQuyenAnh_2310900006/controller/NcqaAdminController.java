package K23CNT2_NguyenCongQuyenAnh_2310900006.controller;

import K23CNT2_NguyenCongQuyenAnh_2310900006.entity.*;
import K23CNT2_NguyenCongQuyenAnh_2310900006.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/admin")
public class NcqaAdminController {

    @Autowired private NcqaProductRepository productRepo;
    @Autowired private NcqaUserRepository userRepo;
    @Autowired private NcqaVoucherRepository voucherRepo;
    @Autowired private NcqaOrderRepository orderRepo;
    @Autowired private NcqaOrderDetailRepository orderDetailRepo;
    @Autowired private NcqaArticleRepository articleRepo;
    @Autowired private NcqaTaskRepository taskRepo;
    @Autowired private NcqaBannerRepository bannerRepo;
    @Autowired private NcqaFeedbackRepository feedbackRepo; // THÊM REPO FEEDBACK
    @Autowired private PasswordEncoder passwordEncoder;

    // --- DASHBOARD TỔNG HỢP ---
    @GetMapping("")
    public String adminDashboard(Model model) {
        model.addAttribute("products", productRepo.findAll());
        List<NcqaUser> staffList = userRepo.findAll().stream()
                .filter(u -> "STAFF".equals(u.getRole())).collect(Collectors.toList());
        model.addAttribute("staffs", staffList);
        model.addAttribute("vouchers", voucherRepo.findAll());
        model.addAttribute("accounts", userRepo.findAll());
        model.addAttribute("orders", orderRepo.findAllByOrderByCreatedAtDesc());
        model.addAttribute("articles", articleRepo.findAll());
        model.addAttribute("tasks", taskRepo.findAll());
        model.addAttribute("banners", bannerRepo.findAll());
        model.addAttribute("feedbacks", feedbackRepo.findAllByOrderByCreatedAtDesc()); // THÊM FEEDBACK

        return "Admin/ncqa-admin";
    }

    // ================= 1. SẢN PHẨM & KHO =================
    @PostMapping("/product/save")
    public String saveProduct(@ModelAttribute NcqaProduct product) {
        if(product.getQuantity() == null) product.setQuantity(100);
        productRepo.save(product);
        return "redirect:/admin?tab=products";
    }

    @PostMapping("/inventory/update")
    public String updateInventory(@RequestParam Long id, @RequestParam Integer quantity) {
        Optional<NcqaProduct> p = productRepo.findById(id);
        if(p.isPresent()) {
            NcqaProduct product = p.get();
            product.setQuantity(quantity);
            productRepo.save(product);
        }
        return "redirect:/admin?tab=inventory";
    }

    @GetMapping("/product/delete/{id}")
    public String deleteProduct(@PathVariable Long id) {
        if(productRepo.existsById(id)) productRepo.deleteById(id);
        return "redirect:/admin?tab=products";
    }

    // ================= 2. ĐƠN HÀNG (CÓ TRỪ KHO) =================
    @GetMapping("/order/update/{id}/{status}")
    public String updateOrderStatus(@PathVariable Long id, @PathVariable Integer status) {
        Optional<NcqaOrder> orderOpt = orderRepo.findById(id);

        if(orderOpt.isPresent()) {
            NcqaOrder order = orderOpt.get();
            int oldStatus = order.getStatus();

            // LOGIC TRỪ KHO
            if (oldStatus == 0 && status == 1) {
                List<NcqaOrderDetail> details = orderDetailRepo.findByOrder(order);
                for (NcqaOrderDetail detail : details) {
                    NcqaProduct p = detail.getProduct();
                    if (p != null) {
                        int newStock = p.getQuantity() - detail.getQuantity();
                        if (newStock < 0) newStock = 0;
                        p.setQuantity(newStock);
                        productRepo.save(p);
                    }
                }
            }

            // LOGIC HOÀN KHO
            if (status == 4 && oldStatus >= 1) {
                List<NcqaOrderDetail> details = orderDetailRepo.findByOrder(order);
                for (NcqaOrderDetail detail : details) {
                    NcqaProduct p = detail.getProduct();
                    if (p != null) {
                        p.setQuantity(p.getQuantity() + detail.getQuantity());
                        productRepo.save(p);
                    }
                }
            }

            order.setStatus(status);
            orderRepo.save(order);
        }
        return "redirect:/admin?tab=orders";
    }

    // ================= 3. BANNER QUẢNG CÁO =================
    @PostMapping("/banner/save")
    public String saveBanner(@ModelAttribute NcqaBanner banner) {
        if (banner.getActive() == null) banner.setActive(true);
        bannerRepo.save(banner);
        return "redirect:/admin?tab=banners";
    }
    @GetMapping("/banner/delete/{id}")
    public String deleteBanner(@PathVariable Long id) {
        bannerRepo.deleteById(id);
        return "redirect:/admin?tab=banners";
    }

    // ================= 4. TIN TỨC / BÀI VIẾT =================
    @PostMapping("/article/save")
    public String saveArticle(@ModelAttribute NcqaArticle article) {
        article.setCreatedAt(LocalDate.now());
        if(article.getAuthor() == null || article.getAuthor().isEmpty()) article.setAuthor("Admin");
        articleRepo.save(article);
        return "redirect:/admin?tab=news";
    }
    @GetMapping("/article/delete/{id}")
    public String deleteArticle(@PathVariable Long id) {
        if(articleRepo.existsById(id)) articleRepo.deleteById(id);
        return "redirect:/admin?tab=news";
    }

    // ================= 5. PHẢN HỒI (MỚI) =================
    @GetMapping("/feedback/mark-read/{id}")
    public String markFeedbackAsRead(@PathVariable Long id) {
        feedbackRepo.findById(id).ifPresent(f -> {
            f.setIsRead(true);
            feedbackRepo.save(f);
        });
        return "redirect:/admin?tab=feedbacks";
    }

    @GetMapping("/feedback/delete/{id}")
    public String deleteFeedback(@PathVariable Long id) {
        feedbackRepo.deleteById(id);
        return "redirect:/admin?tab=feedbacks";
    }

    // ================= 6. KHÁC (STAFF, VOUCHER, ACCOUNT, TASK) =================
    @PostMapping("/staff/save")
    public String saveStaff(@ModelAttribute NcqaUser staff) {
        staff.setRole("STAFF"); staff.setActive(true);
        if(staff.getId() == null) staff.setPassword(passwordEncoder.encode("123456"));
        else {
            NcqaUser old = userRepo.findById(staff.getId()).orElse(null);
            if(old != null) staff.setPassword(old.getPassword());
        }
        userRepo.save(staff); return "redirect:/admin?tab=staffs";
    }
    @GetMapping("/staff/delete/{id}") public String deleteStaff(@PathVariable Long id) { if(userRepo.existsById(id)) userRepo.deleteById(id); return "redirect:/admin?tab=staffs"; }

    @PostMapping("/voucher/save")
    public String saveVoucher(@ModelAttribute NcqaVoucher voucher) {
        if (voucher.getStatus() == null) voucher.setStatus(true);
        voucher.setCode(voucher.getCode().toUpperCase());
        voucherRepo.save(voucher); return "redirect:/admin?tab=vouchers";
    }
    @GetMapping("/voucher/delete/{id}") public String deleteVoucher(@PathVariable Long id) { if(voucherRepo.existsById(id)) voucherRepo.deleteById(id); return "redirect:/admin?tab=vouchers"; }

    @PostMapping("/account/save")
    public String saveAccount(@ModelAttribute NcqaUser user) {
        if (user.getId() == null) user.setPassword(passwordEncoder.encode(user.getPassword()));
        else {
            NcqaUser old = userRepo.findById(user.getId()).orElse(null);
            if (old != null && (user.getPassword() == null || user.getPassword().isEmpty())) user.setPassword(old.getPassword());
            else user.setPassword(passwordEncoder.encode(user.getPassword()));
        }
        userRepo.save(user); return "redirect:/admin?tab=accounts";
    }
    @GetMapping("/account/delete/{id}") public String deleteAccount(@PathVariable Long id) { if(userRepo.existsById(id)) userRepo.deleteById(id); return "redirect:/admin?tab=accounts"; }

    @PostMapping("/task/save")
    public String saveTask(@ModelAttribute NcqaTask task) {
        if(task.getStatus() == null) task.setStatus("Pending");
        taskRepo.save(task); return "redirect:/admin?tab=tasks";
    }
    @GetMapping("/task/delete/{id}") public String deleteTask(@PathVariable Long id) { taskRepo.deleteById(id); return "redirect:/admin?tab=tasks"; }
}