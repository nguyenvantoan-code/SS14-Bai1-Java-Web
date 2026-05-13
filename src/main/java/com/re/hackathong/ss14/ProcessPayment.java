public void processPayment(Long orderId, Long walletId, double totalAmount) {

    Session session = HibernateUtils.getSessionFactory().openSession();
    Transaction transaction = null;

    try {

        // Bắt đầu transaction
        transaction = session.beginTransaction();

        // 1. Cập nhật trạng thái đơn hàng
        Order order = session.get(Order.class, orderId);
        order.setStatus("PAID");
        session.update(order);

        // 2. Lấy thông tin ví
        Wallet wallet = session.get(Wallet.class, walletId);

        // Kiểm tra số dư
        if (wallet.getBalance() < totalAmount) {
            throw new RuntimeException("Ví không đủ tiền!");
        }

        // Giả lập lỗi hệ thống
        if (true) {
            throw new RuntimeException("Kết nối đến cổng thanh toán thất bại!");
        }

        // 3. Trừ tiền
        wallet.setBalance(wallet.getBalance() - totalAmount);
        session.update(wallet);

        // Commit toàn bộ thay đổi
        transaction.commit();

        System.out.println("Thanh toán thành công!");

    } catch (Exception e) {

        // Rollback nếu có lỗi
        if (transaction != null) {
            transaction.rollback();
        }

        System.out.println("Thanh toán thất bại: " + e.getMessage());

    } finally {

        session.close();
    }
}