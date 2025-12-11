package K23CNT2_NguyenCongQuyenAnh_2310900006.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Table(name = "ncqa_articles")
@Data
public class NcqaArticle {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "title", nullable = false)
    private String title;       // Tiêu đề bài viết

    @Column(name = "image")
    private String image;       // Link ảnh bìa

    @Column(name = "content", columnDefinition = "TEXT")
    private String content;     // Nội dung bài viết

    private String author = "Admin"; // Tác giả mặc định

    private LocalDate createdAt = LocalDate.now(); // Ngày tạo
}