package btvn.it210_ss14_ex3.service;

import btvn.it210_ss14_ex3.config.HibernateConfig;
import btvn.it210_ss14_ex3.entity.Product;
import jakarta.persistence.OptimisticLockException;
import jakarta.persistence.criteria.Order;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class FlashSaleService {

    public String processFlashSale(Long userId, Long productId, int quantity) {
        Session session = HibernateConfig.getSessionFactory().openSession();
        Transaction transaction = null;

        try {
            // 1. Khởi tạo Transaction
            transaction = session.beginTransaction();

            // 2. Lấy thông tin sản phẩm (có kèm Version)
            Product product = session.get(Product.class, productId);
            if (product == null) {
                return "Sản phẩm không tồn tại!";
            }

            // 3. Kiểm tra tồn kho
            if (product.getStock() < quantity) {
                return "Rất tiếc, sản phẩm đã hết hàng!";
            }

            // 4. Trừ số lượng tồn kho
            product.setStock(product.getStock() - quantity);
            session.update(product);
            // Lưu ý: Lúc này Hibernate chưa thực sự chạy lệnh UPDATE xuống DB

            // 5. Tạo đơn hàng mới
            Order order = new Order();
            order.setUserId(userId);
            order.setProductId(productId);
            order.setQuantity(quantity);
            order.setStatus("PAID_PENDING");
            session.save(order);

            // 6. Chốt giao dịch (Commit)
            // Tại đây, Hibernate sẽ thực thi: UPDATE products SET stock=?, version=version+1 WHERE id=? AND version=?
            transaction.commit();
            return "Chốt đơn thành công!";

        } catch (OptimisticLockException e) {
            // BẪY DỮ LIỆU: Bắt lỗi khi có 2 luồng cùng tranh chấp cập nhật 1 dòng dữ liệu
            // Luồng chậm hơn sẽ rơi vào Exception này do Version ở DB đã bị thay đổi bởi luồng nhanh hơn
            if (transaction != null) {
                transaction.rollback();
            }
            // Trả về thông báo thân thiện thay vì crash hệ thống
            return "Hệ thống đang bận do có quá nhiều người mua, vui lòng thử lại sau!";

        } catch (Exception e) {
            // Bắt các lỗi hệ thống/Database khác (mất kết nối, v.v.)
            if (transaction != null) {
                transaction.rollback();
            }
            System.out.println("Lỗi hệ thống nghiêm trọng: " + e.getMessage());
            return "Đã xảy ra lỗi hệ thống, vui lòng liên hệ CSKH.";

        } finally {
            // Đảm bảo luôn đóng kết nối để chống rò rỉ bộ nhớ (Memory Leak)
            if (session != null) {
                session.close();
            }
        }
    }
}
