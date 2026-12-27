# Payment Sandbox

Plugin EzyPlatform giả lập 5 cổng thanh toán mà EzyPayment hỗ trợ: PayFS, VNPAY, PayPal, Pay2S và SePay. Mỗi cổng có trang đăng ký, đăng nhập, quản lý khoá, cấu hình webhook và lịch sử giao dịch riêng, dùng giống cổng thật nhưng không có tiền thật.

> Chỉ dùng cho môi trường thử. Khi một dịch vụ đang trỏ vào sandbox, bất kỳ ai cũng có thể hoàn tất đơn hàng mà không mất tiền.

## Cài đặt

1. Cài và kích hoạt `ecommerce` và `ezypayment`.
2. Cài và kích hoạt plugin `payment-sandbox` ở cả admin và web, rồi khởi động lại. Bảng dữ liệu và một tài khoản mặc định cho mỗi cổng được tạo tự động.
3. Kiểm tra Web URL trong cài đặt EzyPlatform, vì các đường dẫn của sandbox được tạo từ giá trị này.

## Cách 1: thiết lập như cổng thật

1. Mở `<web url>/payment-sandbox`, chọn cổng và đăng ký tài khoản (email bất kỳ, không dùng mật khẩu thật).
2. Với PayFS, Pay2S, SePay: vào "Tài khoản ngân hàng", nhập đúng số tài khoản sẽ hiển thị ở trang thanh toán.
3. Vào "Cài đặt tích hợp", nhập webhook URL (VNPAY gọi là IPN URL). Với EzyPlatform là `<web url>/payment/verify/<MÃ CỔNG>`.
4. Sao chép khoá sang phần cài đặt dịch vụ thanh toán của ecommerce:

| Cổng | Khoá máy khách | Khoá bí mật | Service URL | Service API URL |
| --- | --- | --- | --- | --- |
| PAYFS | Client API Key | Webhook Secret | | |
| VNPAY | vnp_TmnCode | vnp_HashSecret | vnp_Url | API URL |
| PAYPAL | Client ID | Secret | | API URL |
| PAY2S | | API Key | | |
| SEPAY | | API Key | | |

## Cách 2: kết nối nhanh

Trong admin, mở Payment Sandbox > Settings và bấm "Kết nối nhanh". Plugin sao lưu cài đặt hiện tại của dịch vụ trong ecommerce rồi trỏ sang sandbox. "Ngắt kết nối" khôi phục cài đặt cũ. Nếu tạo lại khoá trong trang quản lý của tài khoản `admin`, bấm "Đồng bộ khoá".

PayFS, Pay2S và SePay cần chọn ngân hàng trong cài đặt dịch vụ thanh toán để trang thanh toán có mã QR.

## Thanh toán thử

- PayFS, Pay2S, SePay: ở trang thanh toán bấm "Thanh toán thử (Sandbox)" để mở app ngân hàng giả lập, hoặc dùng "Giả lập giao dịch" trong trang quản lý.
- VNPAY: chọn thẻ nội địa, bấm "Điền thẻ thử", OTP `123456`. Các thẻ báo lỗi (không đủ số dư, bị khoá, chưa kích hoạt...) có trong trang quản lý.
- PayPal: bấm nút PayPal ở trang thanh toán, đăng nhập bằng người mua điền sẵn và xác nhận. PayPal không hỗ trợ VND, đơn hàng phải dùng tiền tệ PayPal hỗ trợ như USD.

### Trả công nợ giao hàng (ezydelivery)

Khi khách còn nợ, màn tạo yêu cầu giao hàng (`/account/shipping-requests`) hiện mã QR trả nợ. Dưới mã QR có các nút **Thanh toán thử (Sandbox) - PAYFS / PAY2S / SEPAY** (chỉ hiện cổng có số tài khoản khớp với mã QR). Bấm một nút để mở app ngân hàng giả lập rồi chuyển tiền; webhook về thì công nợ được trừ.

### Thử huỷ và lỗi

- PayFS, Pay2S, SePay: trong app ngân hàng giả lập có nút "Từ chối", "Chuyển tiền thất bại" (không gửi webhook, đơn vẫn chờ thanh toán), "Chuyển thiếu một nửa" và "Sai nội dung chuyển khoản" (điền sẵn vào form, sau đó bấm "Chuyển tiền"), "Webhook sai khoá" (website phải từ chối), "Gửi webhook hai lần" (đơn chỉ được ghi nhận một lần).
- VNPAY: bấm "Huỷ giao dịch" hoặc dùng các thẻ thử báo lỗi.
- PayPal: bấm "Huỷ và quay lại cửa hàng", hoặc "Giả lập thanh toán thất bại" để API thu tiền trả lỗi 422 `INSTRUMENT_DECLINED`.

Webhook lỗi có thể xem dữ liệu gửi, phản hồi và gửi lại trong mục "Giao dịch".

## Giới hạn

- `checksum` trong webhook của Pay2S chỉ mang tính minh hoạ vì tài liệu công khai không nêu công thức.
- Hoàn tiền PayPal chỉ thực hiện được một lần cho mỗi giao dịch.
- Webhook tới địa chỉ nội bộ chỉ được phép khi Web URL cũng là địa chỉ nội bộ, hoặc khi webhook cùng tên miền với Web URL.
