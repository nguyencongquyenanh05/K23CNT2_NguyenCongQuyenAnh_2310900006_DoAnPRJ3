package K23CNT2_NguyenCongQuyenAnh_2310900006.controller;

import K23CNT2_NguyenCongQuyenAnh_2310900006.entity.NcqaOrder;
import K23CNT2_NguyenCongQuyenAnh_2310900006.entity.NcqaOrderDetail;
import K23CNT2_NguyenCongQuyenAnh_2310900006.entity.NcqaProduct;
import K23CNT2_NguyenCongQuyenAnh_2310900006.entity.NcqaUser;
import K23CNT2_NguyenCongQuyenAnh_2310900006.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/staff")
public class NcqaStaffController {

    @Autowired private NcqaTaskRepository taskRepo;
    @Autowired private NcqaUserRepository userRepo;
    @Autowired private NcqaOrderRepository orderRepo;

    // Inject thêm 2 Repo này để xử lý Trừ Kho/Hoàn Kho
    @Autowired private NcqaProductRepository productRepo;
    @Autowired private NcqaOrderDetailRepository orderDetailRepo;

    // --- 1. TRANG CÔNG VIỆC (VIỆC CỦA TÔI) ---
    @GetMapping("/tasks")
    public String myTasks(Model model) {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        Optional<NcqaUser> staff = userRepo.findByUsername(username);

        if (staff.isPresent()) {
            model.addAttribute("myTasks", taskRepo.findByStaffOrderByDeadlineAsc(staff.get()));
            return "Staff/ncqa-staff-tasks";
        }
        return "redirect:/login";
    }

    // Báo cáo hoàn thành công việc
    @GetMapping("/task/done/{id}")
    public String completeTask(@PathVariable Long id) {
        taskRepo.findById(id).ifPresent(t -> {
            t.setStatus("Done");
            taskRepo.save(t);
        });
        return "redirect:/staff/tasks";
    }

    // --- 2. TRANG XỬ LÝ ĐƠN HÀNG (DÀNH CHO STAFF) ---
    @GetMapping("/orders")
    public String staffOrders(Model model) {
        // Lấy tất cả đơn hàng mới nhất
        model.addAttribute("orders", orderRepo.findAllByOrderByCreatedAtDesc());
        return "Staff/ncqa-staff-orders";
    }

    // --- 3. LOGIC CẬP NHẬT TRẠNG THÁI + QUẢN LÝ KHO ---
    @GetMapping("/order/update/{id}/{status}")
    public String updateOrderStatus(@PathVariable Long id, @PathVariable Integer status) {
        Optional<NcqaOrder> orderOpt = orderRepo.findById(id);

        if(orderOpt.isPresent()) {
            NcqaOrder order = orderOpt.get();
            int oldStatus = order.getStatus();

            // LOGIC 1: TRỪ KHO (Khi chuyển từ 'Chờ xử lý' -> 'Đóng gói')
            if (oldStatus == 0 && status == 1) {
                List<NcqaOrderDetail> details = orderDetailRepo.findByOrder(order);
                for (NcqaOrderDetail detail : details) {
                    NcqaProduct p = detail.getProduct();
                    if (p != null) {
                        int newStock = p.getQuantity() - detail.getQuantity();
                        if (newStock < 0) newStock = 0; // Đảm bảo không bị âm
                        p.setQuantity(newStock);
                        productRepo.save(p); // Lưu lại số lượng mới
                    }
                }
            }

            // LOGIC 2: HOÀN KHO (Nếu Hủy đơn - Status 4)
            // Chỉ hoàn kho nếu đơn hàng đã từng trừ kho (tức là đã qua bước đóng gói: oldStatus >= 1)
            if (status == 4 && oldStatus >= 1) {
                List<NcqaOrderDetail> details = orderDetailRepo.findByOrder(order);
                for (NcqaOrderDetail detail : details) {
                    NcqaProduct p = detail.getProduct();
                    if (p != null) {
                        p.setQuantity(p.getQuantity() + detail.getQuantity()); // Cộng lại số lượng
                        productRepo.save(p);
                    }
                }
            }

            // Cập nhật trạng thái mới cho đơn hàng
            order.setStatus(status);
            orderRepo.save(order);
        }
        return "redirect:/staff/orders";
    }
}