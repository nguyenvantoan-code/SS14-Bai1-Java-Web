[Bài tập] Thanh toán đơn hàng (E-commerce Payment)



1. Bối cảnh & Nghiệp vụ
   Trong hệ thống E-commerce, khi khách hàng nhấn "Thanh toán", hệ thống phải thực hiện đồng thời hai việc:

Cập nhật trạng thái đơn hàng (Order) thành "Đã thanh toán"
Trừ số dư trong ví điện tử (Wallet) của khách hàng
Quy tắc: Hai thao tác này phải nằm trong một giao dịch duy nhất. Nếu ví không đủ tiền hoặc lỗi hệ thống, đơn hàng không được phép đổi trạng thái



2. Vấn đề hiện tại
   Phòng vận hành báo cáo rằng có nhiều đơn hàng đã chuyển sang trạng thái "Đã thanh toán" nhưng tiền trong ví của khách hàng vẫn còn nguyên khi hệ thống gặp lỗi kết nối API ví giữa chừng



3. Hiện trường giả
   public void processPayment(Long orderId, Long walletId, double totalAmount) {
   Session session = HibernateUtils.getSessionFactory().openSession();
   try {
   // 1. Cập nhật trạng thái đơn hàng
   Order order = session.get(Order.class, orderId);
   order.setStatus("PAID");
   session.update(order);

        // Giả lập lỗi hệ thống bất ngờ (Ví dụ: Mất kết nối đến Service Ví)
        if (true) throw new RuntimeException("Kết nối đến cổng thanh toán thất bại!");

        // 2. Trừ tiền trong ví khách hàng
        Wallet wallet = session.get(Wallet.class, walletId);
        wallet.setBalance(wallet.getBalance() - totalAmount);
        session.update(wallet);

   } catch (Exception e) {
   System.out.println("Lỗi hệ thống: " + e.getMessage());
   } finally {
   session.close();
   }
   }



4. Yêu cầu nộp bài
   Phần 1 - Phân tích logic: Hãy trace code và giải thích tại sao đơn hàng lại bị cập nhật sai trạng thái dù tiền chưa trừ. Vòng đời của Transaction đang bị thiếu những lệnh quan trọng nào?
   Phần 2 - Thực thi: Viết lại đoạn code, sử dụng session.beginTransaction(), commit() và rollback() để đảm bảo tính toàn vẹn dữ liệu