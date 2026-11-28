# Editable build configuration templates

These are **templates**, not the active build configuration. The active files remain at the repository root (`build.gradle.kts`) and `.github/workflows/build-apk.yml`.

- `root-build.gradle.kts` proposes Android Gradle Plugin 8.13.2 while keeping the existing Kotlin plugins.
- `build-apk.yml` proposes Gradle 8.13 for the CI build.

To activate them, review and copy each template to its active location. Keep a working copy or use a pull request so CI can validate the change before merging.

## Media feature status
These build templates do not add browser-share import/download handling or Google Cast playback. Those require Android app code and manifest changes under `app/`; adding dependencies alone would not enable those features. Do not treat either feature as implemented until the app changes are made and tested on real devices.
