# APK Analysis Result

## Summary

The APK set appears to be an intentional replacement of the old Hadits app package with a different app: an offline slide puzzle game named `Hard Mauve Quill Dale`.

I did not find evidence of malicious behavior in the APKs provided. The behavior is still deceptive from a user-trust perspective because the package name remains:

```text
com.calonsarjana.HaditsAtTirmidziTerjemahan
```

but the installed app label and behavior are no longer a Hadits/Tirmidzi app.

## APKs Checked

Files reviewed from `apk`:

```text
base.apk
split_config.en.apk
split_config.in.apk
split_config.ms.apk
split_config.xhdpi.apk
base.dm
```

SHA-256:

```text
d18e8ad5e0395c40ea35b3d5e12fc0d68253b314ca5c8894a0a656e468e25904  base.apk
89b412d10454d1e318c62c5c8b6928775b477a7ad00aa5513bf07e30ca59c8e6  split_config.en.apk
f90a4eed6c59c7e8719ff35f6585e63e128528cae17c40fd035af22513cb3d77  split_config.in.apk
7cbb654e78944420c56cd9a47c27937ad236c63bea996fba689b605895565c57  split_config.ms.apk
fc6b0a3d4e5f14dcc774ce8b47a25c8298726526629628f439ff0555798d474c  split_config.xhdpi.apk
48a3ff0d11da1f5fcf5ec063f6e213feb9c271d90588f22f399af14239daae6d  base.dm
```

## Package Metadata

From `aapt dump badging apk/base.apk`:

```text
package: name='com.calonsarjana.HaditsAtTirmidziTerjemahan'
versionCode='39'
versionName='39.39.39'
sdkVersion:'21'
targetSdkVersion:'35'
application-label:'Hard Mauve Quill Dale'
launchable-activity: name='com.calonsarjana.HaditsAtTirmidziTerjemahan.MainActivity'
```

The manifest also marks the app category as `game`.

## Signing Certificate

All APK splits are signed with the same certificate:

```text
Owner: CN=Calon Sarjana, L=Indonesia, ST=Lampung, C=ID
Issuer: CN=Calon Sarjana, L=Indonesia, ST=Lampung, C=ID
SHA256: 23:42:88:CE:7D:40:09:C3:85:4F:9E:71:FD:9F:54:04:90:36:4E:64:06:73:E9:96:B9:27:C6:00:28:5E:C8:24
```

This suggests the APK was signed by the same developer identity, unless the developer signing key or Play account was compromised.

## Permissions And Components

The effective base manifest declares only:

```text
com.calonsarjana.HaditsAtTirmidziTerjemahan.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION
```

This is an app-defined signature permission, not a sensitive Android system permission.

No evidence was found for sensitive permissions such as:

```text
INTERNET
READ_SMS
SEND_SMS
READ_CONTACTS
READ_PHONE_STATE
ACCESS_FINE_LOCATION
ACCESS_COARSE_LOCATION
CAMERA
RECORD_AUDIO
SYSTEM_ALERT_WINDOW
REQUEST_INSTALL_PACKAGES
QUERY_ALL_PACKAGES
RECEIVE_BOOT_COMPLETED
BIND_ACCESSIBILITY_SERVICE
```

Declared app components in the base manifest:

```text
MainActivity
androidx.startup.InitializationProvider
androidx.profileinstaller.ProfileInstallReceiver
```

`InitializationProvider` and `ProfileInstallReceiver` are normal AndroidX/profileinstaller library components.

## Split APK Note

Running `aapt dump badging` directly on individual config split APKs reported implied legacy permissions such as `READ_PHONE_STATE` and storage permissions.

Raw manifest inspection shows those split APKs do not request those permissions. They are resource-only splits:

```text
android:hasCode=false
```

So those permission lines appear to be an `aapt` artifact caused by analyzing config splits without the base APK context. The base APK metadata shows `targetSdkVersion=35`, and the effective base manifest does not request those sensitive permissions.

## Code Behavior

The app-owned code is limited to:

```text
app/src/main/java/com/calonsarjana/HaditsAtTirmidziTerjemahan/MainActivity.java
app/src/main/java/com/calonsarjana/HaditsAtTirmidziTerjemahan/SlidepuzzleStyle.java
```

Observed behavior:

- Builds a slide puzzle game UI.
- Shows `STAGE SELECT`.
- Supports 3x3, 4x4, 5x5, and 6x6 puzzle stages.
- Tracks moves and elapsed time.
- Saves puzzle progress using `SharedPreferences`.
- Shows a `PUZZLE SOLVED` dialog.

No app-owned evidence was found for:

- Network communication.
- WebView usage.
- Dynamic dex/class loading.
- Shell command execution.
- Package installation.
- Boot persistence.
- Accessibility abuse.
- Overlay abuse.
- SMS/contact/call/location collection.
- Native libraries or hidden secondary dex files in the split APKs.

The config split APKs contain resources only and no extra code.

`base.dm` contains profile/vdex metadata, not a hidden secondary APK.

## Likely Developer Intention

The most likely explanation is that the developer reused the existing Hadits package name and signing identity to push a completely different app as an update.

This lets Android/Google Play treat it as an update to the old app rather than a new installation. From the user's perspective, a Hadits app can suddenly appear as `Hard Mauve Quill Dale`.

That is deceptive or at least poor release practice, but the APK set reviewed here does not show malware behavior.

## Recommendation

If you did not consent to this change, uninstall it:

```bash
adb uninstall com.calonsarjana.HaditsAtTirmidziTerjemahan
```

Also review Play Store auto-update settings if you want to prevent similar package-replacement surprises.

## Final Verdict

Static analysis result:

```text
Malware indicators: not found
Deceptive app replacement: yes
Confidence: moderate-high for this APK set
```

Residual limitation: this is static analysis of the APK files available locally. It does not prove anything about developer intent beyond what the package metadata, signing identity, and code behavior strongly imply.
