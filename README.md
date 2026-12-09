# JARIN Fitness Studio mobile pilot

The opening screen uses the original JARIN exterior wallpaper and barbell mark. Choose Members, Employees, or Owner under Log in, or select Explore the gym to open the public website. Roles remain enforced by the existing JARIN dashboards and Supabase policies. Employees and Owner open the same dashboard, which uses the signed-in account's role. Choose a different account by signing out of the dashboard first.

## Status

| Platform | Version | State |
| --- | --- | --- |
| Android | 0.3.0 (code 3) | Pilot APK built, signature verified, installed and tested on a device. Signed-in screens still need acceptance checks |
| iPhone | 0.3.0 source | Includes the phone layout. Not yet built, signed or tested. Needs a Mac with Xcode |

The pilot needs internet access. It uses the production JARIN pages and can display real production data after sign-in. Use designated test accounts for device tests. The Browser button is available for workflows that depend on a browser window, such as printing, password links opened from email, and some exports. The browser has a separate sign-in session.

Version 0.3 uses the shared `phone-layout/` styles and script for the in-app experience on narrow screens. Both platform builds bundle this folder. The public, member and team pages continue to load from the existing production URLs. Android pilot version 0.3 can be installed over version 0.2 when signed with the same pilot key.

## Android

Install the signed companion APK on Android 8 or later. Android may require permission to install an app from the app used to open the APK. The APK is a pilot with package name com.jarinfitness.studio.preview, signed with a pilot key. Use the same pilot key for pilot updates. The APK's release package and production signing configuration are separate.

Open the android folder in Android Studio with Android SDK 35 to continue development. The Gradle project specifies JDK 17. build-pilot.ps1 is an alternative Windows build using the official Android SDK tools and JDK.

## iPhone

On a Mac, open ios/JarinFitnessStudio.xcodeproj in Xcode. To install on your own iPhone, sign in with your Apple Account in Xcode, choose your Personal Team under Signing & Capabilities, connect and trust the phone, enable Developer Mode when prompted, and select the iPhone before clicking Run. Free Personal Team profiles expire after seven days and require a reinstall. For teammates, a paid Apple Developer Program account can distribute a signed build through TestFlight. This project targets iOS 16 or later and has not yet been built or signed in Xcode.

## Device acceptance

- Open the four entries and confirm the native toolbar, system Back, external links and Retry.
- Sign in and out with Member, Employee and Owner test accounts. Confirm the dashboard shows the right role for the account.
- Check member attendance and invoices, staff actions, owner access, email reset links, and exports. Verify link handoffs on the actual devices.
- Validate installation, safe areas and keyboard behavior on at least one Android and iPhone at the target screen sizes.

Store signing, device acceptance and publication are separate release milestones.

