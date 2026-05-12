today (2026-05-12) suddenly application "hard mauve quill dale" is appear in my android, i never install it. 
i ask gemini, then it lead me to found out that my previous Hadits apk became that apk. 

it is package:com.calonsarjana.HaditsAtTirmidziTerjemahan

```
$ adb shell dumpsys package com.calonsarjana.HaditsAtTirmidziTerjemahan | grep -E "installerPackageName|installSource"
installerPackageName=com.android.vending

$adb shell dumpsys package com.calonsarjana.HaditsAtTirmidziTerjemahan | grep -i "firstInstallTime"
firstInstallTime=2024-01-06 14:30:37

$ adb shell pm path com.calonsarjana.HaditsAtTirmidziTerjemahan
package:/data/app/~~5rfyhe-uJ1SN98p1k9yd4Q==/com.calonsarjana.HaditsAtTirmidziTerjemahan-VZsciUKB6ISSxNGi2ujMOA==/base.apk
package:/data/app/~~5rfyhe-uJ1SN98p1k9yd4Q==/com.calonsarjana.HaditsAtTirmidziTerjemahan-VZsciUKB6ISSxNGi2ujMOA==/split_config.en.apk
package:/data/app/~~5rfyhe-uJ1SN98p1k9yd4Q==/com.calonsarjana.HaditsAtTirmidziTerjemahan-VZsciUKB6ISSxNGi2ujMOA==/split_config.in.apk
package:/data/app/~~5rfyhe-uJ1SN98p1k9yd4Q==/com.calonsarjana.HaditsAtTirmidziTerjemahan-VZsciUKB6ISSxNGi2ujMOA==/split_config.ms.apk
package:/data/app/~~5rfyhe-uJ1SN98p1k9yd4Q==/com.calonsarjana.HaditsAtTirmidziTerjemahan-VZsciUKB6ISSxNGi2ujMOA==/split_config.xhdpi.apk

$ adb pull /data/app/\~\~5rfyhe-uJ1SN98p1k9yd4Q==/com.calonsarjana.HaditsAtTirmidziTerjemahan-VZsciUKB6ISSxNGi2ujMOA==/*.apk .

$ aapt dump badging base.apk | grep -E "package|launchable-activity|label"
package: name='com.calonsarjana.HaditsAtTirmidziTerjemahan' versionCode='39' versionName='39.3
9.39' platformBuildVersionName='15' platformBuildVersionCode='35' compileSdkVersion='35' compi
leSdkVersionCodename='15'             
application-label:'Hard Mauve Quill Dale'
application: label='Hard Mauve Quill Dale' icon='res/mipmap-mdpi-v4/ic_launcher.png'
launchable-activity: name='com.calonsarjana.HaditsAtTirmidziTerjemahan.MainActivity'  label='' icon=''
feature-group: label=''
```

i already put the exported jadx to jadx_source directory.

codex (chatgpt 5.5) said that :

```
The most likely explanation is that the developer reused the existing Hadits package name and signing identity to push a completely different app as an update.
This lets Android/Google Play treat it as an update to the old app rather than a new installation. From the user's perspective, a Hadits app can suddenly appear as `Hard Mauve Quill Dale`.
That is deceptive or at least poor release practice, but the APK set reviewed here does not show malware behavior.
```

for full analysis result you can read analysis_result.md.
