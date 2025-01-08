# withdraw-gate-scan

Watches the live camera at the withdrawal screen and reports one decision per trader per cooldown window.

Work in progress. Things move around between releases.

## Run it

- [ ] `app/libs/` needs the FaceOnLive aar; it comes from https://github.com/FaceOnLive/Face-Recognition-SDK-Android.
- [ ] Request a licence with your device's machine code (`FaceSdk.machineCode(context)`), then add `face.license=...` to `local.properties`.
- [ ] Android Studio Hedgehog or newer with JDK 17. Open the project and wait for the sync.
- [ ] Run it on a real arm64 phone. The emulator camera is not good enough for liveness.
- [ ] Grant the camera permission and stand in front of the phone. The banner changes when someone is recognised.

## Before you use this for real

- [ ] Get consent and write down how long you keep each trader's face
- [ ] Measure the threshold on your own devices and lighting (the numbers here are a first guess)
- [ ] Provide a path for people the camera fails; a face check should never be the only way in
- [ ] Remove `allowBackup`-style leaks: check where the gallery and logs end up on the device
- [ ] Re-test after every SDK update, and pin the aar version you ship
- [ ] Screen replays are the attack that matters here, so the liveness threshold is higher than the match one.

## Credits

Uses the FaceOnLive Android SDK for detection, templates, liveness and the on-device gallery. SDK repo: https://github.com/FaceOnLive/Face-Recognition-SDK-Android

If a face check is only one step in your onboarding (ID scan, liveness, then match), the [idv-agent](https://github.com/faceonlive/idv-agent) repo chains those together on the server side.
