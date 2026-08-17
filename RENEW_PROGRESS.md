# TIẾN TRÌNH RENEW — Easy Daily Yoga

> Cập nhật cuối: 2026-08-16 · Nhánh làm việc: `renew/compose`

## Quyết định đã chốt
| Hạng mục | Chốt |
|---|---|
| Tên hiển thị / package | **Easy Daily Yoga** / `com.coolbean.dailypractice` |
| Ngôn ngữ | Kotlin (đã bỏ hết Java) |
| UI | Jetpack Compose + Material 3, điều hướng bằng bottom navigation |
| minSdk / targetSdk / compileSdk | 24 / 37 / 37 |
| Toolchain | Gradle 9.7.0 · AGP 9.3.1 · Kotlin 2.4.10 · JDK 21 (JBR) · Java target 17 |
| Quảng cáo | AdMob 25.4.0, giai đoạn dev dùng **test ID của Google** |
| Dữ liệu | `assets/poses.json` + DataStore (đã bỏ SQLite; có migration cài đặt cũ) |
| Phát hành | Google Play công khai |
| Test | Emulator `Pixel_6`; máy thật do chủ dự án cắm khi cần |

## Trạng thái các giai đoạn
| GĐ | Nội dung | Trạng thái |
|---|---|---|
| 0 | Nhánh riêng, snapshot, `.gitignore`, `local.properties` | ✅ Xong |
| 1 | Hiện đại hoá build + AndroidX + AdMob mới → baseline chạy được | ✅ Xong |
| 2 | Đổi định danh app sang package/tên mới | ✅ Xong |
| 3 | Bỏ SQLite → JSON + DataStore (migration cài đặt cũ) | ✅ Xong |
| 4 | Khung Compose + Navigation + theme M3 | ✅ Xong |
| 5 | Chuyển toàn bộ màn hình sang Compose, xoá code Java | ✅ Xong |
| 6 | AdMob: UMP consent (bắt buộc cho Play/GDPR) | ✅ Xong |
| 7 | Viết lại nội dung + xử lý ảnh | ✅ Xong (xem cảnh báo bản quyền bên dưới) |
| 8 | Icon mới, R8/minify, kiểm bản release, dọn sạch di sản | ✅ Xong (**lint: 0 cảnh báo**) |
| 9 | Ký release, AAB, privacy policy, ID quảng cáo thật | 🔶 Đang làm |

## GĐ 9 — Phát hành (2026-08-17)

**Phát hiện quan trọng:** package đã đổi `healthcarecenter.dailyyoga` → `com.coolbean.dailypractice`
(commit `435534f`). Với Google Play đây là **app mới hoàn toàn**, không phải bản cập nhật của
app cũ. Hệ quả: được tạo keystore mới thoải mái (không cần khoá gốc), nhưng phải làm listing
từ đầu và không kế thừa lượt tải/đánh giá. Chủ dự án đã chọn giữ hướng này.

**Đã làm**
- `versionCode`/`versionName`: 5 / "1.5" → **1 / "1.0"** (bản đầu tiên của một app mới).
- Thêm mục **Privacy policy** trong Settings (luôn hiện, `Icons.Outlined.Policy`), gộp chung
  card với "Privacy options" (mục này vẫn chỉ hiện khi UMP yêu cầu). Play bắt buộc app có
  quảng cáo phải mở được privacy policy từ trong app.
- Thêm string `privacy_policy_url` — hiện là URL Blogspot tạm, có TODO(release).
- Soạn `STORE_LISTING_VA_PRIVACY.txt`: toàn bộ nội dung store listing (tên, short/full
  description, danh sách tài sản đồ hoạ), nội dung privacy policy dạng HTML dán thẳng vào
  Blogspot, và bảng trả lời cho mọi tờ khai bắt buộc trong Play Console (Data safety,
  Content rating, Target audience, Ads, App access).
- Kiểm chứng: `lintDebug` **0 cảnh báo**, `bundleRelease` SUCCESSFUL → `app-release.aab`
  (8.2 MB, **chưa ký** vì chưa có keystore).
- **Tài sản đồ hoạ cho store** (`tools/make_store_graphics.py` → thư mục `store/`):
  `icon-512.png` và `feature-graphic-1024x500.png`, dựng từ chính hình hoa sen của
  icon app nên không lệch nhận diện. Hình hoa sen tách ra `tools/lotus.py` để
  `make_launcher_icons.py` và script store dùng chung một nguồn toạ độ.
  - Ở khổ lớn, năm cánh hoa dính thành một khối trắng nên đã khoét khe tách cánh.
    Khe được khoét **trong suốt** (không tô màu nền) để lộ đúng nền gradient bên dưới —
    tô màu nền sẽ để lại viền tối lem ra khi nền không phẳng.
  - Cũng sửa một gai nhọn lọt màu nền ở đáy hoa, do khe hở tóc chỗ ba cánh gặp nhau.
  - Icon lưu RGBA (Play đòi PNG 32-bit) nhưng alpha đặc hoàn toàn; ảnh bìa giữ RGB
    vì Play không nhận ảnh bìa có kênh alpha.
- **Đồng bộ icon launcher với icon store** (2026-08-17):
  - `ic_launcher_foreground.xml`: mỗi cánh thêm `strokeColor="#2F6B5C"` (đúng màu nền
    icon) `strokeWidth="0.5"`. Vẽ theo thứ tự chồng lớp nên viền của cánh sau khoét khe
    qua cánh trước; viền nằm trên đường bao ngoài trùng màu nền nên chìm.
  - `make_launcher_icons.py`: dùng chung `lotus.mask(gap=...)` với icon store, khe rộng
    đúng 0.5 đơn vị viewport như trong vector.
  - Sửa luôn một lệch có sẵn: PNG dự phòng (API 24–25) vẽ nguyên khung 108dp nên hoa sen
    chỉ chiếm 47%, trong khi launcher trên Android 8+ chỉ hiện vùng giữa 72dp nên hoa sen
    chiếm 71% — cùng một icon mà hai đời máy nhìn khác hẳn. PNG giờ dựng đúng vùng 18..90.
  - Bản **monochrome** (themed icon Android 13+) vẫn để đặc: hệ thống tô nó bằng một màu
    duy nhất nên khe chỉ hiện được nếu là vùng trong suốt, mà stroke trong vector không
    khoét trong suốt được. Themed icon vốn là bóng đặc đơn giản nên để vậy là đúng.
  - Kiểm chứng trên máy thật: cài lại rồi mở App info, chụp icon do Android dựng, so với
    PNG mipmap và icon store — cùng một hình, cùng khe tách cánh.
- **5 screenshot điện thoại** (`tools/make_store_screenshots.py` → `store/screenshots/`):
  chụp trên máy thật Redmi Note 13 Pro+ (Android 16, 1220×2712), ảnh gốc giữ ở
  `store/screenshots-raw/`.
  - Chụp lúc máy **offline** để banner AdMob không nạp quảng cáo test — Play không
    nhận screenshot dính chữ "Test Ad".
  - Cắt bỏ thanh trạng thái (icon thông báo, sóng 2 SIM của máy) và thanh điều hướng
    hệ thống, rồi đặt lên nền sage kèm một dòng chú thích, xuất **1242×2208**.
    Ảnh gốc 9:20 không hợp lệ với Play, phải là 9:16.
  - Màn buổi tập và màn nghỉ ít nội dung nên chỗ banner để trống thành dải trắng lớn;
    đã thêm bước tự cắt dải nền trơn ở trên/dưới rồi căn giữa khung.
  - HyperOS chặn `adb shell input` cho tới khi bật thêm "USB debugging (Security
    settings)" — khác với "USB debugging" thường. Không có nó thì cài được app
    nhưng không điều khiển được máy.

**Còn lại của GĐ 9**
1. Tạo keystore release + `keystore.properties` → build AAB **có ký**. Sao lưu keystore
   ở nơi an toàn: mất khoá là vĩnh viễn không update được app.
2. Thay 3 AdMob test ID trong `strings.xml` bằng ID thật (chủ dự án sẽ cung cấp).
   Publish với ID test của Google là vi phạm chính sách AdMob.
3. Tạo page Blogspot từ `STORE_LISTING_VA_PRIVACY.txt` → dán URL vào `strings.xml`
   **và** Play Console (hai chỗ phải trùng nhau).
4. Xác nhận `play_more_apps` trỏ đúng tài khoản nhà phát hành.
5. ~~Icon 512×512, feature graphic 1024×500, screenshot điện thoại~~ — xong hết.
6. Cài bản release **có ký** lên máy thật, đi hết luồng với quảng cáo thật.
7. Upload lên Internal testing chạy thử trước, rồi mới lên Production.

## GĐ 6 — Thu thập đồng ý (UMP)
- `ui/ads/ConsentManager.kt`: `requestConsentInfoUpdate` → `loadAndShowConsentFormIfRequired` → chỉ khi `canRequestAds()` mới `MobileAds.initialize` (chạy trên `Dispatchers.IO`) và bật `LocalAdsEnabled`.
- Banner/interstitial **không** yêu cầu quảng cáo trước khi có đồng ý.
- Mục "Privacy options" trong Cài đặt chỉ hiện khi `privacyOptionsRequirementStatus == REQUIRED` (bắt buộc theo chính sách Google).
- Đã kiểm chứng cả hai vùng: ngoài EEA (`gdprApplies=0`, không hiện form, quảng cáo chạy ngay) và giả lập EEA bằng `ConsentDebugSettings` (hiện form → bấm Consent → quảng cáo mới nạp → mục Privacy options xuất hiện). Biến `DEBUG_TEST_DEVICE_HASHED_ID` đã trả về `null`.

## GĐ 8 — Icon + R8
- Icon mới: hoa sen trắng trên nền sage. `mipmap-anydpi-v26` adaptive + **monochrome** (themed icon Android 13+), kèm PNG dự phòng 5 mật độ cho API 24–25 (sinh từ đúng đường dẫn vector).
- Release: `isMinifyEnabled` + `isShrinkResources` = true. **APK 25 MB → 4.2 MB.**
- Cấu hình ký đọc từ `keystore.properties` ở thư mục gốc (đã cho vào `.gitignore`); chưa có file thì bản release vẫn build được nhưng không ký.
- Bug do R8 đã tìm và sửa: bản release crash ngay khi mở — R8 xoá lớp `WorkDatabase_Impl` mà Room nạp bằng `Class.forName` (WorkManager đi kèm AdMob). Đã thêm `-keep class * extends androidx.room.RoomDatabase { <init>(); }`.
- Đã cài **bản release có minify** (ký tạm bằng debug key) lên Pixel_6 và đi lại các luồng: không crash, ảnh/JSON/quảng cáo đều còn nguyên.

## Kiến trúc hiện tại
```
com.coolbean.dailypractice
├─ MainActivity.kt              // Activity duy nhất, toàn bộ UI là Compose
├─ audio/SessionSounds.kt       // SoundPool, giải phóng theo vòng đời
├─ data/                        // Pose, PoseRepository (JSON), Difficulty, SettingsRepository (DataStore)
└─ ui/
   ├─ theme/                    // Bảng màu sage + đất nung, sáng/tối
   ├─ components/               // CircularTimer, PoseImage
   ├─ ads/                      // BannerAd (adaptive), InterstitialAdController
   ├─ navigation/AppNavigation.kt
   ├─ home/ poses/ session/ tips/ settings/
   └─ PoseImages.kt             // ánh xạ tên ảnh → R.drawable (không dùng reflection)
```

## Ánh xạ Cũ → Mới
| Bản gốc | Bản mới |
|---|---|
| `MainActivity` (drawer + 5 nút) | `HomeScreen` + bottom navigation 4 tab |
| `ListExercises` + `ListExercisesAdapter` | `PoseListScreen` (LazyColumn) |
| `PlayYogaGuide` | `PoseDetailScreen` (đồng hồ riêng từng tư thế) |
| `PlayDailyYoga` (416 dòng) | `SessionViewModel` + `SessionScreen` |
| `ListTips` / `TipsDetail` + `AdapterListTip` | `TipsScreen` / `TipDetailScreen` |
| `Setting` / `SettingAbout` / `SettingDifficulty` | `SettingsScreen` / `AboutScreen` / `DifficultyScreen` |
| `Calendar` (màn hình chết) | đã xoá |
| `Exercises` / `ItemTip` / `ItemSetting` (model) | `Pose` (@Serializable) / `Tip` / bỏ |
| `EXERCISES.sqlite` + copy thủ công | `assets/poses.json` + `PoseRepository` (coroutines) |
| `SharedPreferences("TimeWorkout")` | DataStore `settings` (+ migration `THOIGIAN`) |
| ID quảng cáo của chủ cũ | test ID Google (TODO thay ID thật) |

## Bug/nợ kỹ thuật đã xử lý
- MediaPlayer không `release()` → thay bằng `SoundPool`, giải phóng trong `DisposableEffect`.
- `CountDownTimer` chạy tiếp sau khi thoát → timer nằm trong `viewModelScope`, huỷ theo ViewModel.
- Copy DB trên main thread → đọc JSON một lần trên `Dispatchers.IO`.
- Prefs ghi bằng key `null` (`KEY_DB_VER`) → không còn.
- "RATE US" mở Play Store 2 lần → đã sửa.
- `Resources.getIdentifier()` cho ảnh (R8 không thấy) → bảng ánh xạ tĩnh.
- `onBackPressed()` mất tác dụng trên Android 15+ → dùng `BackHandler`; **đã gỡ** cờ tạm `enableOnBackInvokedCallback="false"`.
- Dead code: `Calendar`, toàn bộ layout XML, `ids.xml`, `drawables.xml`, `dimens.xml`, menu, 33 ảnh thừa, 5 file âm thanh thừa, 20 string-array không dùng, ~40 string chết.

## Kiểm chứng thực tế (Pixel_6, thao tác chạm thật)
Home → Poses → chi tiết tư thế (đồng hồ) → Tips → chi tiết tip → Settings → Practice length (chọn Hard → Save → **60s được giữ sau khi quay lại Home**) → buổi tập (Start → đếm ngược → Done → nghỉ 20s + xem trước tư thế kế → Back → hỏi xác nhận). Banner + interstitial test hiển thị đúng. Giao diện tối kiểm tra riêng: đọc tốt.
Không có FATAL EXCEPTION trong toàn bộ quá trình.

## Sửa sau khi chủ dự án báo lỗi (2026-08-16)
**Triệu chứng:** máy vẫn phát tiếng còi/chuông dù không mở app.
**Nguyên nhân:** đồng hồ đếm ngược nằm trong `viewModelScope`/`LaunchedEffect` nên vẫn chạy
khi app xuống nền (bấm Home, chuyển app) — đo được: 27 giây tụt còn 12 sau ~15 giây ở nền.
Bản gốc cũng có lỗi này (`CountDownTimer` không huỷ ở `onPause`), tôi đã bỏ sót vì lúc test
chỉ bấm Back (huỷ ViewModel) chứ chưa thử nút Home.
**Cách sửa:**
- `SessionViewModel.pause()/resume()`: huỷ đồng hồ khi màn hình rời trạng thái RESUMED,
  chạy tiếp đúng số giây còn lại khi quay lại. Gắn bằng `LifecycleResumeEffect`.
- Tiếng báo chỉ thu ở trạng thái RESUMED (`repeatOnLifecycle`), không phát dưới nền.
- `PoseDetailScreen` cũng dừng/chạy tiếp theo vòng đời màn hình.
- Thêm `keepScreenOn` khi đang bấm giờ để màn hình không tự tắt giữa buổi tập
  (nếu không, tắt màn hình sẽ làm dừng đồng hồ).
**Đã kiểm chứng lại (cả bản debug và bản release có R8):** để nền 20–25 giây, đồng hồ chỉ
hụt 1 giây do thao tác (15→14, 27→27, 27→26) và chạy tiếp bình thường sau khi quay lại.

## GĐ 7 — Viết lại nội dung (phần văn bản)
- **10 mô tả tư thế** trong `assets/poses.json`: viết mới hoàn toàn theo một khuôn thống nhất —
  một câu nói tư thế này để làm gì, 4–5 bước đánh số, rồi một đoạn lưu ý an toàn/biến thể dễ hơn.
  Đã thêm trường `sanskrit` (hiện dưới tên tiếng Anh ở màn chi tiết và trong danh sách).
- **12 mẹo** trong `arrays.xml`: viết mới cả tiêu đề lẫn nội dung.
- Đã rà lại: không còn dấu vết văn bản gốc (`Fold a thick blanket`, `Dandasana (Staff Pose)`,
  `Mr. Stick`, `Bhagavad Gita`, `sticky mat`... đều trả về rỗng).
- Nội dung mới nhấn vào an toàn (khi nào nên lùi lại, biến thể nhẹ hơn) — hợp với yêu cầu của
  Google Play với app sức khoẻ, và cũng khác hẳn giọng văn bản gốc.

### Ảnh tư thế
Chủ dự án chọn **giữ ảnh cũ và đổi màu trang phục**. Đã đổi bằng `tools/recolor_poses.py`
(dịch hue theo vùng, giữ nguyên sắc độ nên không bị bệt): áo tím `#BF56F0` → đất nung
`#C8613C`, quần tím sẫm `#473A61` → sage sẫm `#2F4A42`; da và tóc giữ nguyên. Ảnh mới
khớp bảng màu app.

> **⚠️ Cảnh báo đã nêu với chủ dự án:** đổi màu KHÔNG gỡ được rủi ro bản quyền — ảnh sửa lại
> vẫn là tác phẩm phái sinh của ảnh gốc chưa rõ nguồn. Chủ dự án đã biết và quyết định chấp
> nhận rủi ro này. Muốn sạch hoàn toàn thì phải thay bằng ảnh có giấy phép rõ ràng.

## Dọn sạch di sản (2026-08-16, theo yêu cầu "xoá tất cả dấu vết cũ")
Đã rà toàn bộ repo — file, tài nguyên, code — và xoá những gì không còn ai dùng.

**Xoá hẳn**
- `app/libs/` (rỗng, di sản `fileTree(dir: 'libs')` của bản Gradle cũ)
- `app/release/` (rỗng), `app/src/test/`, `app/src/androidTest/` (rỗng, chưa từng có test)
- `.idea/` — cấu hình IDE trỏ tới `YogaDaily.iml` đã xoá; Android Studio tự tạo lại khi mở
- Hàm chết: `PoseRepository.pose()`, `PosesViewModel.pose()` (không chỗ nào gọi)
- `testInstrumentationRunner` + `testImplementation(junit)` + `junit` trong version catalog

**Thay mới**
- `README.md`: từ hướng dẫn Bitbucket của repo gốc → tài liệu thật của dự án
- `gradlew`, `gradlew.bat`, `gradle-wrapper.jar`: file từ 2017 → sinh lại bằng chính Gradle
- `app/.gitignore`: bỏ dòng `release/*.apk` không còn nghĩa
- 10 ảnh tư thế: `drawable/` → `drawable-nodpi/` (ảnh không theo mật độ, tránh bị phóng to vô ích)

**Sửa hết cảnh báo lint (27 → 0)**
- `IconLocation` ×10 → chuyển sang `drawable-nodpi`
- `LocalContextGetResourceValueCall` ×5, `LocalContextResourcesRead` ×2 → `stringResource` /
  `stringArrayResource` thay cho `context.getString` / `context.resources`
- `PluralsCandidate` ×2 → `seconds_hold` và `session_done_message` thành `plurals`
- `EmptySuperCall`, `RedundantLabel`, `UseKtx` (`Uri.parse` → `String.toUri`)
- `OldTargetApi` → targetSdk 36 → **37** (máy test đang chạy API 37, đã chạy lại toàn bộ luồng)
- `NewerVersionAvailable`/`AndroidGradlePluginVersion` → Gradle 9.6.1 → **9.7.0**, Kotlin 2.3.21 → **2.4.10**

**Kiểm chứng sau khi dọn:** build debug + release đều SUCCESSFUL, `lintDebug` **0 cảnh báo**,
cài bản release có R8 lên Pixel_6 và đi hết các luồng — không crash. APK release 4.1 MB.

Ghi chú: banner quảng cáo chuyển sang inline adaptive giới hạn 60dp — bản "large anchored"
(API thay thế cho hàm đã khai tử) cao tới ~100dp, chiếm nhiều màn hình và để lại viền đen
quanh mẫu quảng cáo thấp hơn.

## Lịch sử commit (nhánh `renew/compose`)
Toàn bộ công việc nằm trên nhánh riêng, **chưa merge vào `master` và chưa push lên Bitbucket**
(`origin` = `bitbucket.org/sandycool622/yoga-daily`). Commit `efbb0d5` là ảnh chụp nguyên trạng
bản cũ — muốn quay lại bất cứ lúc nào chỉ cần `git checkout master`.

- `efbb0d5` chore: snapshot baseline truoc khi renew
- `a293799` build: hien dai hoa toolchain (Gradle 9.6.1 / AGP 9.3.1 / JDK 21) + AndroidX + AdMob 25
- `435534f` refactor: doi dinh danh app sang com.coolbean.dailypractice / Easy Daily Yoga
- `71c5449` feat: viet lai toan bo app bang Kotlin + Jetpack Compose (Material 3)
- `ea70807` chore: bo theo doi thu muc .kotlin
- `c05b3e6` feat: UMP consent, icon launcher moi, bat R8 cho ban release
- `5056ecc` fix: dung dong ho va tieng bao khi app xuong nen
- `40df453` content: viet lai toan bo mo ta tu the va meo tap
- `781845c` assets: doi mau trang phuc 10 anh tu the cho khop bang mau app
- `d55e1b0` chore: don sach di san cua du an cu, lint ve 0 canh bao
- `459c40e` chore: tools chay duoc tu bat ky may nao
- `d367bec` chore: bo __pycache__ khoi repo

## Còn tồn đọng
- **GĐ 9**: xem danh sách 7 việc ở mục "GĐ 9 — Phát hành" bên trên.
- `android:allowBackup="true"` nhưng chưa khai `dataExtractionRules`/`fullBackupContent` —
  không chặn phát hành, nhưng nên khai rõ để backup DataStore đúng ý.
- Screenshot tablet chưa có (không bắt buộc, nhưng thiếu thì Play gắn nhãn
  "not designed for tablets" ở mục tablet).
- Hoa sen ở icon launcher chiếm 71% khung hiển thị, ở icon store là 60%. Chênh lệch này
  là quy ước thường thấy (icon Play để thoáng hơn icon launcher), không phải lỗi. Muốn
  bằng đúng nhau thì thu hình trong `ic_launcher_foreground.xml` lại còn 0.847 lần.
- ⚠️ Rủi ro bản quyền 10 ảnh tư thế vẫn còn nguyên (đổi màu không gỡ được rủi ro).
  Chủ dự án đã biết và chấp nhận. Lên store công khai thì rủi ro takedown là thật.
- File DB cũ `EXERCISES.sqlite` còn sót trong thư mục dữ liệu của người dùng đã cài bản cũ
  (vô hại — mà thực ra không còn liên quan: package đã đổi nên đó là app khác hẳn).

## Việc kế tiếp
Chờ chủ dự án: (a) AdMob ID thật, (b) tạo keystore, (c) tạo page Blogspot từ
`STORE_LISTING_VA_PRIVACY.txt`. Có đủ 3 thứ là build được AAB có ký để nộp.
