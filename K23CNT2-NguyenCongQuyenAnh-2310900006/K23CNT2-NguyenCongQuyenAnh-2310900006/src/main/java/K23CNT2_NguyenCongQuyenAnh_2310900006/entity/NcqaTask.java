package K23CNT2_NguyenCongQuyenAnh_2310900006.entity;

import jakarta.persistence.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

@Entity
@Table(name = "ncqa_tasks")
@Data
public class NcqaTask {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;       // Tên công việc
    private String description; // Mô tả chi tiết

    @Column(name = "deadline")
    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate deadline; // Hạn chót

    private String status = "Pending"; // Pending (Mới), Doing (Đang làm), Done (Xong)

    // Liên kết: Công việc này giao cho Nhân viên nào?
    @ManyToOne
    @JoinColumn(name = "staff_id")
    private NcqaUser staff;
}