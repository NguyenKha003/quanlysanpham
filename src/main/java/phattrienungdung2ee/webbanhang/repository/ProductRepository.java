package phattrienungdung2ee.webbanhang.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import phattrienungdung2ee.webbanhang.model.Product;

public interface ProductRepository extends JpaRepository<Product, Integer> {

    // Tìm kiếm theo tên (phân trang)
    Page<Product> findByNameContainingIgnoreCase(String name, Pageable pageable);

    // Lọc theo danh mục (phân trang)
    Page<Product> findByCategoryId(Integer categoryId, Pageable pageable);

    // Tìm kiếm + Lọc theo danh mục (phân trang)
    Page<Product> findByNameContainingIgnoreCaseAndCategoryId(String name, Integer categoryId, Pageable pageable);
}
