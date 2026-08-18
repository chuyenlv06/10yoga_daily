# Easy Daily Yoga

Ứng dụng Android hướng dẫn 10 tư thế yoga cơ bản: đọc hướng dẫn từng tư thế, hoặc chạy
buổi tập hằng ngày và để đồng hồ dẫn từ tư thế này sang tư thế kế tiếp.

`com.coolbean.dailypractice` · Kotlin · Jetpack Compose (Material 3)

## Yêu cầu

| Thành phần | Phiên bản |
|---|---|
| JDK | 21 (JBR đi kèm Android Studio) |
| Gradle | 9.7.0 (dùng wrapper trong repo, không cần cài sẵn) |
| AGP | 9.3.1 |
| minSdk / targetSdk / compileSdk | 24 / 37 / 37 |

## Build

```bash
./gradlew assembleDebug     # APK gỡ lỗi
./gradlew bundleRelease     # AAB phát hành — file nộp lên Play Console
./gradlew assembleRelease   # APK phát hành (bật R8 + rút gọn tài nguyên)
./gradlew lintDebug         # kiểm tra lint
```

Trên Windows dùng `gradlew.bat` thay cho `./gradlew`. Play Console chỉ nhận **AAB**
cho app mới, nên bản nộp là `bundleRelease`, không phải `assembleRelease`:

```
app/build/outputs/bundle/release/app-release.aab
```

Bản release chỉ được ký khi có `keystore.properties` ở thư mục gốc (file này **không**
đưa vào Git):

```properties
storeFile=C:/duong/dan/easydailyyoga.jks
storePassword=...
keyAlias=...
keyPassword=...
```

## Cấu trúc

```
com.coolbean.dailypractice
├─ MainActivity.kt          Activity duy nhất, toàn bộ UI là Compose
├─ audio/                   SoundPool cho tiếng còi/chuông, giải phóng theo vòng đời
├─ data/                    Pose + PoseRepository (đọc assets/poses.json),
│                           Difficulty + SettingsRepository (DataStore)
└─ ui/
   ├─ theme/                Bảng màu sage + đất nung, hỗ trợ sáng/tối
   ├─ components/           CircularTimer, PoseImage
   ├─ ads/                  BannerAd, InterstitialAdController, ConsentManager (UMP)
   ├─ navigation/           NavHost + bottom navigation 4 tab
   └─ home/ poses/ session/ tips/ settings/
```

Dữ liệu bài tập nằm ở `app/src/main/assets/poses.json`; nội dung mẹo tập ở
`res/values/arrays.xml`.

## Công cụ

- `tools/recolor_poses.py` — đổi màu trang phục trong ảnh tư thế (giữ nguyên sắc độ).
- `tools/make_launcher_icons.py` — sinh icon launcher PNG cho API 24–25 từ hình vector.

Cả hai cần Python với Pillow (script đổi màu cần thêm NumPy).

## Trước khi phát hành

Xem `RENEW_PROGRESS.md` — mục "Còn tồn đọng" liệt kê những việc bắt buộc phải xong,
đáng chú ý là **thay ID quảng cáo test bằng ID AdMob thật** trong `res/values/strings.xml`.
