package K23CNT2_NguyenCongQuyenAnh_2310900006.repository;

import K23CNT2_NguyenCongQuyenAnh_2310900006.entity.NcqaVoucher;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NcqaVoucherRepository extends JpaRepository<NcqaVoucher, Long> {
    // Có thể thêm hàm tìm kiếm theo mã code nếu cần sau này
}