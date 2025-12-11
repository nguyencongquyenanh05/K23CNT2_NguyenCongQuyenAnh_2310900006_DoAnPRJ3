package K23CNT2_NguyenCongQuyenAnh_2310900006.repository;

import K23CNT2_NguyenCongQuyenAnh_2310900006.entity.NcqaProduct;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NcqaProductRepository extends JpaRepository<NcqaProduct, Long> {
    // 1. Tìm theo Danh mục
    List<NcqaProduct> findByCategory(String category);

    // 2. Tìm theo Khoảng giá (Khi không chọn danh mục)
    List<NcqaProduct> findByPriceBetween(Double minPrice, Double maxPrice);

    // 3. Tìm theo CẢ Danh mục VÀ Khoảng giá
    List<NcqaProduct> findByCategoryAndPriceBetween(String category, Double minPrice, Double maxPrice);
}