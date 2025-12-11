package K23CNT2_NguyenCongQuyenAnh_2310900006.repository;

import K23CNT2_NguyenCongQuyenAnh_2310900006.entity.NcqaBanner;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NcqaBannerRepository extends JpaRepository<NcqaBanner, Long> {
    // Chỉ lấy những banner đang hoạt động (active = true) để hiện ra trang chủ
    List<NcqaBanner> findByActiveTrue();
}