package K23CNT2_NguyenCongQuyenAnh_2310900006.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "ncqa_user") // Tên bảng trong Database
@Data // Lombok tự sinh Getter/Setter
public class NcqaUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username", unique = true, nullable = false)
    private String username;

    @Column(name = "password", nullable = false)
    private String password;

    @Column(name = "full_name")
    private String fullName;

    @Column(name = "email")
    private String email;

    @Column(name = "role")
    private String role; // Lưu quyền hạn: "ADMIN", "USER", "STAFF"

    @Column(name = "active")
    private Boolean active = true; // true: Hoạt động, false: Bị khóa

    // --- QUAN HỆ NHIỀU - NHIỀU VỚI VOUCHER ---
    // (Một người có thể lưu nhiều mã, một mã được nhiều người lưu)
    // FetchType.EAGER: Để khi lấy User thì lấy luôn danh sách voucher (tránh lỗi Lazy loading)
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_vouchers", // Tên bảng trung gian tự tạo
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "voucher_id")
    )
    private Set<NcqaVoucher> savedVouchers = new HashSet<>();
}