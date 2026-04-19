# mobile-app-poc-backend

モバイルアプリ PoC のバックエンド API。Spring Boot 3.3 + Java 21 で Schema-First 実装。

## 技術スタック

- Java 21 / Gradle 8.10 (Wrapper同梱)
- Spring Boot 3.3.5 / Spring Security
- MyBatis 3.0 + H2 (インメモリ、本番想定は Oracle)
- JWT (jjwt 0.12)
- springdoc-openapi 2.6 (Swagger UI)
- openapi-generator 7.8 (Schema-First)

## 前提

- JDK 21
- Windows ネイティブ (WSL2/Docker は不要)
- 社内LAN (公開範囲はイントラネット内のみ)
- `git` コマンド (syncSpec タスクから呼び出し)

## セットアップ

### 方法A: GitHub 到達可 (標準)

```powershell
.\gradlew bootRun
```

自動で以下が走る:
1. `syncSpec`: `mobile-app-poc-api-spec` を `src/main/resources/openapi/` に clone/pull
2. `openApiGenerate`: `openapi.yaml` から Controller interface / DTO を `build/generated/` に生成
3. `compileJava`: 生成物 + 手書きコードをコンパイル
4. `bootRun`: http://localhost:8080 で起動

### 方法B: GitHub 到達不可

1. `src/main/resources/openapi/` に api-spec の中身を手動配置 (`openapi.yaml`, `schemas/`, `responses/`, `parameters/`, `examples/`)
2. syncSpec を除外して実行: `.\gradlew openApiGenerate -x syncSpec` → `.\gradlew bootRun`

## 主要コマンド

| コマンド | 用途 |
|---|---|
| `.\gradlew syncSpec` | api-spec 取得/更新 |
| `.\gradlew openApiGenerate` | Controller/DTO 生成 (syncSpec 自動実行) |
| `.\gradlew bootRun` | 起動 (sync → generate → compile → run) |
| `.\gradlew build` | ビルド + テスト |
| `.\gradlew test` | テストのみ |

## 起動後の URL

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs
- H2 Console: http://localhost:8080/h2-console (JDBC URL: `jdbc:h2:mem:app`)

## 動作確認

```powershell
# 1) ログイン → トークン取得
$TOKEN = (Invoke-RestMethod -Method Post -Uri http://localhost:8080/auth/login `
  -ContentType "application/json" `
  -Body '{"username":"demo-user","password":"demo-password"}').token

# 2) items 一覧
Invoke-RestMethod -Uri http://localhost:8080/items -Headers @{Authorization="Bearer $TOKEN"}
```

## デモ認証情報

- username: `demo-user`
- password: `demo-password`

`application.yml` の `app.demo-user` で設定。PoC 専用。

## トラブルシュート

- **`gradlew` の実行が拒否される**: `Set-ExecutionPolicy -Scope CurrentUser RemoteSigned`
- **ポート 8080 競合**: `netsh interface ipv4 show excludedportrange protocol=tcp` で Hyper-V 予約範囲を確認。`application.yml` の `server.port` を変更
- **依存解決が遅い/失敗**: `.\gradlew --refresh-dependencies` で再解決
- **`src/main/resources/openapi/` が空**: `.\gradlew syncSpec` を再実行
- **社内プロキシ配下**: `~/.gradle/gradle.properties` に `systemProp.https.proxyHost=...` を設定

## 他リポジトリとの関係

- **消費先**: [mobile-app-poc-api-spec](https://github.com/m-miyawaki-m/mobile-app-poc-api-spec) (`openapi.yaml` の SSOT)
- **並列**: [mobile-app-poc-mock](https://github.com/m-miyawaki-m/mobile-app-poc-mock) (Prism モック。frontend は当面こちらを参照)
- **供給先**: mobile-app-poc-frontend (将来的に mock から接続先を切替)

## 今後の検討

- WebLogic への war デプロイ (現在は `bootJar` のみ、`SpringBootServletInitializer` 未継承)
- Oracle への実接続 (`application.yml` にコメントアウト雛形あり)
- リフレッシュトークン / ユーザーテーブル
- Actuator / メトリクス
- Flyway / Liquibase によるマイグレーション管理
