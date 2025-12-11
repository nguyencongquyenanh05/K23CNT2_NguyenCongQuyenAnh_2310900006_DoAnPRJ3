package K23CNT2_NguyenCongQuyenAnh_2310900006.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

@Entity
@Table(name = "ncqa_voucher")
@Data
public class NcqaVoucher {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "code", unique = true, nullable = false)
    private String code; // Mã code (VD: SALE50)

    @Column(name = "discount")
    private Double discount; // Số tiền giảm (VD: 50000)

    @Column(name = "expiration_date")
    @DateTimeFormat(pattern = "yyyy-MM-dd") // Định dạng ngày để nhập từ form
    private LocalDate expirationDate;

    @Column(name = "status")
    private Boolean status = true; // true: Đang hoạt động, false: Hết hạn/Khóa
}