# Virtuser MCX demo build

A fork of the [OpenMCX client](https://github.com/openMCX/openmcx-client) (AGPL-3.0-or-later), built for Virtuser
demonstrations. Changes from upstream:

- **Mobile data without an ISIM card:** the Android app registers with SIP digest over TLS on mobile data, where
  upstream does not register (`android/app/src/main/kotlin/org/openmcx/client/app/security/AccessDecision.kt`). This
  deviates from TS 33.180 clause 6.2.1 and is for demos over public LTE only. With a card that gives the app carrier
  privileges and a P-CSCF offering IMS AKA, the app still uses IMS AKA.
- **Samsung XCover key as PTT:** unmanaged (no Knox licence) via Samsung's `HARD_KEY_REPORT` broadcast: on the
  phone, Settings > Advanced features > XCover key > "Control XCover key with app" > Virtuser MCX. Managed (Knox
  Service Plugin / Knox Configure): package `com.virtuser.mcx`, Use Samsung Intent false, press
  `com.virtuser.mcx.action.PTT_PRESS`, release `com.virtuser.mcx.action.PTT_RELEASE`. The Top key is not mapped, so a
  knock cannot raise an emergency (`android/app/src/main/kotlin/org/openmcx/client/app/input/`).
- **Package and name:** `com.virtuser.mcx`, "Virtuser MCX", so it installs beside the upstream app.
- **Icon:** white V on Virtuser blue (#005EB8).
- **Signing:** `android/virtuser-demo.jks.b64` (demo key as base64, decoded by the workflow; published here on purpose). Before any SIM carries an ARA-M rule
  for this app, generate a new key and keep it as a GitHub Actions secret.

The APK is built by `.github/workflows/virtuser-apk.yml` and published under Releases.
