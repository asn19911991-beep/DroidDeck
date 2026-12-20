# Galaxy J7 Prime 2 (SM-G611F) — ARMv7 uyumluluk denetimi

**Durum: Uygun değil — mevcut DroidDeck oyun çalışma zinciri bu telefona ARMv7 portuyla taşınamaz.** Bu rapor APK değildir.
**Hedef cihaz:** Samsung Galaxy J7 Prime 2, Android 9, kullanıcının bildirdiği 32 bit `armeabi-v7a` Android ortamı, Mali-T830 MP1, 3 GB RAM.

## Doğrulanan proje engelleri

1. `app/build.gradle` içindeki NDK `abiFilters` yalnızca `arm64-v8a` içeriyor. Mevcut uygulama APK'sı ARMv7 için derlenmiyor.
2. `app/src/main/jniLibs` altında görünen yerel kitaplık dizini yalnızca `arm64-v8a`. İncelenen örnekler arasında `libffi.so`, PulseAudio kitaplıkları ve Wayland kitaplığı var. Bunların ARMv7 karşılıkları depoda görünmüyor.
3. `app/src/main/AndroidManifest.xml`, Vulkan 1.1 donanım özelliğini (`0x401000`) zorunlu ilan ediyor.
4. `app/src/main/cpp/CMakeLists.txt` NPU kodunu yalnızca `arm64-v8a` için ekliyor. Ayrıca proje; Wayland compositor, Android XR, Quest XR, frame-generation, GPU/device-info, video encode ve ddexec gibi birden fazla yerel C/C++ hedefi içeriyor. ABI filtresini değiştirmek bunların ARMv7 uyumlu olmasını sağlamaz.
5. Gradle yapılandırması isteğe bağlı VITURE ve UVC SDK'larında da `arm64-v8a` kitaplıklarını bekliyor.
6. `tools/build_local.sh` Linux misafir/preload bileşenlerini açıkça `aarch64-linux-gnu` araçlarıyla derliyor ve çıktıları `app/src/main/jniLibs/arm64-v8a` altına koyuyor. Yani yalnızca Android ABI filtresini değiştirmek, APK'nın içindeki Linux çalışma zamanı bileşenlerini ARMv7 yapmaz.
7. Resmî README, Android 9+ şartının yanında Adreno 730 veya daha yeni GPU'ları hedefliyor; Mali GPU'ları deneysel olarak tanımlıyor. J7 Prime 2'nin Mali-T830 GPU'su bu nedenle desteklenen hedef sınıfında değil.

## Sonuç

Bu cihazda yalnızca uygulama arayüzünü açan bir ARMv7 deneme APK'sı teorik olarak ayrı bir çalışma olabilir; ancak bu, DroidDeck'in Steam/Proton oyun çalışma zincirini çalıştıracağı anlamına gelmez. Depoda Android ARMv7 yerel kitaplık seti görünmüyor ve Linux çalışma zamanı AArch64 olarak derleniyor. Bu yüzden sahte `armeabi-v7a` etiketi eklemek, Vulkan kontrolünü gelişigüzel kaldırmak veya ARM64 dosyalarını ARMv7 diye paketlemek doğru değil.

**Karar:** Bu telefon için çalışan oyun oynatma hedefiyle DroidDeck ARMv7 portuna devam etmek teknik olarak gerçekçi görünmüyor. Mevcut cihazda çalışan bir APK ve oyun desteği varmış gibi sunulmayacak.

## Doğrulama için eksik cihaz verisi

Telefonun gerçek ABI ve Vulkan sürücüsünü raporlayan çıktısı henüz alınmadı. Bu bilgi, cihazın 32 bit Android ortamını ve Vulkan özelliğini kesinleştirmek için yararlı olabilir; ancak yukarıdaki ARM64 çalışma zamanı engellerini tek başına çözmez.

## Yapılmayanlar

- `arm64-v8a` filtresi `armeabi-v7a` olarak değiştirilmedi.
- Vulkan gereksinimi kaldırılmadı.
- ARM64 yerel kitaplıkları ARMv7 olarak yeniden adlandırılmadı veya paketlenmedi.
- Çalıştığı doğrulanmamış APK yayımlanmadı.
