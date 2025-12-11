package K23CNT2_NguyenCongQuyenAnh_2310900006.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "ncqa_orders")
@Data
public class NcqaOrder {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private NcqaUser user; // Người đặt hàng

    private String customerName;
    private String phone;
    private String address;
    private Double totalPrice;

    // Trạng thái: 0=Mới, 1=Đóng gói, 2=Đang giao, 3=Hoàn thành, 4=Hủy
    @Column(name = "status")
    private Integer status = 0;

    @Column(name = "payment_method")
    private String paymentMethod; // COD hoặc BANK

    private LocalDateTime createdAt = LocalDateTime.now();

    // Helper hiển thị tên trạng thái ra view (nếu cần)
    public String getStatusName() {
        switch (status) {
            case 0: return "Chờ xử lý";
            case 1: return "Đang đóng gói";
            case 2: return "Đang vận chuyển";
            case 3: return "Hoàn thành";
            case 4: return "Đã hủy";
            default: return "Không rõ";
        }
    }
    // ... Giữ nguyên các phần cũ ...

    // --- THÊM 2 CỘT NÀY CHO PHẦN ĐÁNH GIÁ ---
    @Column(name = "rating")
    private Integer rating; // Số sao (1-5)

    @Column(name = "review_text", columnDefinition = "TEXT")
    private String reviewText; // Lời nhận xét
}