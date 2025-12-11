package K23CNT2_NguyenCongQuyenAnh_2310900006.repository;

import K23CNT2_NguyenCongQuyenAnh_2310900006.entity.NcqaUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface NcqaUserRepository extends JpaRepository<NcqaUser, Long> {
    // Tìm user theo tên đăng nhập để check đăng nhập
    Optional<NcqaUser> findByUsername(String username);
}
