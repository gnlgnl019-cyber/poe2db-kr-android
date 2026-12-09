# 배포판 난독화 규칙.
# 앱 코드를 통째로 남기면 난독화 비율이 떨어지므로, 이름으로만 찾히는 자리만 정확히 남긴다.

# 웹뷰 JS 브리지를 붙일 때를 대비한 표시 (지금은 쓰지 않는다).
-keepattributes JavascriptInterface
-keepattributes *Annotation*
-keepattributes Signature,InnerClasses,EnclosingMethod

# 레이아웃 XML이 클래스 이름으로 직접 만드는 커스텀 뷰.
# 이름이 바뀌면 LayoutInflater가 찾지 못해 화면이 뜨는 순간 튕긴다.
-keep class com.sunuhwi.poe2dbkr.BottomTabBar { <init>(...); }
-keep class com.sunuhwi.poe2dbkr.SparklineView { <init>(...); }
-keep class com.sunuhwi.poe2dbkr.TreeCanvasView { <init>(...); }
-keep class com.sunuhwi.poe2dbkr.BattleCanvasView { <init>(...); }

# 매니페스트에 적힌 액티비티 (시스템이 이름으로 찾아 만든다).
-keep class com.sunuhwi.poe2dbkr.MainActivity { <init>(); }

# 저장해 둔 콤보를 이름으로 다시 읽으므로(SkillMotion.valueOf/ComboRole.valueOf)
# 두 enum의 상수 이름은 바꾸지 않는다. 나머지 멤버는 그대로 줄인다.
-keepnames enum com.sunuhwi.poe2dbkr.SkillMotion { *; }
-keepnames enum com.sunuhwi.poe2dbkr.ComboRole { *; }
-keepclassmembers enum * {
    public static **[] values();
    public static ** valueOf(java.lang.String);
}

# 스택트레이스에서 줄 번호가 어긋나지 않게 한다.
-keepattributes SourceFile,LineNumberTable
-renamesourcefileattribute SourceFile

-dontwarn org.jetbrains.annotations.**
