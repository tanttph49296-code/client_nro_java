# Client Ngọc Rồng Online Java (`client_nro_java`)

Mã nguồn client **Ngọc Rồng Online (DragonBoy) v2.3.7** viết trên nền **Java ME (CLDC 1.1 / MIDP 2.0)**, kèm cấu hình build tự động đóng gói ra file `.jar` và `.jad` chuẩn để chạy trên giả lập J2ME.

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

## Cấu trúc thư mục

```text
client_nro_java/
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
├── build.bat                 # Script build nhanh trên Windows
├── build.sh                  # Script build nhanh trên Linux / macOS
└── build.xml                 # Cấu hình build cho NetBeans / Apache Ant
```

---

## Yêu cầu môi trường

- **JDK 8 trở lên** (đã thêm `javac` và `jar` vào biến môi trường `PATH`).
- Kiểm tra nhanh bằng terminal / Command Prompt:

```bash
javac -version
```

---

## Hướng dẫn build ra file `.jar`

### 1. Trên Windows
Mở Command Prompt (hoặc PowerShell) tại thư mục dự án và chạy:

```bat
build.bat
```

### 2. Trên Linux / macOS
```bash
chmod +x build.sh
./build.sh
```

### 3. Bằng NetBeans IDE
1. Mở NetBeans → **File → Open Project** → chọn thư mục `client_nro_java`.
2. Bấm **Clean and Build Project** (`Shift + F11`).

### Kết quả sau khi build
File thành phẩm sẽ nằm trong thư mục `dist/`:
- `dist/HairMod_Jar1.0.jar` — File game J2ME hoàn chỉnh (đã kèm class Java 8 bytecode, manifest MIDlet và toàn bộ tài nguyên `icon.png`, `myfont/`, `mymap/`, `x1/`).
- `dist/HairMod_Jar1.0.jad` — File mô tả JAD khớp dung lượng `.jar`.

---

## Cách chạy game

Mở file `dist/HairMod_Jar1.0.jar` bằng một trong các giả lập J2ME phổ biến:
- **PC (Windows / Linux / macOS)**: [KEmulator nnmod](https://github.com/shinovon/KEmulator), MicroEmulator hoặc FreeJ2ME.
- **Android**: [J2ME Loader](https://github.com/nikita36078/J2ME-Loader).

---

## Đổi IP / Server kết nối (nếu dùng server riêng)

Nếu muốn trỏ client về server riêng thay vì danh sách server mặc định, chỉnh sửa tại:
- `src/main/GameMidlet.java` — biến `ip` và `port` mặc định.
- `src/nro/ServerListScreen.java` — chuỗi danh sách server (`A`, `B`, `C`, `D`, `E`, `F`).

Sau khi sửa, chạy lại `build.bat` hoặc `./build.sh` để đóng gói lại file `.jar`.