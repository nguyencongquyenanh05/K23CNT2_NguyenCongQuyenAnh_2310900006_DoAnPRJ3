package K23CNT2_NguyenCongQuyenAnh_2310900006.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "ncqa_order_details")
@Data
public class NcqaOrderDetail {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "order_id")
    private NcqaOrder order; // Thuộc đơn hàng nào

    @ManyToOne
    @JoinColumn(name = "product_id")
    private NcqaProduct product; // Mua sản phẩm nào

    private Integer quantity; // Số lượng mua
    private Double price;     // Giá lúc mua
}