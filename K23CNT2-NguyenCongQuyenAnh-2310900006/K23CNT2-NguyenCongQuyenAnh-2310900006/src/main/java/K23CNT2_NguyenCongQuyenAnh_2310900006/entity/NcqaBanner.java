package K23CNT2_NguyenCongQuyenAnh_2310900006.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "ncqa_banners")
@Data
public class NcqaBanner {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String image;       // Link ảnh banner
    private String title;       // Tiêu đề lớn (VD: THẾ GIỚI MÔ HÌNH)
    private String subtitle;    // Mô tả nhỏ dưới tiêu đề
    private String link;        // Đường dẫn khi bấm nút (VD: /products)
    private Boolean active = true; // Trạng thái: Hiển thị / Ẩn
}