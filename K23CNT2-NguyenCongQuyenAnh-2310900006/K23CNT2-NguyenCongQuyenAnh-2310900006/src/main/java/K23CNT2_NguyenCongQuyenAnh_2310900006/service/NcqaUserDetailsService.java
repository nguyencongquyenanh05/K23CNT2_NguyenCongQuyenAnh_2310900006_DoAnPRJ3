package K23CNT2_NguyenCongQuyenAnh_2310900006.service;

import K23CNT2_NguyenCongQuyenAnh_2310900006.entity.NcqaUser;
import K23CNT2_NguyenCongQuyenAnh_2310900006.repository.NcqaUserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class NcqaUserDetailsService implements UserDetailsService {

    @Autowired
    private NcqaUserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Tìm user trong database
        Optional<NcqaUser> userOpt = userRepository.findByUsername(username);

        if (userOpt.isEmpty()) {
            throw new UsernameNotFoundException("User not found");
        }

        NcqaUser currentUser = userOpt.get();

        // Tạo đối tượng User của Spring Security
        return User.builder()
                .username(currentUser.getUsername())
                .password(currentUser.getPassword()) // Mật khẩu (đã mã hóa) từ DB
                .authorities(currentUser.getRole()) // Phân quyền (ADMIN/USER)
                .build();
    }
}