# Third-party components

- **eSpeak NG 1.52.0** (https://github.com/espeak-ng/espeak-ng), GPL-3.0-or-later. Linked into the app and its
  phoneme data is in `app/src/main/assets/swara/espeak-ng-data`. See `LICENSE-espeak-ng.txt`.
  Because of this, the app as distributed is covered by GPL-3.0 and its source must be available to whoever gets the APK.
- **Tiny-Swara** voice model (https://huggingface.co/Xeven7/tiny-swara), Apache-2.0, `app/src/main/assets/swara/model.onnx`.
  Trained on the Bengali part of AI4Bharat Rasa; check that dataset's terms before publishing to a store.
  `BanglaFrontend.kt` is a Kotlin port of its `tiny_voca/text.py`.
- **ONNX Runtime** (https://github.com/microsoft/onnxruntime), MIT.
