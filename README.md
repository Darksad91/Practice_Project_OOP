# Ứng dụng Quản lý Thư viện (OOP)

Đây là bài tập lớn Java Swing theo đề `Bai_tap_lon_OOP_Quan_ly_Thu_vien.pdf`.
Ứng dụng quản lý Sách, Tạp chí, Độc giả và phiếu mượn; lưu dữ liệu trên file;
đồng thời mô phỏng nhiều yêu cầu mượn sách bằng các luồng độc lập.

## Phân tích và thiết kế

| Yêu cầu | Cách triển khai |
| --- | --- |
| Quản lý tài liệu | `TaiLieu` trừu tượng; `Sach` và `TapChi` kế thừa và cung cấp thông tin riêng. |
| Phiên bản console | `ConsoleLibraryApp` nhận dữ liệu từ bàn phím, kiểm tra ngoại lệ và dùng chung mô hình `ArrayList`. |
| Mượn / trả / gia hạn | `MuonDuoc` định nghĩa hành vi; Sách mặc định 14 ngày, Tạp chí 7 ngày. `ThuVien` kiểm tra dữ liệu và tạo phiếu mượn. |
| Độc giả | `DocGia` giữ mã và họ tên; `ThuVien` quản lý danh sách bằng `ArrayList`. |
| Quan hệ UML | `ThuVien` aggregation `TaiLieu` và `DocGia`; `DocGia` liên kết với `ThuVien` qua hoạt động mượn; `PhieuMuon` sở hữu `HoaDon`. |
| Lưu trữ | `FileLibraryStore` dùng `PrintWriter`, `BufferedReader` và UTF-8. Ba tệp `documents.txt`, `readers.txt`, `loans.txt` lưu loại tài liệu, trạng thái và các khoản mượn đang hiệu lực. |
| Giao diện | Swing với các tab tài liệu, độc giả, mượn/trả/gia hạn và mô phỏng đa luồng. |
| Đa luồng | Mỗi yêu cầu là một `Runnable` chạy trong `Thread`; `synchronized` khóa thao tác giảm tồn kho để không thể mượn vượt số lượng. |

Lựa chọn quan hệ: sách và tạp chí là các loại tài liệu nên dùng kế thừa; hành vi mượn dùng interface để thể hiện hợp đồng chung. Thư viện chỉ quản lý danh sách nên có aggregation, không sở hữu vòng đời độc giả/tài liệu. Phiếu mượn tạo và sở hữu hóa đơn nên dùng composition.

## Yêu cầu môi trường và chạy

- JDK 17 trở lên; không cần thư viện ngoài.
- Mở PowerShell tại thư mục này và chạy:

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\run.ps1
```

Ứng dụng tạo thư mục `data` trong thư mục chạy, nếu chưa tồn tại. Không có dữ liệu ban đầu; thêm độc giả và tài liệu từ các tab.
Phiên bản console ban đầu có thể chạy bằng `powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\console.ps1`.

## Kiểm tra

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File .\test.ps1
```

Kiểm thử xác minh thời hạn mặc định và vòng đời mượn, khôi phục đúng loại tài liệu cùng khoản mượn đang hiệu lực sau khi tải file, và điều kiện 7 thành công / 3 thất bại với 10 yêu cầu đồng thời khi tồn kho là 7.

## UML

Sơ đồ lớp có thể mở hoặc kết xuất từ [docs/class-diagram.puml](docs/class-diagram.puml) bằng PlantUML.
Bản báo cáo phân tích kỹ thuật và danh sách ảnh cần bổ sung nằm ở [docs/Bao_cao.md](docs/Bao_cao.md).
