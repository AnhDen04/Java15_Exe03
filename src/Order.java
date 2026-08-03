import java.util.ArrayList;
import java.util.List;

public class Order {
    private int orderId;
    private List<Product> products;

    public Order(int orderId) {
        this.orderId = orderId;
        this.products = new ArrayList<>();
    }

    public int getOrderId() {
        return orderId;
    }

    public void addProduct(Product product) {
        products.add(product);
    }

    public double calculateTotal() {
        double total = 0;
        for (Product p : products) {
            total += p.getPrice();
        }
        return total;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Order{ID=").append(orderId).append("}\n");
        sb.append("--- Danh sách sản phẩm trong đơn ---\n");
        if (products.isEmpty()) {
            sb.append("   (Đơn hàng trống)\n");
        } else {
            for (Product p : products) {
                sb.append("   ").append(p.toString()).append("\n");
            }
        }
        sb.append("Tổng tiền: ").append(calculateTotal());
        return sb.toString();
    }
}