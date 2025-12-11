package K23CNT2_NguyenCongQuyenAnh_2310900006.repository;

import K23CNT2_NguyenCongQuyenAnh_2310900006.entity.NcqaTask;
import K23CNT2_NguyenCongQuyenAnh_2310900006.entity.NcqaUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NcqaTaskRepository extends JpaRepository<NcqaTask, Long> {
    // Tìm công việc của riêng nhân viên đó
    List<NcqaTask> findByStaffOrderByDeadlineAsc(NcqaUser staff);
}