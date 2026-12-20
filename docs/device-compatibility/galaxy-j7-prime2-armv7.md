# Galaxy J7 Prime 2 (SM-G611F) — ARMv7 uyumluluk denetimi

**Durum:** Ön inceleme; çalışan ARMv7 APK'sı değildir.  
**Hedef cihaz:** Samsung Galaxy J7 Prime 2, Android 9, kullanıcının bildirdiği 32 bit `armeabi-v7a` Android ortamı, Mali-T830 MP1, 3 GB RAM.

## İlk bulgular

1. `app/build.gradle` içindeki NDK `abiFilters` yalnızca `arm64-v8a` içeriyor. Bu nedenle mevcut APK yapılandırması ARMv7 APK üretmiyor.
2. `app/src/main/AndroidManifest.xml` Vulkan donanım özelliğini `0x401000` sürümünde zorunlu ilan ediyor. Bu gereksinimin J7 Prime 2'nin gerçek Android sürücüsünde karşılanıp karşılanmadığı cihazdan alınmış Vulkan özellik dökümüyle doğrulanmalı.
3. `app/src/main/cpp/CMakeLists.txt` ve yerel bağımlılıklar Android ABI'sine göre derleniyor; NPU bileşeni özellikle `arm64-v8a` koşuluna bağlı. Uygulamanın yalnızca ABI filtresini değiştirmek yeterli değil.
4. VITURE ve UVC gibi isteğe bağlı yerel SDK yolları da mevcut Gradle doğrulamasında `arm64-v8a` dosyaları bekliyor.
5. DroidDeck'in Steam/Proton/FEX çalışma zincirinin ARMv7 için eşdeğer yerel ikilileri ve bağımlılıkları bu ön incelemede doğrulanmadı. Bu nedenle ARMv7 derlemesi veya oyun çalışması vaat edilemez.

## Güvenli port sırası

- [ ] Cihazdan gerçek ABI listesini ve Vulkan API/uzantı özelliklerini doğrula.
- [ ] Android uygulama katmanındaki ARM64-only JNI kitaplıklarını ve önceden derlenmiş ikilileri envanterle.
- [ ] Her yerel bağımlılığın ARMv7 kaynağı/derleme hedefi ve lisansını doğrula.
- [ ] ARMv7 için derlenemeyen özellikleri açıkça devre dışı bırak; sahte ABI desteği ekleme.
- [ ] Önce yalnızca uygulamanın açılması ve temel arayüz için CI derlemesi/testi yap.
- [ ] Ardından runtime, grafik sürücüsü, Steam oturumu ve oyun başlatmayı cihaz üzerinde ayrı ayrı test et.

## Şimdilik yapılmayanlar

- `arm64-v8a` filtresi `armeabi-v7a` olarak değiştirilmedi.
- Vulkan zorunluluğu kaldırılmadı.
- ARM64 yerel kitaplıkları ARMv7 olarak yeniden adlandırılmadı veya paketlenmedi.
- Test edilmemiş APK üretilmiş gibi sunulmadı.

Bu not, port çalışmasının ilk teknik kontrol listesidir. Gerçek cihaz uyumluluğu kanıtlanmadan yayın APK'sı oluşturulmayacaktır.
