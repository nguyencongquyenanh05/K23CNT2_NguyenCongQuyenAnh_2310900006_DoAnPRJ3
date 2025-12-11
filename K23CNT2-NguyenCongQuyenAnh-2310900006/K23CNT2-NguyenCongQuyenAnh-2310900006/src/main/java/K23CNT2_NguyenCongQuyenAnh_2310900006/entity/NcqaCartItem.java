package K23CNT2_NguyenCongQuyenAnh_2310900006.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class NcqaCartItem { // Đã đổi tên class
    private Long productId;
    private String name;
    private Double price;
    private int quantity;
    private String image;

    // Tính thành tiền
    public Double getTotalPrice() {
        return price * quantity;
    }
}