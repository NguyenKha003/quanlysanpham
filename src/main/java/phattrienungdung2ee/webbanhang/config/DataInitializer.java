package phattrienungdung2ee.webbanhang.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import phattrienungdung2ee.webbanhang.model.Category;
import phattrienungdung2ee.webbanhang.model.Role;
import phattrienungdung2ee.webbanhang.model.User;
import phattrienungdung2ee.webbanhang.repository.CategoryRepository;
import phattrienungdung2ee.webbanhang.repository.UserRepository;

@Component
public class DataInitializer implements ApplicationRunner {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        // Thêm danh mục nếu database trống
        if (categoryRepository.count() == 0) {
            Category cat1 = new Category();
            cat1.setName("Điện thoại");
            categoryRepository.save(cat1);

            Category cat2 = new Category();
            cat2.setName("Laptop");
            categoryRepository.save(cat2);

            Category cat3 = new Category();
            cat3.setName("Máy tính bảng");
            categoryRepository.save(cat3);

            Category cat4 = new Category();
            cat4.setName("Phụ kiện");
            categoryRepository.save(cat4);

            Category cat5 = new Category();
            cat5.setName("Đồng hồ thông minh");
            categoryRepository.save(cat5);

            System.out.println("✓ Dữ liệu category đã được thêm vào database!");
        }

        // Tạo tài khoản admin mặc định nếu chưa có
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setFullName("Quản trị viên");
            admin.setEmail("admin@trendyshop.vn");
            admin.setRole(Role.ADMIN);
            userRepository.save(admin);
            System.out.println("✓ Tài khoản admin đã được tạo (admin / admin123)");
        }
    }
}
