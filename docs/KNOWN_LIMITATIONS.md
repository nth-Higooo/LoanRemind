# Known limitations

- OCR accuracy and production table persistence remain unverified because the attached statement has not been run through ML Kit on a connected device.
- Room records are not yet encrypted at rest; the Keystore AES-GCM helper is a foundation only.
- Portable password-based encrypted backup/restore and biometric/device-credential app lock remain follow-up tasks.
- Camera, large-batch memory, Contact Picker, SMS/SIM/delivery callbacks, Zalo sharing and process-death recovery require physical-device testing.
- The debug APK is verified; no release signing configuration or production readiness claim is made.
