package K23CNT2_NguyenCongQuyenAnh_2310900006.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "ncqa_feedback")
@Data
public class NcqaFeedback {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name")
    private String name;

    @Column(name = "email")
    private String email;

    @Column(name = "subject")
    private String subject; // Chủ đề

    @Column(name = "message", columnDefinition = "TEXT")
    private String message; // Nội dung góp ý

    @Column(name = "created_at")
    private LocalDateTime createdAt = LocalDateTime.now(); // Ngày gửi

    @Column(name = "is_read")
    private Boolean isRead = false; // Trạng thái đã xem hay chưa
}