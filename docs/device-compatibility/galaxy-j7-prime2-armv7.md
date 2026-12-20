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


## Gerçek cihaz teşhis sonucu (2026-12-20)

Kullanıcının Galaxy J7 Prime 2 cihazında çalıştırdığı Device Check APK'sı aşağıdaki değerleri raporladı:

- Model: `samsung SM-G611F`
- Android: 9 / API 28
- Desteklenen ABI'ler: `armeabi-v7a, armeabi`
- 64 bit ABI: yok
- EGL: `1.4 Android META-EGL`
- GL vendor: `ARM`
- GL renderer: `Mali-T830`
- GL version: `OpenGL ES 3.2 v1.r28p0-01rel0`
- RAM: 2.75 GiB; ölçüm anında kullanılabilir RAM yaklaşık 0.87 GiB
- Boş uygulama veri alanı: yaklaşık 4.48 GiB

Bu sonuç, cihazın çalışan Android grafik sürücüsünün Mali-T830 olduğunu ve OpenGL ES 3.2 sunduğunu doğrular. Bu, Vulkan 1.1 desteğinin doğrulandığı anlamına gelmez: Android PackageManager'ın Vulkan özellik bildirimleri `YES` olsa da teşhis uygulaması Vulkan fiziksel cihazını veya sürücü API sürümünü sorgulamamıştır. Dolayısıyla Vulkan uyumluluğu hâlâ doğrulanmamıştır.

Gerçek cihaz çıktısı, önceki ABI tespitini de doğrular: bu kurulumda 64 bit Android ABI yoktur. Bu nedenle mevcut AArch64/ARM64 yerel çalışma zamanı bileşenleri bu telefonda doğrudan çalıştırılamaz. Mali-T830 ve OpenGL ES 3.2 bilgisi bu temel ARM64 engelini değiştirmez.

**Güncel karar:** Galaxy J7 Prime 2 üzerinde mevcut DroidDeck oyun çalışma zincirinin çalışacağına dair dayanak yoktur; mevcut proje yapısı ve gerçek cihaz ABI'si nedeniyle bu telefon için oynanabilir bir ARMv7 portu hedefi desteklenmiyor. Teşhis APK'sı yalnızca donanım/driver bilgisi toplar; oyun çalıştırmaz.


## Source-level runtime blocker confirmed

A further source inspection confirms this is not just an APK ABI-filter issue:

- `app/src/main/java/com/droiddeck/launcher/runtime/NativeGuest.kt` searches only for `ld-linux-aarch64.so.1` in the installed Linux root filesystem.
- The native guest library search path includes `usr/lib/aarch64-linux-gnu`.
- `app/src/main/cpp/CMakeLists.txt` builds multiple native libraries and executables as part of the Android application; adding `armeabi-v7a` to Gradle alone would not provide ARMv7 builds of these components.
- The app's `Application.onCreate()` initializes `NativeGuest` as part of normal startup, so the aarch64 guest runtime is a core execution path, not an optional icon or settings screen.

This means a real ARMv7 port would need, at minimum, an ARMv7 Linux rootfs and loader, a matching ARMv7 native hook/preload implementation, ARMv7 builds of the Android JNI targets, and an audited replacement for every aarch64-only dependency. Those assets are not present in the current branch.

**Engineering decision:** do not change `abiFilters` to include ARMv7 in the production app until this runtime chain exists. Doing so would risk producing an APK that installs but cannot start a game session. No ARMv7 playable build is claimed.
