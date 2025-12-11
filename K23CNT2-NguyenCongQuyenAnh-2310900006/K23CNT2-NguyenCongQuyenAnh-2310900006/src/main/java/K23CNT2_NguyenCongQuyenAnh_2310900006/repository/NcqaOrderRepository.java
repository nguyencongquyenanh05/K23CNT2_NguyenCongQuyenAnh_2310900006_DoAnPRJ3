package K23CNT2_NguyenCongQuyenAnh_2310900006.repository;

import K23CNT2_NguyenCongQuyenAnh_2310900006.entity.NcqaOrder;
import K23CNT2_NguyenCongQuyenAnh_2310900006.entity.NcqaUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NcqaOrderRepository extends JpaRepository<NcqaOrder, Long> {
    // Tìm đơn hàng của một người dùng cụ thể (cho trang Lịch sử)
    List<NcqaOrder> findByUserOrderByCreatedAtDesc(NcqaUser user);

    // Tìm tất cả đơn hàng sắp xếp mới nhất lên đầu (cho Nhân viên)
    List<NcqaOrder> findAllByOrderByCreatedAtDesc();
}