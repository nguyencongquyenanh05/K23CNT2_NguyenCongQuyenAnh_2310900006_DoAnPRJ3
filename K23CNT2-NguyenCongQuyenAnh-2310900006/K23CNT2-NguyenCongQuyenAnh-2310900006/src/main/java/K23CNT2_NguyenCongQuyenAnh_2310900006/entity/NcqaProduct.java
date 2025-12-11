package K23CNT2_NguyenCongQuyenAnh_2310900006.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "products")
public class NcqaProduct {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "name")
    private String name;

    @Column(name = "image")
    private String image;

    @Column(name = "price")
    private Double price;

    @Column(name = "old_price")
    private Double oldPrice;

    // --- CỘT MỚI: DANH MỤC (Để lọc sản phẩm) ---
    @Column(name = "category")
    private String category; // VD: GUNDAM, LEGO, FIGURE...

    // --- CỘT MỚI: SỐ LƯỢNG TỒN KHO (Để quản lý kho) ---
    @Column(name = "quantity")
    private Integer quantity = 100; // Mặc định là 100 nếu không nhập

    // --- CONSTRUCTOR ---
    public NcqaProduct() {
    }

    // --- GETTERS & SETTERS ---

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getImage() {
        return image;
    }

    public void setImage(String image) {
        this.image = image;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Double getOldPrice() {
        return oldPrice;
    }

    public void setOldPrice(Double oldPrice) {
        this.oldPrice = oldPrice;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }
}