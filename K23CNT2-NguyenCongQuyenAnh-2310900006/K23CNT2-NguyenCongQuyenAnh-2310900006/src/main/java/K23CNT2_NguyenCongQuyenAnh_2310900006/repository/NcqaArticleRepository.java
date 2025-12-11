package K23CNT2_NguyenCongQuyenAnh_2310900006.repository;

import K23CNT2_NguyenCongQuyenAnh_2310900006.entity.NcqaArticle;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NcqaArticleRepository extends JpaRepository<NcqaArticle, Long> {
    // Sắp xếp bài viết mới nhất lên đầu
    // List<NcqaArticle> findAllByOrderByCreatedAtDesc(); (Dùng mặc định findAll() trước cho đơn giản)
}