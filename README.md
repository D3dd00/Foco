# Foco - Aplicativo Android (Kotlin + Firebase Realtime Database)

## Passos para rodar no Android Studio
1. Extraia este `.zip` e abra a pasta `FocoApp` no Android Studio (**File > Open**).
2. Coloque o seu arquivo `google-services.json` (do Firebase Console, pacote `com.etep.foco`) dentro de `app/`.
3. No Firebase Console > Realtime Database > Regras, libere leitura/escrita para teste (`".read": true`, `".write": true`).
4. Clique em **File > Sync Project with Gradle Files** e execute o app.
