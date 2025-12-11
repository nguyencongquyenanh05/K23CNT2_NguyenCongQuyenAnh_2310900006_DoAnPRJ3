// Trong file NcqaFeedbackRepository.java
package K23CNT2_NguyenCongQuyenAnh_2310900006.repository;

import K23CNT2_NguyenCongQuyenAnh_2310900006.entity.NcqaFeedback;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NcqaFeedbackRepository extends JpaRepository<NcqaFeedback, Long> {
    // Phương thức mới: Tìm tất cả phản hồi sắp xếp theo ngày tạo giảm dần
    List<NcqaFeedback> findAllByOrderByCreatedAtDesc();
}