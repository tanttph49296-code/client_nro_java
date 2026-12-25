# Client Ngọc Rồng Online Java (`client_nro_java`)

Mã nguồn client **Ngọc Rồng Online (DragonBoy) v2.3.7** trên nền **Java ME (CLDC 1.1 / MIDP 2.0)**, hỗ trợ build trực tiếp trên máy tính hoặc build tự động trên **GitHub Actions** để xuất file `.jar` và `.jad` chuẩn lên mục **Releases**.

---

## Tải bản build sẵn

Bạn có thể tải nhanh bản build mới nhất tại mục **[Releases](https://github.com/tanttph49296-code/client_nro_java/releases/tag/latest)**:
- `HairMod_Jar1.0.jar` — File game J2ME hoàn chỉnh (Java 8 bytecode, đã đóng gói kèm đầy đủ tài nguyên `x1/`, `myfont/`, `mymap/`, `icon.png` và `META-INF/MANIFEST.MF`).
- `HairMod_Jar1.0.jad` — File mô tả JAD khớp dung lượng `.jar`.

---

## Tính năng hiện có

- **Nền tảng**: Client Java v2.3.7 (`MIDlet-Name: DragonBoy`, `MIDlet-Version: 2.3.7`, entry point `main.GameMidlet`).
- **Auto Tàn Sát (`AutoTs`)**:
  - Tự động ăn đậu thần khi HP hoặc MP xuống từ **20%** trở xuống.
  - Tự động nhặt vật phẩm rơi trên bản đồ.
  - Tự tìm quái sống gần nhất, áp sát mục tiêu (khi khoảng cách > 80px) và tự chọn chiêu thức khả dụng trên thanh kỹ năng để đánh.
  - Hiển thị trạng thái trực tiếp ở góc trên bên trái màn hình (`TS: BẬT | <tên quái>` / `TS: TẮT`).
- **Tối ưu hiển thị**: Cố định `zoomLevel = 1` tương thích với bộ tài nguyên `x1/`.

### Lệnh chat trong game

Nhập trực tiếp vào khung chat để điều khiển Auto Tàn Sát:

| Lệnh | Chức năng |
| --- | --- |
| `ts` hoặc `/ts` | Bật / tắt Auto Tàn Sát |
| `ts on` | Bật Auto Tàn Sát |
| `ts off` | Tắt Auto Tàn Sát |

---

## Build trực tiếp trên GitHub (không cần cài JDK)

Dự án đã tích hợp workflow GitHub Actions (`.github/workflows/build.yml`) chạy thủ công khi bạn cần xuất bản build:

1. Trên GitHub, mở tab **Actions** → chọn workflow **Build J2ME JAR** ở cột bên trái.
2. Bấm nút **Run workflow** (góc phải).
3. Giữ nguyên tag mặc định `latest` (hoặc nhập tên phiên bản mới như `v2.3.7`) rồi bấm **Run workflow**.
4. Chờ khoảng 15–20 giây để build hoàn tất → mở mục **Releases** ở trang chính repo để tải `HairMod_Jar1.0.jar` và `HairMod_Jar1.0.jad`.

*(Lưu ý: Push code lên `main` sẽ không tự chạy build; bản Release chỉ được xuất khi bạn chủ động bấm **Run workflow**.)*

---

## Build trên máy tính (Local)

### Yêu cầu môi trường
- **JDK 8 trở lên** (đã thêm `javac` và `jar` vào `PATH`). Kiểm tra bằng lệnh `javac -version`.

### Cách build
- **Windows**: chạy `build.bat`
- **Linux / macOS**:
  ```bash
  chmod +x build.sh
  ./build.sh
  ```
- **NetBeans IDE**: mở thư mục dự án (`File → Open Project`) rồi chọn **Clean and Build Project** (`Shift + F11`).

File thành phẩm sẽ được xuất tại `dist/HairMod_Jar1.0.jar` và `dist/HairMod_Jar1.0.jad`.

---

## Cách chạy game

Mở file `HairMod_Jar1.0.jar` bằng giả lập J2ME:
- **PC (Windows / Linux / macOS)**: [KEmulator nnmod](https://github.com/shinovon/KEmulator), MicroEmulator hoặc FreeJ2ME.
- **Android**: [J2ME Loader](https://github.com/nikita36078/J2ME-Loader).

---

## Cấu trúc thư mục

```text
client_nro_java/
├── .github/workflows/
│   └── build.yml             # Workflow GitHub Actions build thủ công & xuất Releases
├── src/
│   ├── main/                 # GameMidlet, GameCanvas (điểm vào & vòng lặp chính)
│   └── nro/                  # Logic game, mạng, UI, AutoTs...
├── lib/
│   ├── midp_2.1.jar          # Thư viện stub MIDP 2.1 (chỉ dùng lúc biên dịch)
│   └── cldc_1.1.jar          # Thư viện stub CLDC 1.1 (chỉ dùng lúc biên dịch)
├── x1/                       # Hình ảnh, nền bản đồ, hiệu ứng, icon (zoom x1)
├── myfont/                   # Dữ liệu font chữ
├── mymap/                    # Dữ liệu bản đồ cục bộ
├── META-INF/MANIFEST.MF      # Manifest chuẩn J2ME MIDlet
├── icon.png                  # Biểu tượng ứng dụng
├── build.bat                 # Script build trên Windows
├── build.sh                  # Script build trên Linux / macOS
└── build.xml                 # Cấu hình build cho NetBeans / Apache Ant
```

---

## Đổi IP / Server kết nối (nếu dùng server riêng)

Chỉnh sửa địa chỉ máy chủ tại:
- `src/main/GameMidlet.java` — biến `ip` và `port` mặc định.
- `src/nro/ServerListScreen.java` — chuỗi danh sách server (`A`, `B`, `C`, `D`, `E`, `F`).

Sau khi chỉnh sửa, push code rồi chạy **Actions → Build J2ME JAR → Run workflow** (hoặc chạy `build.bat` / `./build.sh`) để tạo file `.jar` mới.