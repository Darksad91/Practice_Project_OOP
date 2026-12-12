# BÁO CÁO BÀI TẬP LỚN OOP – QUẢN LÝ THƯ VIỆN

> Bản báo cáo kỹ thuật đi kèm mã nguồn. Trước khi nộp, nhóm cần điền thông tin thành viên và chụp ảnh màn hình ứng dụng chạy trên máy của nhóm.

## 1. Thông tin nhóm

- Môn học: Lập trình hướng đối tượng
- Tên nhóm: ........................................................
- Thành viên: ......................................................
- Giảng viên: ......................................................

## 2. Bài toán và phân tích chức năng

Thư viện cần theo dõi các tài liệu, độc giả và nghiệp vụ mượn, trả, gia hạn. Tài liệu phải thể hiện đúng loại và chi tiết riêng: sách có tác giả; tạp chí có số phát hành. Một tài liệu chỉ được có tối đa một lượt mượn đang hiệu lực. Thời hạn mặc định là 14 ngày đối với sách và 7 ngày đối với tạp chí.

Các nhóm chức năng:

1. Quản lý tài liệu: thêm, xem, lọc theo loại và kiểm tra trạng thái.
2. Quản lý độc giả: thêm, xem và dùng mã độc giả trong giao dịch.
3. Mượn, trả, gia hạn: xác thực dữ liệu, cập nhật trạng thái và hạn trả.
4. Lưu trữ: ghi/đọc tài liệu, độc giả và phiếu mượn đang hiệu lực; khôi phục đúng lớp con.
5. Giao diện: cung cấp các tab nghiệp vụ bằng Swing.
6. Đồng thời: mô phỏng nhiều yêu cầu cạnh tranh cùng một kho sách, ghi kết quả ra file.

## 3. Thiết kế lớp và nguyên lý OOP

- `TaiLieu` là lớp trừu tượng chứa dữ liệu chung, trạng thái và hạn trả.
- `Sach` và `TapChi` kế thừa `TaiLieu`, cung cấp thông tin riêng và thời hạn mượn mặc định.
- Hai lớp trên thực thi `MuonDuoc`, là hợp đồng cho mượn, trả và gia hạn.
- `DocGia` giữ mã, họ tên và tham chiếu thư viện quản lý độc giả đó.
- `ThuVien` quản lý các tập hợp `ArrayList` tài liệu, độc giả, phiếu mượn; kiểm tra mã trùng và xử lý nghiệp vụ.
- `PhieuMuon` liên kết một độc giả với một tài liệu và sở hữu một `HoaDon`. Hóa đơn chứa ngày mượn và hạn trả.
- `FileLibraryStore` chuyển trạng thái thư viện thành dữ liệu file và phục hồi thành đối tượng Java.
- `BorrowRequest`, `SharedBookInventory` và `ConcurrentBorrowSimulator` mô phỏng các yêu cầu mượn độc lập.

**Encapsulation:** thuộc tính để `private`, thay đổi trạng thái tài liệu qua phương thức nghiệp vụ.  
**Abstraction:** `TaiLieu` và `MuonDuoc` mô tả dữ liệu/hành vi chung.  
**Inheritance:** `Sach`, `TapChi` thừa kế thuộc tính và hành vi từ `TaiLieu`.  
**Polymorphism:** danh sách thư viện giữ các đối tượng `TaiLieu`; giao diện hiển thị loại và thông tin riêng qua hành vi đa hình.  
**Interface:** `MuonDuoc` xác định hành vi mượn dùng được.  
**Collections:** dùng `ArrayList`, có thể tăng giảm theo số lượng dữ liệu.

## 4. Giải thích quan hệ lớp UML

Sơ đồ chi tiết ở [class-diagram.puml](./class-diagram.puml).

- `Sach` và `TapChi` là các loại `TaiLieu`, nên dùng kế thừa.
- `ThuVien` aggregation `TaiLieu` và `DocGia`: thư viện quản lý các đối tượng này nhưng chúng vẫn là các thực thể riêng.
- `DocGia` có association với `ThuVien` nơi đăng ký.
- `ThuVien` quản lý các `PhieuMuon`; mỗi phiếu gắn một tài liệu và một độc giả.
- `PhieuMuon` composition `HoaDon`: hóa đơn là phần thuộc về phiếu mượn, được tạo cùng phiếu và không tồn tại độc lập trong mô hình nghiệp vụ.

## 5. Lưu trữ file và xử lý lỗi

`FileLibraryStore` dùng UTF-8, `PrintWriter`, `BufferedReader` và try-with-resources:

- `data/documents.txt`: loại tài liệu, mã, tên, năm, chi tiết riêng, trạng thái và hạn trả.
- `data/readers.txt`: mã và tên độc giả.
- `data/loans.txt`: mã tài liệu, mã độc giả, ngày mượn và hạn trả cho khoản mượn đang hiệu lực.

Các trường văn bản được Base64 URL-safe để ký tự phân cách không làm hỏng định dạng dòng. Khi tải, chương trình dựng lại đối tượng đúng loại và từ chối các dòng sai định dạng/tham chiếu không hợp lệ bằng lỗi có tên file và số dòng. File chưa tồn tại được xem là danh sách rỗng ban đầu.

## 6. Giao diện và xử lý sự kiện

Ứng dụng Swing có bốn tab:

1. **Tài liệu:** bảng `JTable`, thêm Sách/Tạp chí và lọc loại.
2. **Độc giả:** bảng danh sách và form thêm độc giả.
3. **Mượn / Trả / Gia hạn:** chọn tài liệu, độc giả; nhập số ngày gia hạn; nhận thông báo thao tác.
4. **Đa luồng:** chỉnh số sách/độc giả, chạy mô phỏng, xem lịch sử.

Sau các thay đổi nghiệp vụ, dữ liệu được ghi file và các bảng/danh sách chọn được cập nhật. Lỗi nhập liệu, trạng thái không hợp lệ và lỗi file được thông báo cho người dùng. Mô phỏng chạy qua `SwingWorker`, không khóa luồng giao diện.

## 7. Đa luồng và đồng bộ

Mỗi yêu cầu được biểu diễn bằng `BorrowRequest implements Runnable` và chạy trên một `Thread`. Các luồng cùng chờ tín hiệu bắt đầu để tạo tranh chấp thực tế. Phương thức `synchronized muonSach()` trong `SharedBookInventory` khóa toàn bộ bước kiểm tra số lượng và trừ kho như một thao tác nguyên tử. Vì vậy, khi kho có 7 cuốn và có 10 yêu cầu, tối đa 7 yêu cầu thành công, 3 yêu cầu thất bại, tồn kho không âm.

Nếu bỏ đồng bộ, hai luồng có thể cùng đọc số lượng còn 1 trước khi trừ; cả hai cùng báo thành công, làm tổng số lượt mượn vượt kho hoặc khiến số lượng âm. Mỗi kết quả mô phỏng được ghi vào `data/borrow-history.txt` và có thể đọc lại trong giao diện.

## 8. Biên dịch, chạy và kiểm thử

Yêu cầu JDK 17 trở lên; mở PowerShell tại thư mục dự án:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\test.ps1
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\console.ps1
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\run.ps1
```

`test.ps1` biên dịch và chạy kiểm thử tích hợp cho thời hạn mượn, trả/gia hạn, lưu/khôi phục lớp tài liệu và phiếu mượn, dữ liệu file lỗi, giao diện console và mô phỏng kho 7 cuốn với 10 yêu cầu.

## 9. Ảnh minh họa cần bổ sung trước khi nộp

Chụp và chèn ảnh từ ứng dụng thực tế sau khi chạy ứng dụng bằng `run.ps1`:

- Tab Tài liệu có cả Sách và Tạp chí, thể hiện lọc và trạng thái.
- Tab Độc giả có dữ liệu mẫu.
- Tab Mượn / Trả / Gia hạn sau một thao tác thành công.
- Tab Đa luồng với 7 sách, 10 độc giả và kết quả 7/3 cùng lịch sử.

Không dùng ảnh giả lập; kiểm tra ảnh không chứa thông tin cá nhân ngoài nội dung mẫu của nhóm.

## 10. Khó khăn và hướng giải quyết

- **Tranh chấp tồn kho:** gom kiểm tra và cập nhật số lượng vào một phương thức `synchronized`.
- **Khôi phục lớp con:** ghi trường loại tài liệu và dùng trường đó để dựng `Sach` hoặc `TapChi`.
- **Dữ liệu file không tin cậy:** kiểm tra số trường, kiểu dữ liệu, ngày tháng và tham chiếu phiếu mượn; báo rõ vị trí lỗi.
- **Giao diện bị chặn khi chạy nhiều luồng:** chạy mô phỏng nền qua `SwingWorker`, cập nhật giao diện khi hoàn tất.
