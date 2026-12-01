# Test plan

Automated checks:

- `:app:testDebugUnitTest`
- `:app:assembleDebugAndroidTest` (compiles instrumentation tests)
- `:app:lintDebug`
- `:app:connectedDebugAndroidTest` only with an available emulator/device

Instrumentation coverage includes Room relationships/migrations, financial input, OCR parser fixtures, image-quality rules, phone normalization, template rendering and fake SMS/Zalo-safe helpers.

Device checks still required: large font/TalkBack, camera and Photo Picker restart recovery, real Contact Picker, SIM selection and SMS callbacks, Zalo share/clipboard return, process death, and end-to-end monthly workflow using only anonymized data and authorized recipients.
