# Third-party components

- **Shobdo Voice** (https://github.com/muhib-karim/shobdo, commit f37e622), Apache-2.0: the voice model
  `app/src/main/assets/shobdo/voice.onnx` (shobdo-voice-v2-pro-int8) and `frontend.js`, its pronunciation code.
- **Piper voice bn_BD-google-medium** (https://huggingface.co/rhasspy/piper-voices): downloaded by the build.
  Check the voice's model card for its terms before publishing. `PiperText.kt` follows piper-phonemize (MIT).
- **eSpeak NG 1.52.0** (https://github.com/espeak-ng/espeak-ng), GPL-3.0-or-later, used by the Piper voice only.
  See `LICENSE-espeak-ng.txt`. While it is included, the app as distributed is covered by GPL-3.0.
- **ONNX Runtime** (https://github.com/microsoft/onnxruntime), MIT.
