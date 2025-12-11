package K23CNT2_NguyenCongQuyenAnh_2310900006.repository;

import K23CNT2_NguyenCongQuyenAnh_2310900006.entity.NcqaOrder;
import K23CNT2_NguyenCongQuyenAnh_2310900006.entity.NcqaOrderDetail;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NcqaOrderDetailRepository extends JpaRepository<NcqaOrderDetail, Long> {
    // Tìm các chi tiết thuộc về 1 đơn hàng cụ thể
    List<NcqaOrderDetail> findByOrder(NcqaOrder order);
}