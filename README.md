# Client Ngọc Rồng Online Java (`client_nro_java`)

Mã nguồn client **Ngọc Rồng Online (DragonBoy) v2.5.2** trên nền **Java ME (CLDC 1.1 / MIDP 2.0)**, tương thích máy chủ chính thức TeaMobi, tích hợp bộ **Mod Treo Game (AFK Suite)** và hỗ trợ build trực tiếp trên máy tính hoặc trên **GitHub Actions** để xuất file `.jar` và `.jad` chuẩn lên mục **Releases**.

---

## Tải bản build sẵn

Bạn có thể tải nhanh bản build mới nhất tại mục **[Releases](https://github.com/tanttph49296-code/client_nro_java/releases/tag/latest)**:
- `HairMod_Jar1.0.jar` — File game J2ME hoàn chỉnh (Java 8 bytecode, đã đóng gói kèm đầy đủ tài nguyên `x1/`, `myfont/`, `mymap/`, `icon.png` và `META-INF/MANIFEST.MF`).
- `HairMod_Jar1.0.jad` — File mô tả JAD khớp dung lượng `.jar`.

---

## Tính năng hiện có

- **Nền tảng**: Client Java tương thích giao thức **v2.5.2** (`MIDlet-Name: DragonBoy`, `MIDlet-Version: 2.5.2`, entry point `main.GameMidlet`).
- **Menu Mod 2 cấp trực quan**: Mở bằng nút **Chức năng Mod** ngay đầu tab **Chức Năng** (hoặc chat `mod`), chia thành 4 nhóm gọn gàng (*Auto Farm & Nhặt*, *Treo máy & Sống sót*, *Boss & Đổi khu*, *Tiện ích & Giao diện*), hỗ trợ chọn quái đang chỉ định bằng 1 bấm, ô nhập liệu trực quan cho Đổi khu / Auto Chat và tự lưu cấu hình vào RMS.
- **Nút `Auto` đổi khu ngay trong bảng Chọn khu vực**: Bấm nút `Auto` bên phải từng dòng khu để tự động spam vào khu đó (kể cả khu đầy `15/15`) cho đến khi vào được thì tự dừng; bấm `Hủy` để tắt bất cứ lúc nào.
- **Auto Tàn Sát (`AutoTs`), Đánh Tại Chỗ (`ak`) & Auto Nhặt (`nhat`)**:
  - Tự động ăn đậu thần, nhặt vật phẩm rơi gần (trong 120px), di chuyển từng bước an toàn (tránh giật/kick) và tung chiêu thức khả dụng.
  - **Thông minh với Tái tạo năng lượng**: Tự động dừng đánh/di chuyển khi đang gồng Tái tạo cho đến khi hết thời gian hoặc đầy cả HP & MP mới đánh tiếp (tự ngắt gồng ngay khi đầy để tiết kiệm thời gian).
  - Hỗ trợ **lọc quái theo ID / quái đang chọn**, đứng yên tự đánh (`ak`), **Auto Nhặt độc lập** (`nhat`) và tự tạm dừng khi mở khung chat (`0` / `Enter`).
- **Auto Login & Tự về lại khu cũ (`autologin` / `al`)**: Tự động đăng nhập lại sau khi mất kết nối / bảo trì và tự chuyển lại đúng khu vừa treo.
- **Auto Đậu Thần Pro (`dau`)**: Tự ăn đậu cho bản thân + đệ tử (kể cả khi đệ kêu đói/sắp chết), tự thu hoạch cây đậu ở nhà và tự xin đậu bang hội khi hết đậu.
- **Auto Hồi Sinh / Về Nhà (`hs`)**: Tự động về nhà khi nhân vật chết để tránh đứng màn hình chết.
- **Auto Buff Kỹ Năng (`buff`)**: Tự động kích hoạt Tái tạo năng lượng (khi HP/MP < 40%), Khiên năng lượng, Biến khỉ và Huýt sáo khi hồi chiêu.
- **Auto Dùng Item Buff (`item`)**: Tự động dùng lại Cuồng nộ, Bổ huyết, Bổ khí, Giáp xên, Ẩn danh (thường & siêu cấp) và Máy dò capsule khi hết hiệu lực.
- **Auto Hợp Thể Porata (`ht`)**: Tự động dùng Bông tai Porata (cấp 1/2) hoặc hợp thể nhanh bằng `ht now`.
- **HUD Thông Tin Map/Khu & Đệ Tử (`info` / `pet`)**: Hiển thị tên map, khu hiện tại, số người trong khu và HP/TN/thể lực đệ tử trực tiếp trên màn hình.
- **Auto Chat định kỳ (`chat <nội dung>`)**: Tự động gửi tin nhắn mỗi 15 giây (tắt bằng `chat off`).
- **Thông Báo & Dò Boss (`boss`, `doboss`)**: Bắt thông báo Boss xuất hiện, hiển thị bảng Boss gọn ở góc trên bên phải và hỗ trợ tự động nhảy khu 0–14 để dò Boss.
- **Tiện ích treo máy**: Chuyển khu nhanh (`k <số>`), Auto vào khu (`akhu <số>`), Xóa nền giảm lag (`xbg`), Chống AFK (`afk`), tối ưu 30 FPS ổn định.

### Lệnh chat trong game

Nhập trực tiếp vào khung chat để điều khiển (hoặc mở tab **Chức Năng → Chức năng Mod**):

| Lệnh | Chức năng |
| --- | --- |
| `mod` hoặc `/mod` | Mở **Menu Mod 2 cấp** trực quan trong game |
| `ts` / `ts on` / `ts off` | Bật / tắt Auto Tàn Sát |
| `ts mob <id>` / `ts mob all` | Lọc chỉ đánh quái theo template ID / đánh tất cả |
| `ak` | Bật / tắt Auto đánh tại chỗ (không di chuyển) |
| `nhat` | Bật / tắt Auto nhặt đồ độc lập |
| `autologin` hoặc `al` | Bật / tắt Auto Login & tự quay về khu cũ |
| `dau` | Bật / tắt Auto Đậu Pro (bản thân + đệ + thu hoạch + xin bang) |
| `hs` | Bật / tắt Auto về nhà khi chết |
| `buff` | Bật / tắt Auto Buff kỹ năng (Tái tạo, Khiên, Biến khỉ, Huýt sáo) |
| `item` | Bật / tắt Auto dùng Item buff (CN, BH, BK, GX, AD, Máy dò) |
| `ht` / `ht now` | Bật / tắt Auto Hợp Thể Porata / Hợp thể ngay lập tức |
| `info` hoặc `pet` | Bật / tắt HUD thông tin Map/Khu & Đệ tử |
| `chat <nội dung>` / `chat off` | Bật Auto Chat mỗi 15s / Tắt Auto Chat |
| `boss` | Bật / tắt bảng theo dõi Boss ở góc trên phải |
| `doboss` | Bật / tắt tự động nhảy khu 0–14 dò Boss trong map |
| `k <số>` (vd: `k 5`) | Chuyển nhanh sang khu `<số>` |
| `akhu <số>` / `akhu off` | Bật / hủy Auto spam vào khu `<số>` |
| `xbg` | Bật / tắt Xóa nền & hiệu ứng (giảm lag khi treo nhiều acc) |
| `afk` | Bật / tắt Chống AFK |
| `help` | Hiển thị tóm tắt lệnh trong game |

---

## Build trực tiếp trên GitHub (không cần cài JDK)

Dự án đã tích hợp workflow GitHub Actions (`.github/workflows/build.yml`) chạy thủ công khi bạn cần xuất bản build:

1. Trên GitHub, mở tab **Actions** → chọn workflow **Build J2ME JAR** ở cột bên trái.
2. Bấm nút **Run workflow** (góc phải).
3. Giữ nguyên tag mặc định `latest` (hoặc nhập tên phiên bản mới như `v2.5.2`) rồi bấm **Run workflow**.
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