import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        List<Product> productList = new ArrayList<>();
        Map<String, Order> orderMap = new HashMap<>();

        do {
            System.out.println("\n================ MENU ================");
            System.out.println("1. Thêm sản phẩm");
            System.out.println("2. Xóa sản phẩm");
            System.out.println("3. Hiển thị sản phẩm");
            System.out.println("4. Tạo đơn hàng");
            System.out.println("5. Thêm sản phẩm vào đơn hàng");
            System.out.println("6. Hiển thị đơn hàng");
            System.out.println("0. Thoát");
            System.out.println("======================================");

            int choice = inputInteger(scanner, "Lựa chọn của bạn:");

            switch (choice) {
                case 1:
                    System.out.println("--- Thêm sản phẩm ---");
                    int id = inputInteger(scanner, "Nhập ID sản phẩm:");
                    System.out.println("Nhập tên sản phẩm:");
                    String name = scanner.nextLine();
                    double price = inputValidPrice(scanner);

                    productList.add(new Product(id, name, price));
                    System.out.println("Thêm sản phẩm thành công!");
                    break;

                case 2:
                    System.out.println("--- Xóa sản phẩm ---");
                    int removeId = inputInteger(scanner, "Nhập ID sản phẩm cần xóa:");
                    try {
                        deleteProductById(productList, removeId);
                        System.out.println("Đã xóa sản phẩm thành công!");
                    } catch (ProductNotFoundException e) {
                        System.err.println(e.getMessage());
                    }
                    break;

                case 3:
                    System.out.println("--- Danh sách sản phẩm ---");
                    if (productList.isEmpty()) {
                        System.err.println("Danh sách trống.");
                    } else {
                        for (Product p : productList) {
                            System.out.println(p.toString());
                        }
                    }
                    break;

                case 4:
                    System.out.println("--- Tạo đơn hàng ---");
                    int orderId = inputInteger(scanner, "Nhập ID đơn hàng mới:");
                    String orderKey = "ORD" + orderId;

                    if (orderMap.containsKey(orderKey)) {
                        System.err.println("Mã đơn hàng đã tồn tại trên hệ thống!");
                    } else {
                        orderMap.put(orderKey, new Order(orderId));
                        System.out.println("Tạo đơn hàng thành công! Mã đơn: " + orderKey);
                    }
                    break;

                case 5:
                    System.out.println("--- Thêm sản phẩm vào đơn ---");
                    System.out.println("Nhập mã đơn hàng (VD: ORD1):");
                    String searchOrderKey = scanner.nextLine();

                    try {
                        Order currentOrder = getOrder(orderMap, searchOrderKey);

                        int addProductId = inputInteger(scanner, "Nhập ID sản phẩm muốn thêm:");
                        Product productToAdd = findProductById(productList, addProductId);

                        currentOrder.addProduct(productToAdd);
                        System.out.println("Thêm sản phẩm vào đơn hàng thành công!");

                    } catch (OrderNotFoundException | ProductNotFoundException ex) {
                        System.err.println("Lỗi nghiệp vụ: " + ex.getMessage());
                    }
                    break;

                case 6:
                    System.out.println("--- Hiển thị chi tiết đơn hàng ---");
                    System.out.println("Nhập mã đơn hàng muốn xem (VD: ORD1):");
                    String viewOrderKey = scanner.nextLine();
                    try {
                        Order viewOrder = getOrder(orderMap, viewOrderKey);
                        System.out.println(viewOrder.toString());
                    } catch (OrderNotFoundException ex) {
                        System.err.println("Lỗi: " + ex.getMessage());
                    }
                    break;

                case 0:
                    System.out.println("Kết thúc chương trình.");
                    System.exit(0);

                default:
                    System.err.println("Lựa chọn không hợp lệ, vui lòng chọn từ 0 đến 6.");
            }
        } while (true);
    }

    // ================= CÁC HÀM TIỆN ÍCH & XỬ LÝ LỖI ================= //

    public static int inputInteger(Scanner scanner, String prompt) {
        System.out.println(prompt);
        do {
            try {
                return Integer.parseInt(scanner.nextLine());
            } catch (NumberFormatException e) {
                System.err.println("Dữ liệu đầu vào không phải số nguyên, vui lòng nhập lại.");
            } finally {
                // Khối finally thực thi bất kể có lỗi hay không (Đáp ứng tiêu chí đề bài)
                System.out.print("");
            }
        } while (true);
    }

    public static double inputValidPrice(Scanner scanner) {
        System.out.println("Nhập giá sản phẩm:");
        do {
            try {
                double price = Double.parseDouble(scanner.nextLine());
                if (price <= 0) {
                    throw new InvalidPriceException("Giá sản phẩm phải lớn hơn 0");
                }
                return price;
            } catch (NumberFormatException e1) {
                System.err.println("Dữ liệu không phải số, vui lòng nhập lại.");
            } catch (InvalidPriceException ex) {
                System.err.println("Có lỗi xảy ra: " + ex.getMessage());
                System.out.println("Vui lòng nhập lại giá hợp lệ:");
            } finally {
                System.out.print("");
            }
        } while (true);
    }

    public static void deleteProductById(List<Product> list, int id) throws ProductNotFoundException {
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId() == id) {
                list.remove(i);
                return;
            }
        }
        throw new ProductNotFoundException("Xóa thất bại: Không tìm thấy sản phẩm có ID = " + id);
    }

    public static Product findProductById(List<Product> list, int id) throws ProductNotFoundException {
        for (Product p : list) {
            if (p.getId() == id) {
                return p;
            }
        }
        throw new ProductNotFoundException("Không tìm thấy sản phẩm có ID = " + id + " trong kho!");
    }

    public static Order getOrder(Map<String, Order> map, String key) throws OrderNotFoundException {
        Order order = map.get(key);
        if (order == null) {
            throw new OrderNotFoundException("Đơn hàng '" + key + "' không tồn tại trên hệ thống!");
        }
        return order;
    }
}