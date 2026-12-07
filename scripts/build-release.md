# 릴리스 빌드 (AAB·APK)

```bash
export JAVA_HOME=/workspace/.toolchain/jdk-17.0.21.1+2
export PATH=$JAVA_HOME/bin:$PATH
export GRADLE_USER_HOME=/workspace/.toolchain/gradle-home

./gradlew --offline --no-daemon --max-workers=1 --console=plain \
  -Dorg.gradle.jvmargs="-Xmx1100m -Xss1m -XX:MaxMetaspaceSize=256m -XX:ReservedCodeCacheSize=96m -XX:+UseSerialGC -XX:ActiveProcessorCount=1 -Dfile.encoding=UTF-8" \
  :app:bundleRelease
```

APK는 `:app:assembleRelease`로 따로 만든다. 한 번에 두 태스크를 돌리면 R8과 번들 묶기가 겹쳐
메모리가 모자라므로 하나씩 실행한다.

결과물

- `app/build/outputs/bundle/release/app-release.aab`
- `app/build/outputs/apk/release/app-release.apk`

## 메모리

빌드 환경의 프로세스 데이터 한도가 2GB(`ulimit -d`)라 기본 설정(`-Xmx2048m`)으로는 R8 단계에서
JVM이 죽는다(`hs_err_pid*.log`: `Native memory allocation (mmap) failed`). 위처럼 힙을 1.1GB로
줄이고 스택·GC 스레드를 줄이면 이 앱 규모에서는 충분히 빌드된다.

## 키

`keystore.properties`(또는 `KEYSTORE_PATH`·`KEYSTORE_PASSWORD`·`KEY_ALIAS`·`KEY_PASSWORD` 환경 변수)의
업로드 키로 서명한다. 서명 확인:

```bash
/workspace/.toolchain/android-sdk/build-tools/36.0.0/apksigner verify --print-certs \
  app/build/outputs/apk/release/app-release.apk
```
