package K23CNT2_NguyenCongQuyenAnh_2310900006;

import K23CNT2_NguyenCongQuyenAnh_2310900006.entity.NcqaUser;
import K23CNT2_NguyenCongQuyenAnh_2310900006.repository.NcqaUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

// @Component: Báo cho Spring Boot biết class này cần được quản lý
@Component
public class AdminSeeder implements CommandLineRunner {

    @Autowired
    private NcqaUserRepository userRepository;

    // Hàm này sẽ TỰ ĐỘNG CHẠY ngay sau khi bạn bấm nút Run dự án
    @Override
    public void run(String... args) throws Exception {
        // 1. Kiểm tra xem trong database đã có tài khoản tên là "admin" chưa?
        // Nếu chưa có (isEmpty) thì mới tạo, có rồi thì thôi.
        if (userRepository.findByUsername("admin").isEmpty()) {

            // 2. Tạo ra đối tượng User mới
            NcqaUser admin = new NcqaUser();
            admin.setUsername("admin");

            // 3. QUAN TRỌNG NHẤT: Mã hóa mật khẩu "123456"
            // Thay vì lưu "123456", nó sẽ lưu thành chuỗi mã hóa (VD: $2a$10$AbCd...)
            admin.setPassword(new BCryptPasswordEncoder().encode("123456"));

            admin.setFullName("Quản Trị Viên");
            admin.setEmail("admin@gmail.com");
            admin.setRole("ADMIN"); // Gán quyền cao nhất
            admin.setActive(true);

            // 4. Lưu vào Database
            userRepository.save(admin);

            System.out.println("############################################################");
            System.out.println(">>> ĐÃ TẠO TÀI KHOẢN ADMIN MẪU: admin / 123456");
            System.out.println("############################################################");
        }
    }
}